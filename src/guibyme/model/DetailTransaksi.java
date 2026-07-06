package guibyme.model;

/**
 * Entitas item belanja per nota — merepresentasikan satu baris di tabel {@code detail_transaksi}.
 *
 * Setiap objek DetailTransaksi mewakili SATU produk yang dibeli dalam SATU transaksi.
 * Jika satu nota berisi 3 produk berbeda, maka akan ada 3 objek DetailTransaksi.
 *
 * Hierarki pewarisan:
 *   {@link BaseEntity} → {@link DetailTransaksi}
 *
 * Prinsip OOP yang diterapkan:
 * - Inheritance   : mewarisi field {@code id} dari BaseEntity
 * - Encapsulation : field private; subtotal dihitung otomatis via hitungSubtotal()
 *                   saat quantity atau hargaSatuan berubah
 * - Polymorphism  : meng-override toString() dari BaseEntity
 *
 * Relasi database:
 *   detail_transaksi.id_transaksi → transaksi.id_transaksi (FK, cascade delete)
 *   detail_transaksi.id_produk    → products.id_produk     (FK, restrict delete)
 *
 * Kolom tabel detail_transaksi:
 *   id_detail (PK) | id_transaksi | id_produk | quantity | harga_satuan | subtotal
 */
public class DetailTransaksi extends BaseEntity {

    /**
     * Foreign key ke tabel transaksi — menunjukkan nota mana yang memiliki item ini.
     * Nilai ini di-set setelah header Transaksi berhasil disimpan dan mendapat id-nya.
     */
    private int idTransaksi;

    /**
     * Foreign key ke tabel products — menunjukkan produk apa yang dibeli.
     * Digunakan untuk mendapatkan nama dan harga produk.
     */
    private int idProduk;

    /**
     * Jumlah unit produk yang dibeli dalam transaksi ini.
     * Perubahan nilai ini akan otomatis memperbarui subtotal.
     */
    private int quantity;

    /**
     * Harga satuan produk pada saat transaksi terjadi (snapshot harga).
     * Disimpan terpisah — bukan diambil dari tabel products — agar jika harga produk
     * berubah di kemudian hari, harga pada nota lama tidak ikut berubah.
     */
    private double hargaSatuan;

    /**
     * Total harga untuk item ini: {@code hargaSatuan × quantity}.
     * Dihitung secara otomatis oleh {@link #hitungSubtotal(double, int)}.
     */
    private double subtotal;

    /**
     * Nama produk dari hasil JOIN ke tabel products.
     * Field ini TIDAK disimpan ke database — hanya diisi oleh DAO saat membaca data
     * agar nama produk langsung tersedia untuk ditampilkan di UI.
     */
    private String namaProduk;

    // ── Konstruktor ───────────────────────────────────────────────────────────

    /**
     * Konstruktor no-arg — diperlukan oleh DAO saat membuat objek sebelum
     * mengisi field-fieldnya dari ResultSet.
     */
    public DetailTransaksi() {
        super(); // inisialisasi field id di BaseEntity dengan nilai default 0
    }

    /**
     * Konstruktor dengan hitung otomatis subtotal.
     * Gunakan ini saat MEMBUAT detail transaksi baru (belum disimpan ke DB).
     * Subtotal dihitung dari hargaSatuan × quantity secara otomatis.
     *
     * @param idDetail    primary key (auto increment dari DB, atau 0 jika belum disimpan)
     * @param idTransaksi FK ke transaksi
     * @param idProduk    FK ke products
     * @param quantity    jumlah unit yang dibeli
     * @param hargaSatuan harga per unit saat transaksi terjadi
     */
    public DetailTransaksi(int idDetail, int idTransaksi, int idProduk,
                            int quantity, double hargaSatuan) {
        super(idDetail);             // kirim idDetail ke BaseEntity
        this.idTransaksi = idTransaksi; // FK ke transaksi
        this.idProduk    = idProduk;    // FK ke products
        this.quantity    = quantity;    // jumlah unit yang dibeli
        this.hargaSatuan = hargaSatuan; // harga per unit (snapshot)
        // Hitung subtotal secara otomatis dari harga × jumlah
        this.subtotal    = hitungSubtotal(hargaSatuan, quantity);
    }

    /**
     * Konstruktor lengkap dengan subtotal eksplisit.
     * Gunakan ini saat MEMBACA data dari database (subtotal sudah tersimpan di kolom subtotal).
     *
     * @param idDetail    primary key
     * @param idTransaksi FK ke transaksi
     * @param idProduk    FK ke products
     * @param quantity    jumlah unit
     * @param hargaSatuan harga per unit
     * @param subtotal    nilai subtotal yang sudah tersimpan di database
     */
    public DetailTransaksi(int idDetail, int idTransaksi, int idProduk,
                            int quantity, double hargaSatuan, double subtotal) {
        super(idDetail);             // kirim idDetail ke BaseEntity
        this.idTransaksi = idTransaksi; // FK ke transaksi
        this.idProduk    = idProduk;    // FK ke products
        this.quantity    = quantity;    // jumlah unit
        this.hargaSatuan = hargaSatuan; // harga per unit (snapshot)
        this.subtotal    = subtotal;    // gunakan subtotal dari database (bukan hitung ulang)
    }

