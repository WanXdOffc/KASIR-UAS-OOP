package guibyme.model;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entitas header penjualan (nota) — merepresentasikan satu baris di tabel {@code transaksi}.
 *
 * Hierarki pewarisan:
 *   {@link BaseEntity} → {@link BaseTransaksiEntity} → {@link Transaksi}
 *
 * Class ini mewarisi field-field umum dari {@link BaseTransaksiEntity}:
 *   - id         (dari BaseEntity)
 *   - tanggal    (tanggal transaksi)
 *   - idUser     (FK ke tabel users — kasir yang melayani)
 *   - deskripsi  (catatan tambahan, boleh null)
 *   - namaUser   (nama kasir dari JOIN, tidak disimpan ke DB)
 *
 * Field tambahan milik Transaksi:
 *   - totalHarga (jumlah total semua item dalam satu nota)
 *   - namaKasir  (alias namaUser untuk konteks kasir)
 *   - details    (daftar item belanja dalam nota ini)
 *
 * Relasi database:
 *   transaksi.id_user          → users.id_user        (FK)
 *   detail_transaksi.id_transaksi → transaksi.id      (FK, cascade delete)
 */
public class Transaksi extends BaseTransaksiEntity {

    /**
     * Total nilai penjualan dalam satu nota (rupiah).
     * Nilainya adalah hasil penjumlahan semua {@code subtotal} di dalam {@link #details}.
     */
    private double totalHarga;

    /**
     * Nama kasir yang melayani transaksi ini, hasil JOIN dari tabel users.
     * Merupakan alias yang lebih deskriptif dari {@code namaUser} di parent class.
     * Field ini TIDAK disimpan ke database.
     */
    private String namaKasir;

    /**
     * Daftar item belanja yang termasuk dalam nota ini.
     * Diinisialisasi sebagai ArrayList kosong agar tidak pernah null.
     * Setiap elemen mewakili satu baris di tabel detail_transaksi.
     */
    private List<DetailTransaksi> details = new ArrayList<>();

    // ── Konstruktor ───────────────────────────────────────────────────────────

    /**
     * Konstruktor no-arg — diperlukan oleh DAO dan beberapa framework.
     * Memanggil super() untuk menginisialisasi field-field di parent class.
     */
    public Transaksi() {
        super(); // inisialisasi field di BaseTransaksiEntity dan BaseEntity
    }

    /**
     * Konstruktor lengkap — digunakan oleh DAO saat memetakan ResultSet ke objek Transaksi.
     *
     * @param idTransaksi primary key (auto increment dari DB)
     * @param tanggal     tanggal transaksi dilakukan
     * @param idUser      FK ke tabel users (kasir yang mencatat)
     * @param totalHarga  total nilai penjualan seluruh item dalam nota ini
     * @param deskripsi   catatan tambahan (boleh null)
     */
    public Transaksi(int idTransaksi, Date tanggal, int idUser,
                     double totalHarga, String deskripsi) {
        // Meneruskan id, tanggal, idUser, dan deskripsi ke konstruktor parent
        super(idTransaksi, tanggal, idUser, deskripsi);
        // Menyimpan totalHarga ke field milik class ini
        this.totalHarga = totalHarga;
    }

    // ── Getter & Setter khusus Transaksi ──────────────────────────────────────

    /**
     * Alias {@link BaseEntity#getId()} yang lebih deskriptif untuk konteks transaksi.
     *
     * @return primary key transaksi (id_transaksi di database)
     */
    public int getIdTransaksi() {
        return getId(); // delegasi ke getter id di BaseEntity
    }

    /**
     * Alias {@link BaseEntity#setId(int)} untuk konteks transaksi.
     *
     * @param idTransaksi nilai primary key yang akan diset
     */
    public void setIdTransaksi(int idTransaksi) {
        setId(idTransaksi); // delegasi ke setter id di BaseEntity
    }

    /** Mengembalikan total nilai penjualan seluruh item dalam nota ini. */
    public double getTotalHarga() {
        return totalHarga;
    }

    /** Mengatur total nilai penjualan (biasanya dihitung ulang dari sum subtotal detail). */
    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    /**
     * Mengembalikan nama kasir yang melayani transaksi ini.
     *
     * Jika {@code namaKasir} sudah diisi (dari JOIN), kembalikan itu.
     * Jika belum, gunakan {@code getNamaUser()} dari parent class sebagai fallback.
     * Kedua field merujuk data yang sama — hanya penamaan yang berbeda.
     *
     * @return nama kasir, atau null jika belum diisi
     */
    public String getNamaKasir() {
        return namaKasir != null ? namaKasir : getNamaUser();
    }

    /**
     * Mengatur nama kasir sekaligus menyinkronkan nilai ke field {@code namaUser} di parent class.
     * Sinkronisasi diperlukan agar kedua field selalu konsisten.
     *
     * @param namaKasir nama kasir dari kolom "nama_kasir" hasil JOIN query
     */
    public void setNamaKasir(String namaKasir) {
        this.namaKasir = namaKasir;      // simpan ke field lokal class ini
        setNamaUser(namaKasir);          // sinkronkan ke field namaUser di parent class
    }

    /**
     * Mengembalikan salinan tidak dapat dimodifikasi (defensive copy) dari daftar detail.
     * Tujuan: mencegah kode luar memodifikasi list secara langsung tanpa melewati setter.
     * Ini adalah penerapan Encapsulation untuk koleksi.
     *
     * @return view tidak dapat dimodifikasi dari list detail transaksi
     */
    public List<DetailTransaksi> getDetails() {
        // Collections.unmodifiableList membungkus list asli agar tidak bisa diubah dari luar
        return Collections.unmodifiableList(details);
    }

    /**
     * Mengganti seluruh daftar detail dengan list baru.
     * Membuat salinan defensif (new ArrayList) agar perubahan pada list asli
     * tidak mempengaruhi field {@code details} di sini.
     *
     * @param details list detail baru (boleh null — akan diganti dengan list kosong)
     */
    public void setDetails(List<DetailTransaksi> details) {
        // Jika parameter tidak null, buat salinan baru; jika null, buat list kosong
        this.details = details != null ? new ArrayList<>(details) : new ArrayList<>();
    }

    /**
     * Menambahkan satu item detail ke dalam daftar belanja nota ini.
     * Digunakan saat membangun objek Transaksi sebelum disimpan ke database.
     *
     * @param detail item DetailTransaksi yang akan ditambahkan
     */
    public void addDetail(DetailTransaksi detail) {
        this.details.add(detail); // tambahkan satu item ke list details
    }

    // ── Override toString ─────────────────────────────────────────────────────

    /**
     * Mengembalikan representasi string dari objek Transaksi.
     * Berguna untuk debugging — menampilkan semua field penting transaksi.
     *
     * @return string deskripsi transaksi berformat "Transaksi{...}"
     */
    @Override
    public String toString() {
        return "Transaksi{"
                + "id=" + getIdTransaksi()       // ambil id dari BaseEntity via alias
                + ", tanggal=" + getTanggal()     // ambil tanggal dari BaseTransaksiEntity
                + ", idUser=" + getIdUser()       // ambil idUser dari BaseTransaksiEntity
                + ", totalHarga=" + totalHarga    // total nilai penjualan
                + ", deskripsi='" + getDeskripsi() + "'" // ambil deskripsi dari BaseTransaksiEntity
                + ", jumlahItem=" + details.size() // tampilkan jumlah item, bukan isi detailnya
                + "}";
    }
}
