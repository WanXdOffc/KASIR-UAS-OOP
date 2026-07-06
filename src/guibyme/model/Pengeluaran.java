package guibyme.model;

import java.sql.Date;

/**
 * Entitas pengeluaran operasional toko — merepresentasikan satu baris di tabel {@code pengeluaran}.
 *
 * Digunakan untuk mencatat semua biaya yang dikeluarkan oleh toko,
 * seperti pembelian bahan baku, biaya operasional, atau pengeluaran lainnya.
 *
 * Hierarki pewarisan:
 *   {@link BaseEntity} → {@link BaseTransaksiEntity} → {@link Pengeluaran}
 *
 * Field yang diwarisi dari {@link BaseTransaksiEntity}:
 *   - id         (dari BaseEntity — primary key)
 *   - tanggal    (tanggal pengeluaran dicatat)
 *   - idUser     (FK ke users — siapa yang mencatat)
 *   - deskripsi  (catatan tambahan, boleh null)
 *   - namaUser   (nama user dari JOIN, tidak disimpan ke DB)
 *
 * Field tambahan milik Pengeluaran:
 *   - kategori   (jenis pengeluaran: "Bahan Belanja", "Operasional", dll.)
 *   - keterangan (detail lebih lanjut tentang pengeluaran ini)
 *   - total      (nominal rupiah yang dikeluarkan)
 *
 * Relasi database:
 *   pengeluaran.id_user → users.id_user (FK)
 *
 * Kolom tabel pengeluaran:
 *   id_pengeluaran (PK) | tanggal | id_user | kategori | keterangan | total | deskripsi
 */
public class Pengeluaran extends BaseTransaksiEntity {

    /**
     * Jenis/kategori pengeluaran, misalnya:
     * "Bahan Belanja", "Operasional", "Gaji", "Utilitas", dll.
     * Membantu pengelompokan laporan keuangan toko.
     */
    private String kategori;

    /**
     * Keterangan detail mengenai pengeluaran ini (boleh null).
     * Contoh: "Pembelian minyak goreng 10 liter untuk dapur."
     */
    private String keterangan;

    /**
     * Nominal uang yang dikeluarkan dalam rupiah.
     * Menggunakan tipe {@code double} untuk menampung nilai desimal.
     */
    private double total;

    // ── Konstruktor ───────────────────────────────────────────────────────────

    /**
     * Konstruktor no-arg — diperlukan oleh DAO saat membuat objek Pengeluaran
     * sebelum mengisi field-fieldnya dari ResultSet.
     */
    public Pengeluaran() {
        super(); // inisialisasi field di BaseTransaksiEntity dan BaseEntity
    }

    /**
     * Konstruktor lengkap — digunakan oleh DAO saat memetakan ResultSet ke objek Pengeluaran.
     *
     * @param idPengeluaran primary key (auto increment dari DB)
     * @param tanggal       tanggal pengeluaran dicatat
     * @param idUser        FK ke tabel users (siapa yang mencatat)
     * @param kategori      jenis pengeluaran
     * @param keterangan    keterangan detail (boleh null)
     * @param total         nominal rupiah yang dikeluarkan
     * @param deskripsi     catatan tambahan (boleh null)
     */
    public Pengeluaran(int idPengeluaran, Date tanggal, int idUser,
                       String kategori, String keterangan,
                       double total, String deskripsi) {
        // Meneruskan idPengeluaran, tanggal, idUser, dan deskripsi ke konstruktor parent
        super(idPengeluaran, tanggal, idUser, deskripsi);
        this.kategori   = kategori;   // simpan jenis pengeluaran ke field kategori
        this.keterangan = keterangan; // simpan keterangan detail ke field keterangan
        this.total      = total;      // simpan nominal pengeluaran ke field total
    }

    // ── Getter & Setter khusus Pengeluaran ────────────────────────────────────

    /**
     * Alias {@link BaseEntity#getId()} yang lebih deskriptif untuk konteks pengeluaran.
     *
     * @return primary key pengeluaran (id_pengeluaran di database)
     */
    public int getIdPengeluaran() {
        return getId(); // delegasi ke getter id di BaseEntity
    }

    /**
     * Alias {@link BaseEntity#setId(int)} untuk konteks pengeluaran.
     *
     * @param idPengeluaran nilai primary key yang akan diset
     */
    public void setIdPengeluaran(int idPengeluaran) {
        setId(idPengeluaran); // delegasi ke setter id di BaseEntity
    }

    /** Mengembalikan kategori/jenis pengeluaran. */
    public String getKategori() {
        return kategori;
    }

    /** Mengatur kategori/jenis pengeluaran. */
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    /** Mengembalikan keterangan detail pengeluaran (bisa null). */
    public String getKeterangan() {
        return keterangan;
    }

    /** Mengatur keterangan detail pengeluaran. */
    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    /** Mengembalikan nominal rupiah yang dikeluarkan. */
    public double getTotal() {
        return total;
    }

    /** Mengatur nominal rupiah yang dikeluarkan. */
    public void setTotal(double total) {
        this.total = total;
    }

    // ── Override toString ─────────────────────────────────────────────────────

    /**
     * Mengembalikan representasi string dari objek Pengeluaran.
     * Berguna untuk debugging — menampilkan semua field pengeluaran.
     *
     * @return string deskripsi berformat "Pengeluaran{...}"
     */
    @Override
    public String toString() {
        return "Pengeluaran{"
                + "id=" + getIdPengeluaran()            // primary key dari BaseEntity
                + ", tanggal=" + getTanggal()            // tanggal dari BaseTransaksiEntity
                + ", idUser=" + getIdUser()              // FK user dari BaseTransaksiEntity
                + ", kategori='" + kategori + "'"        // jenis pengeluaran
                + ", keterangan='" + keterangan + "'"    // detail keterangan
                + ", total=" + total                     // nominal rupiah
                + ", deskripsi='" + getDeskripsi() + "'" // catatan dari BaseTransaksiEntity
                + "}";
    }
}
