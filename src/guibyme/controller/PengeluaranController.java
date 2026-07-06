package guibyme.controller;

import guibyme.config.SessionManager;
import guibyme.dao.PengeluaranDAO;
import guibyme.model.Pengeluaran;

import java.sql.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller untuk logika bisnis pengeluaran operasional toko.
 * Mengimplementasikan {@link BaseController} untuk konsistensi pola CRUD.
 *
 * Tanggung jawab controller ini:
 * 1. Validasi input (tanggal, kategori, nominal)
 * 2. Inject id_user dari SessionManager — UI tidak perlu tahu soal sesi
 * 3. Konstruksi objek Pengeluaran dari data mentah yang dikirim UI
 * 4. Delegasi ke DAO untuk operasi database
 *
 * Prinsip OOP:
 * - Implements BaseController<Pengeluaran> → Polymorphism & interface usage
 * - Dependency Injection : PengeluaranDAO disuntikkan lewat konstruktor
 * - Single Responsibility : hanya menangani logika bisnis pengeluaran
 */
public class PengeluaranController implements BaseController<Pengeluaran> {

    private final PengeluaranDAO pengeluaranDAO;

    public PengeluaranController(PengeluaranDAO pengeluaranDAO) {
        this.pengeluaranDAO = pengeluaranDAO;
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Override
    public List<Pengeluaran> loadAll() {
        return pengeluaranDAO.findAll();
    }

    @Override
    public List<Pengeluaran> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return pengeluaranDAO.findAll();
        String kw = keyword.toLowerCase();
        return pengeluaranDAO.findAll().stream()
            .filter(p ->
                String.valueOf(p.getTanggal()).contains(kw)
                || (p.getKategori()   != null && p.getKategori().toLowerCase().contains(kw))
                || (p.getKeterangan() != null && p.getKeterangan().toLowerCase().contains(kw))
                || (p.getDeskripsi()  != null && p.getDeskripsi().toLowerCase().contains(kw))
            )
            .collect(Collectors.toList());
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Menerima data mentah dari UI, memvalidasi, lalu membangun objek
     * Pengeluaran dan menyimpannya ke database.
     *
     * Tanggung jawab yang DIPINDAH dari UI ke sini:
     * - Parsing tanggal dari String ke java.sql.Date
     * - Validasi keterangan tidak kosong
     * - Validasi nominal > 0
     * - Inject idUser dari SessionManager
     *
     * @param tanggalStr  tanggal dalam format "yyyy-MM-dd"
     * @param kategori    kategori pengeluaran dari combobox
     * @param keterangan  keterangan wajib diisi
     * @param nominalStr  nominal dalam bentuk String dari input field
     * @param deskripsi   catatan tambahan (boleh kosong)
     * @return true jika berhasil disimpan
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public boolean simpanBaru(String tanggalStr, String kategori,
                               String keterangan, String nominalStr,
                               String deskripsi) {
        // Parsing & validasi tanggal
        Date tanggal;
        try {
            tanggal = Date.valueOf(tanggalStr.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Format tanggal tidak valid! Gunakan yyyy-MM-dd");
        }
        // Validasi keterangan
        if (keterangan == null || keterangan.isBlank()) {
            throw new IllegalArgumentException("Keterangan tidak boleh kosong!");
        }
        // Parsing & validasi nominal
        double nominal;
        try {
            nominal = Double.parseDouble(nominalStr.trim());
            if (nominal <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nominal harus berupa angka positif!");
        }
        // Normalisasi kategori dan deskripsi
        if (kategori == null || kategori.isBlank()) kategori = "Lain-lain";
        String desk = (deskripsi == null || deskripsi.isBlank()) ? null : deskripsi.trim();

        // Inject idUser dari SessionManager — UI tidak perlu tahu soal sesi
        int idUser = SessionManager.getIdUser();

        // Bangun objek Pengeluaran dari data yang sudah divalidasi
        Pengeluaran p = new Pengeluaran(0, tanggal, idUser, kategori,
                                        keterangan.trim(), nominal, desk);
        return pengeluaranDAO.save(p);
    }

    /**
     * Validasi + simpan objek Pengeluaran yang sudah jadi.
     * Digunakan ketika caller sudah membangun objek sendiri.
     *
     * @param pengeluaran objek Pengeluaran yang akan disimpan
     * @return true jika berhasil
     * @throws IllegalArgumentException jika data tidak valid
     */
    @Override
    public boolean save(Pengeluaran pengeluaran) {
        validasi(pengeluaran);
        // Pastikan idUser terisi dari sesi jika belum diset
        if (pengeluaran.getIdUser() <= 0) {
            pengeluaran.setIdUser(SessionManager.getIdUser());
        }
        return pengeluaranDAO.save(pengeluaran);
    }

    /**
     * Validasi + perbarui pengeluaran yang sudah ada.
     *
     * @param pengeluaran objek dengan data terbaru dan idPengeluaran yang valid
     * @return true jika berhasil
     * @throws IllegalArgumentException jika data tidak valid
     */
    public boolean update(Pengeluaran pengeluaran) {
        if (pengeluaran.getIdPengeluaran() <= 0) {
            throw new IllegalArgumentException("ID pengeluaran tidak valid untuk update.");
        }
        validasi(pengeluaran);
        return pengeluaranDAO.update(pengeluaran);
    }

    @Override
    public boolean delete(int id) {
        return pengeluaranDAO.delete(id);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void validasi(Pengeluaran p) {
        if (p == null) {
            throw new IllegalArgumentException("Objek pengeluaran tidak boleh null.");
        }
        if (p.getTanggal() == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong!");
        }
        if (p.getKeterangan() == null || p.getKeterangan().isBlank()) {
            throw new IllegalArgumentException("Keterangan tidak boleh kosong!");
        }
        if (p.getTotal() <= 0) {
            throw new IllegalArgumentException("Nominal harus berupa angka positif!");
        }
    }
}