    // ── Business Logic ────────────────────────────────────────────────────────

    /**
     * Menghitung subtotal dari harga satuan dan jumlah unit yang dibeli.
     * Dideklarasikan {@code static} agar bisa dipanggil tanpa membuat objek
     * (digunakan di konstruktor dan setter).
     *
     * @param hargaSatuan harga per unit produk
     * @param quantity    jumlah unit yang dibeli
     * @return hasil perkalian hargaSatuan × quantity
     */
    public static double hitungSubtotal(double hargaSatuan, int quantity) {
        return hargaSatuan * quantity; // rumus subtotal: harga × jumlah
    }

    // ── Getter & Setter ───────────────────────────────────────────────────────

    /**
     * Alias {@link BaseEntity#getId()} untuk konteks detail transaksi.
     *
     * @return primary key item (id_detail di database)
     */
    public int getIdDetail() {
        return getId(); // delegasi ke getter id di BaseEntity
    }

    /**
     * Alias {@link BaseEntity#setId(int)} untuk konteks detail transaksi.
     *
     * @param idDetail nilai primary key yang akan diset
     */
    public void setIdDetail(int idDetail) {
        setId(idDetail); // delegasi ke setter id di BaseEntity
    }

    /** Mengembalikan FK ke transaksi (nota induk dari item ini). */
    public int getIdTransaksi() {
        return idTransaksi;
    }

    /** Mengatur FK ke transaksi — dipanggil setelah header transaksi berhasil disimpan. */
    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    /** Mengembalikan FK ke produk yang dibeli. */
    public int getIdProduk() {
        return idProduk;
    }

    /** Mengatur FK ke produk. */
    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
    }

    /** Mengembalikan jumlah unit produk yang dibeli. */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Mengatur jumlah unit yang dibeli dan secara otomatis menghitung ulang subtotal.
     * Ini memastikan subtotal selalu konsisten dengan quantity terkini.
     *
     * @param quantity jumlah unit baru
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity; // perbarui jumlah unit
        // Hitung ulang subtotal menggunakan hargaSatuan yang sudah tersimpan
        this.subtotal = hitungSubtotal(this.hargaSatuan, quantity);
    }

    /** Mengembalikan harga satuan produk saat transaksi terjadi (snapshot). */
    public double getHargaSatuan() {
        return hargaSatuan;
    }

    /**
     * Mengatur harga satuan dan secara otomatis menghitung ulang subtotal.
     * Memastikan subtotal selalu konsisten dengan hargaSatuan terkini.
     *
     * @param hargaSatuan harga satuan baru
     */
    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan; // perbarui harga satuan
        // Hitung ulang subtotal menggunakan quantity yang sudah tersimpan
        this.subtotal    = hitungSubtotal(hargaSatuan, this.quantity);
    }

    /** Mengembalikan total harga item ini (hargaSatuan × quantity). */
    public double getSubtotal() {
        return subtotal;
    }

    /**
     * Mengatur subtotal secara eksplisit.
     * Biasanya dipanggil oleh DAO saat membaca nilai langsung dari database.
     *
     * @param subtotal nilai subtotal yang sudah tersimpan di database
     */
    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal; // set subtotal langsung tanpa kalkulasi ulang
    }

    /**
     * Mengembalikan nama produk dari hasil JOIN ke tabel products.
     * Hanya terisi setelah DAO mengisi field ini dari ResultSet.
     */
    public String getNamaProduk() {
        return namaProduk;
    }

    /**
     * Mengatur nama produk — dipanggil oleh DAO setelah membaca kolom "nama_produk"
     * dari hasil query JOIN antara detail_transaksi dan products.
     *
     * @param namaProduk nama produk dari tabel products
     */
    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    // ── Override toString ─────────────────────────────────────────────────────

    /**
     * Mengembalikan representasi string dari objek DetailTransaksi.
     * Berguna untuk debugging — menampilkan semua field item belanja.
     *
     * @return string deskripsi berformat "DetailTransaksi{...}"
     */
    @Override
    public String toString() {
        return "DetailTransaksi{"
                + "idDetail=" + getIdDetail()          // primary key item
                + ", idTransaksi=" + idTransaksi       // FK ke header transaksi
                + ", idProduk=" + idProduk             // FK ke produk
                + ", qty=" + quantity                  // jumlah unit yang dibeli
                + ", hargaSatuan=" + hargaSatuan       // harga per unit (snapshot)
                + ", subtotal=" + subtotal             // harga total item ini
                + "}";
    }
}
