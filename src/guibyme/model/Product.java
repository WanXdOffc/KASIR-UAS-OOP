package guibyme.model;

/**
 * Entitas produk yang dijual di toko — merepresentasikan satu baris di tabel {@code products}.
 *
 * Hierarki pewarisan:
 *   {@link BaseEntity} → {@link Product}
 *
 * Prinsip OOP yang diterapkan:
 * - Inheritance   : mewarisi field {@code id} (beserta getter/setter) dari BaseEntity
 * - Encapsulation : semua field bersifat private, diakses hanya melalui getter/setter
 * - Polymorphism  : meng-override toString() dari BaseEntity sesuai data produk
 *
 * Kolom tabel products:
 *   id_produk (PK) | nama_produk | harga | stok
 */
public class Product extends BaseEntity {

    /**
     * Nama produk yang dijual, misalnya "Nasi Goreng" atau "Es Teh".
     * Tidak boleh null karena akan ditampilkan di UI dan disimpan ke database.
     */
    private String namaProduk;

    /**
     * Harga jual satuan produk dalam rupiah.
     * Menggunakan tipe {@code double} untuk menampung nilai desimal (misal: 12500.50).
     */
    private double harga;

    /**
     * Jumlah stok yang tersedia di gudang/toko.
     * Akan berkurang setiap kali produk masuk ke dalam transaksi penjualan.
     */
    private int stok;

    // ── Konstruktor ───────────────────────────────────────────────────────────

    /**
     * Konstruktor no-arg — diperlukan oleh DAO saat membuat objek Product
     * sebelum mengisi field-fieldnya dari ResultSet.
     */
    public Product() {
        super(); // inisialisasi field id di BaseEntity dengan nilai default 0
    }

    /**
     * Konstruktor lengkap — digunakan oleh DAO saat memetakan ResultSet ke objek Product.
     *
     * @param idProduk   primary key (auto increment dari DB)
     * @param namaProduk nama produk
     * @param harga      harga jual satuan dalam rupiah
     * @param stok       jumlah stok yang tersedia
     */
    public Product(int idProduk, String namaProduk, double harga, int stok) {
        super(idProduk);            // kirim idProduk ke BaseEntity untuk disimpan sebagai field id
        this.namaProduk = namaProduk; // simpan nama produk ke field namaProduk
        this.harga      = harga;      // simpan harga satuan ke field harga
        this.stok       = stok;       // simpan jumlah stok ke field stok
    }

    // ── Getter & Setter ───────────────────────────────────────────────────────

    /**
     * Alias {@link BaseEntity#getId()} yang lebih deskriptif untuk konteks produk.
     *
     * @return primary key produk (id_produk di database)
     */
    public int getIdProduk() {
        return getId(); // delegasi ke getter id di BaseEntity
    }

    /**
     * Alias {@link BaseEntity#setId(int)} untuk konteks produk.
     *
     * @param idProduk nilai primary key yang akan diset
     */
    public void setIdProduk(int idProduk) {
        setId(idProduk); // delegasi ke setter id di BaseEntity
    }

    /** Mengembalikan nama produk. */
    public String getNamaProduk() {
        return namaProduk;
    }

    /** Mengatur nama produk. */
    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    /** Mengembalikan harga jual satuan produk. */
    public double getHarga() {
        return harga;
    }

    /** Mengatur harga jual satuan produk. */
    public void setHarga(double harga) {
        this.harga = harga;
    }

    /** Mengembalikan jumlah stok yang tersedia. */
    public int getStok() {
        return stok;
    }

    /** Mengatur jumlah stok produk. */
    public void setStok(int stok) {
        this.stok = stok;
    }

    // ── Override toString ─────────────────────────────────────────────────────

    /**
     * Mengembalikan representasi string dari objek Product.
     * Berguna untuk debugging — menampilkan semua field produk.
     *
     * @return string deskripsi produk berformat "Product{...}"
     */
    @Override
    public String toString() {
        // Menggunakan getIdProduk() karena field id bersifat private di BaseEntity
        return "Product{"
                + "idProduk=" + getIdProduk()
                + ", namaProduk='" + namaProduk + "'"
                + ", harga=" + harga
                + ", stok=" + stok
                + "}";
    }
}
