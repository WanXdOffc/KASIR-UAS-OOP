package guibyme.model;

/**
 * Abstract superclass (kelas induk abstrak) untuk semua entitas database.
 *
 * Prinsip OOP yang diterapkan:
 * - Abstraction   : class ini tidak bisa dibuat objeknya langsung (abstract),
 *                   hanya dapat digunakan melalui subclass konkret.
 * - Inheritance   : semua model (User, Product, Transaksi, dll.) mewarisi
 *                   field {@code id} beserta getter/setter-nya dari sini.
 * - Encapsulation : field {@code id} bersifat private sehingga tidak bisa
 *                   diakses langsung; harus melalui getId() dan setId().
 *
 * Mengapa menggunakan abstract superclass?
 * Semua tabel di database memiliki primary key bertipe int (auto increment),
 * sehingga field ini cocok dijadikan kontrak bersama agar tidak ada
 * duplikasi kode di setiap model.
 */
public abstract class BaseEntity {

    /**
     * Primary key dari baris di tabel database.
     * Nilainya diisi oleh auto increment database, bukan oleh kode Java.
     * Bersifat private agar hanya bisa diakses melalui getter/setter.
     */
    private int id;

    /**
     * Konstruktor no-arg (tanpa parameter) untuk subclass.
     * Diperlukan saat subclass membuat objek kosong sebelum mengisi field-fieldnya.
     */
    protected BaseEntity() {}

    /**
     * Konstruktor dengan parameter id untuk subclass.
     * Digunakan saat membaca data dari database — id sudah diketahui dari ResultSet.
     *
     * @param id nilai primary key yang dibaca dari database
     */
    protected BaseEntity(int id) {
        // Menyimpan nilai id ke field private milik class ini
        this.id = id;
    }

    // ── Getter & Setter ───────────────────────────────────────────────────────

    /**
     * Mengembalikan nilai primary key entitas ini.
     *
     * @return nilai id (primary key)
     */
    public int getId() {
        return id; // kembalikan nilai field id yang tersimpan
    }

    /**
     * Mengatur nilai primary key entitas ini.
     * Biasanya dipanggil oleh subclass melalui alias seperti setIdUser() atau setIdProduk().
     *
     * @param id nilai primary key yang akan diset
     */
    public void setId(int id) {
        this.id = id; // simpan nilai id ke field private
    }

    // ── Abstract method: setiap subclass WAJIB mengimplementasikan ini ────────

    /**
     * Mengembalikan representasi string dari entitas ini.
     * Dideklarasikan abstract agar setiap subclass dipaksa untuk
     * mengimplementasikannya sesuai dengan field-field spesifik subclass tersebut.
     *
     * Ini adalah contoh penerapan Polymorphism — setiap subclass punya
     * versi toString() yang berbeda-beda sesuai datanya.
     *
     * @return representasi string dari objek entitas
     */
    @Override
    public abstract String toString();
}
