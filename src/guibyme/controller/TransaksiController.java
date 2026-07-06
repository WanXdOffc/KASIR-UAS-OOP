package guibyme.controller;

import guibyme.dao.DetailTransaksiDAO;
import guibyme.dao.TransaksiDAO;
import guibyme.model.DetailTransaksi;
import guibyme.model.Transaksi;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Controller untuk logika bisnis transaksi penjualan.
 *
 * Bertanggung jawab untuk:
 * 1. Membaca data transaksi beserta detail item-nya dari database
 * 2. Menyimpan transaksi baru secara atomik (header + semua detail dalam satu transaksi DB)
 * 3. Menghapus transaksi
 * 4. Menghitung ulang total harga setelah item ditambah/dihapus
 * 5. Pencarian dan filter berdasarkan tanggal
 *
 * Prinsip OOP yang diterapkan:
 * - Single Responsibility : hanya menangani logika transaksi
 * - Dependency Injection  : kedua DAO disuntikkan lewat konstruktor
 * - Open/Closed           : bergantung pada interface DAO, bukan implementasi konkret
 *
 * Catatan penting: {@link #saveWithDetails(Transaksi, List)} menggunakan
 * transaksi database (BEGIN/COMMIT/ROLLBACK) agar data selalu konsisten —
 * jika salah satu detail gagal disimpan, seluruh operasi dibatalkan.
 */
public class TransaksiController implements BaseController<Transaksi> {

    /** Logger untuk mencatat error dan informasi debug. */
    private static final Logger logger =
        Logger.getLogger(TransaksiController.class.getName());

    /**
     * DAO untuk operasi pada tabel {@code transaksi} (header/nota penjualan).
     * Dideklarasikan final agar tidak bisa diganti setelah disuntikkan.
     */
    private final TransaksiDAO transaksiDAO;

    /**
     * DAO untuk operasi pada tabel {@code detail_transaksi} (item belanja per nota).
     * Dideklarasikan final agar tidak bisa diganti setelah disuntikkan.
     */
    private final DetailTransaksiDAO detailDAO;

    /**
     * Konstruktor dengan Dependency Injection.
     * Kedua DAO disuntikkan dari luar agar controller tidak bergantung
     * pada implementasi konkret dan mudah di-unit test.
     *
     * @param transaksiDAO DAO untuk tabel transaksi
     * @param detailDAO    DAO untuk tabel detail_transaksi
     */
    public TransaksiController(TransaksiDAO transaksiDAO, DetailTransaksiDAO detailDAO) {
        this.transaksiDAO = transaksiDAO; // simpan referensi DAO transaksi
        this.detailDAO    = detailDAO;    // simpan referensi DAO detail transaksi
    }

    // ── Operasi Baca (Read) ───────────────────────────────────────────────────

    /**
     * Mengambil semua transaksi beserta nama kasir dari database.
     *
     * Dipanggil oleh UI saat membuka panel riwayat transaksi atau
     * me-refresh tampilan setelah operasi CRUD.
     *
     * @return {@link List} semua {@link Transaksi}, atau list kosong jika tidak ada data
     */
    public List<Transaksi> loadAll() {
        // Delegasikan ke DAO — DAO yang menjalankan query JOIN ke tabel users
        return transaksiDAO.findAll();
    }

    /**
     * Mengambil semua item belanja (detail) untuk satu transaksi tertentu.
     *
     * Dipanggil oleh UI saat pengguna memilih satu transaksi dan
     * ingin melihat daftar produk yang ada di dalamnya.
     *
     * @param idTransaksi id_transaksi yang detail item-nya ingin diambil
     * @return {@link List} item belanja untuk transaksi tersebut, atau list kosong
     */
    public List<DetailTransaksi> loadDetails(int idTransaksi) {
        // Delegasikan ke DAO — DAO yang menjalankan query JOIN ke tabel products
        return detailDAO.findByTransaksi(idTransaksi);
    }

    /**
     * Mencari transaksi berdasarkan kata kunci (tanggal, nama kasir, atau deskripsi).
     *
     * Mengambil semua transaksi, lalu memfilter di memori menggunakan Stream API.
     * Pencarian bersifat case-insensitive dan null-safe (tidak error jika field null).
     *
     * @param keyword kata kunci pencarian; jika {@code null} atau kosong,
     *                mengembalikan semua transaksi tanpa filter
     * @return {@link List} transaksi yang cocok dengan keyword
     */
    public List<Transaksi> search(String keyword) {
        // Jika keyword kosong/null/hanya spasi, kembalikan semua data tanpa filter
        if (keyword == null || keyword.isBlank()) return transaksiDAO.findAll();
        // Konversi keyword ke huruf kecil untuk perbandingan case-insensitive
        String kw = keyword.toLowerCase();
        return transaksiDAO.findAll().stream()
            .filter(t ->
                // Cek apakah tanggal (dikonversi ke String) mengandung keyword
                String.valueOf(t.getTanggal()).contains(kw)
                // ATAU nama kasir tidak null dan mengandung keyword
                || (t.getNamaKasir()  != null && t.getNamaKasir().toLowerCase().contains(kw))
                // ATAU deskripsi tidak null dan mengandung keyword
                || (t.getDeskripsi()  != null && t.getDeskripsi().toLowerCase().contains(kw))
            )
            .collect(Collectors.toList()); // kumpulkan hasil filter ke List baru
    }

    /**
     * Mengambil semua transaksi pada tanggal tertentu.
     *
     * Digunakan untuk menampilkan laporan penjualan harian.
     *
     * @param tanggal filter tanggal (tipe {@link java.sql.Date})
     * @return {@link List} transaksi pada tanggal tersebut, atau list kosong
     */
    public List<Transaksi> getByTanggal(java.sql.Date tanggal) {
        // Delegasikan ke DAO yang menjalankan query WHERE tanggal = ?
        return transaksiDAO.findByTanggal(tanggal);
    }

    /**
     * Menghitung total nilai penjualan pada tanggal tertentu.
     *
     * Digunakan untuk menampilkan ringkasan omzet harian di dashboard.
     *
     * @param tanggal filter tanggal
     * @return total nilai semua penjualan pada tanggal tersebut, atau {@code 0.0}
     */
    public double getTotalByTanggal(java.sql.Date tanggal) {
        // Delegasikan ke DAO yang mengeksekusi COALESCE(SUM(total_harga), 0)
        return transaksiDAO.getTotalByTanggal(tanggal);
    }

    // ── Operasi Tulis (Write) ─────────────────────────────────────────────────

    /**
     * Menyimpan satu transaksi beserta semua item belanjanya secara atomik.
     *
     * "Atomik" berarti: SEMUA berhasil disimpan, ATAU tidak ada yang tersimpan sama sekali.
     * Jika penyimpanan salah satu item gagal, seluruh operasi dibatalkan (rollback).
     * Ini menjaga konsistensi data antara tabel transaksi dan detail_transaksi.
     *
     * Alur:
     * 1. Nonaktifkan auto-commit agar bisa mengontrol kapan data di-commit
     * 2. Simpan header transaksi → dapatkan id_transaksi baru dari DB
     * 3. Isi id_transaksi ke setiap item detail, lalu simpan satu per satu
     * 4. Jika semua berhasil → commit (semua perubahan disimpan permanen)
     * 5. Jika ada yang gagal → rollback (semua perubahan dibatalkan)
     * 6. Pulihkan mode auto-commit di blok finally
     *
     * @param transaksi header transaksi yang akan disimpan (id_transaksi diabaikan)
     * @param details   daftar item belanja yang akan disimpan
     * @return id_transaksi yang baru dibuat jika berhasil, atau {@code -1} jika gagal
     */
    public int saveWithDetails(Transaksi transaksi, List<DetailTransaksi> details) {
        try {
            // Ambil koneksi yang sedang aktif dari DBConnection (Singleton)
            Connection conn = guibyme.config.DBConnection.getInstance();
            // Matikan auto-commit: perubahan tidak langsung disimpan ke DB
            // sampai conn.commit() dipanggil secara eksplisit
            conn.setAutoCommit(false);

            try {
                // Langkah 1: Simpan header transaksi dan dapatkan id yang baru di-generate DB
                int idBaru = transaksiDAO.saveAndGetId(transaksi);
                if (idBaru <= 0) {
                    // Jika gagal mendapat id (insert gagal), batalkan seluruh operasi
                    conn.rollback(); // kembalikan database ke kondisi sebelum operasi ini
                    return -1;       // beri tahu pemanggil bahwa operasi gagal
                }
                // Langkah 2: Simpan setiap item detail satu per satu
                for (DetailTransaksi d : details) {
                    // Set id_transaksi pada setiap item detail agar FK-nya benar
                    d.setIdTransaksi(idBaru);
                    // Simpan item ke database
                    boolean ok = detailDAO.save(d);
                    if (!ok) {
                        // Jika ada satu item yang gagal disimpan, batalkan semuanya
                        conn.rollback(); // undo semua perubahan sejauh ini
                        return -1;       // beri tahu pemanggil bahwa operasi gagal
                    }
                }
                // Langkah 3: Semua berhasil — simpan semua perubahan secara permanen
                conn.commit();
                return idBaru; // kembalikan id transaksi yang baru berhasil dibuat
            } catch (Exception e) {
                // Jika terjadi exception tak terduga di tengah proses, batalkan semuanya
                conn.rollback(); // undo semua perubahan yang sudah dilakukan
                logger.severe("saveWithDetails rollback: " + e.getMessage());
                return -1; // operasi gagal
            } finally {
                // SELALU kembalikan mode auto-commit ke true setelah selesai,
                // baik berhasil maupun gagal, agar koneksi aman digunakan kembali
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            // Jika gagal mendapatkan koneksi dari DBConnection
            logger.severe("saveWithDetails gagal ambil koneksi: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Menerima data mentah dari UI panelPemasukan, memvalidasi, membangun objek,
     * dan menyimpan transaksi + detail secara atomik.
     *
     * Tanggung jawab yang DIPINDAH dari UI ke sini:
     * - Parsing tanggal dari String ke java.sql.Date
     * - Validasi produk dipilih (tidak null)
     * - Parsing dan validasi quantity
     * - Perhitungan subtotal = hargaSatuan × quantity
     * - Inject idUser dari SessionManager
     * - Konstruksi objek Transaksi dan DetailTransaksi
     *
     * @param tanggalStr     tanggal dalam format "yyyy-MM-dd"
     * @param produkDipilih  objek Product yang dipilih user dari combobox
     * @param quantityStr    quantity dalam bentuk String dari input field
     * @param deskripsi      catatan tambahan (boleh kosong)
     * @return id_transaksi yang baru dibuat
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public int simpanTransaksiDenganDetail(String tanggalStr,
                                           guibyme.model.Product produkDipilih,
                                           String quantityStr,
                                           String deskripsi) {
        // Parsing & validasi tanggal
        java.sql.Date tanggal;
        try {
            tanggal = java.sql.Date.valueOf(tanggalStr.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Format tanggal tidak valid! Gunakan yyyy-MM-dd");
        }
        // Validasi produk
        if (produkDipilih == null) {
            throw new IllegalArgumentException("Pilih barang terlebih dahulu!");
        }
        // Parsing & validasi quantity
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr.trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity harus berupa bilangan bulat positif!");
        }
        // Hitung subtotal di controller — BUKAN di UI
        double hargaSatuan = produkDipilih.getHarga();
        double subtotal    = DetailTransaksi.hitungSubtotal(hargaSatuan, quantity);

        // Normalisasi deskripsi
        String desk = (deskripsi == null || deskripsi.isBlank()) ? null : deskripsi.trim();

        // Inject idUser dari SessionManager — UI tidak perlu tahu soal sesi
        int idUser = guibyme.config.SessionManager.getIdUser();

        // Bangun objek header transaksi (id=0 → auto increment dari DB)
        Transaksi transaksi = new Transaksi(0, tanggal, idUser, subtotal, desk);

        // Bangun objek detail item
        DetailTransaksi detail = new DetailTransaksi(
            0, 0, produkDipilih.getIdProduk(), quantity, hargaSatuan, subtotal
        );
        java.util.List<DetailTransaksi> details = new java.util.ArrayList<>();
        details.add(detail);

        // Simpan atomik — rollback jika detail gagal
        int idBaru = saveWithDetails(transaksi, details);
        if (idBaru <= 0) {
            throw new IllegalArgumentException("Gagal menyimpan transaksi ke database!");
        }
        return idBaru;
    }

    /**
     * Menghitung subtotal dari produk dan quantity.
     * Dipanggil oleh UI untuk update field total secara real-time.
     *
     * @param produk   objek Product yang dipilih
     * @param quantity jumlah unit
     * @return hasil harga × qty, atau -1 jika input tidak valid
     */
    public double hitungSubtotal(guibyme.model.Product produk, int quantity) {
        if (produk == null || quantity <= 0) return -1;
        return DetailTransaksi.hitungSubtotal(produk.getHarga(), quantity);
    }

    /**
     * Implementasi BaseController.save() — menyimpan header transaksi tanpa detail.
     * Untuk menyimpan transaksi lengkap dengan detail, gunakan
     * {@link #simpanTransaksiDenganDetail} atau {@link #saveWithDetails}.
     *
     * @param transaksi objek Transaksi yang akan disimpan
     * @return true jika berhasil
     */
    @Override
    public boolean save(Transaksi transaksi) {
        return transaksiDAO.saveAndGetId(transaksi) > 0;
    }

    /**
     * Menghapus transaksi beserta semua item belanjanya.
     * Implementasi {@link BaseController#delete(int)}.
     *
     * @param id id_transaksi yang akan dihapus
     * @return true jika berhasil
     */
    @Override
    public boolean delete(int id) {
        // Delegasikan ke DAO — CASCADE DELETE di DB akan menghapus detail otomatis
        return transaksiDAO.delete(id);
    }

    /**
     * Menyimpan satu item detail baru ke transaksi yang sudah ada.
     *
     * Digunakan saat pengguna menambahkan produk ke nota yang sudah dibuat.
     * Setelah menyimpan, pastikan memanggil {@link #updateTotalHarga(int)}
     * agar total_harga di header transaksi diperbarui.
     *
     * @param detail item {@link DetailTransaksi} yang akan disimpan;
     *               id_transaksi harus sudah terisi
     * @return {@code true} jika berhasil, {@code false} jika gagal
     */
    public boolean saveDetail(DetailTransaksi detail) {
        // Delegasikan langsung ke DAO detail
        return detailDAO.save(detail);
    }

    /**
     * Menghapus satu item belanja berdasarkan id_detail.
     *
     * Digunakan saat pengguna menghapus satu produk dari nota,
     * tanpa menghapus item produk lainnya di nota yang sama.
     * Setelah menghapus, pastikan memanggil {@link #updateTotalHarga(int)}
     * agar total_harga di header transaksi diperbarui.
     *
     * @param idDetail id_detail dari item yang akan dihapus
     * @return {@code true} jika berhasil, {@code false} jika gagal
     */
    public boolean deleteDetail(int idDetail) {
        // Delegasikan langsung ke DAO detail
        return detailDAO.deleteById(idDetail);
    }

    /**
     * Menghitung ulang total_harga di header transaksi dari sum subtotal semua detail.
     *
     * Harus dipanggil setiap kali ada perubahan pada detail_transaksi
     * (item ditambahkan atau dihapus) agar kolom total_harga di tabel transaksi
     * selalu sinkron dengan data aktual di tabel detail_transaksi.
     *
     * @param idTransaksi id_transaksi yang total_harga-nya akan dihitung ulang
     */
    public void updateTotalHarga(int idTransaksi) {
        // Ambil semua item terkini dari database untuk transaksi ini
        List<DetailTransaksi> details = detailDAO.findByTransaksi(idTransaksi);
        // Hitung sum dari semua subtotal menggunakan Stream API
        double total = details.stream()
            .mapToDouble(DetailTransaksi::getSubtotal) // ambil nilai subtotal dari setiap item
            .sum(); // jumlahkan semua subtotal
        // Ambil objek header transaksi dari database untuk diperbarui
        Transaksi t = transaksiDAO.findById(idTransaksi);
        if (t != null) {
            // Set total yang baru dihitung ke header transaksi
            t.setTotalHarga(total);
            // Simpan pembaruan ke database agar total_harga di tabel sinkron
            transaksiDAO.update(t);
        }
        // Jika t == null (transaksi tidak ditemukan), operasi dibatalkan tanpa error
    }
}
