package guibyme.model;

import java.sql.Date;

/**
 * Abstract superclass untuk entitas yang berhubungan dengan transaksi keuangan.
 *
 * Class ini mewarisi {@link BaseEntity} (hierarki 2 level) dan menambahkan
 * field-field yang dimiliki bersama oleh {@link Transaksi} dan {@link Pengeluaran},
 * yaitu: tanggal, id_user, deskripsi, dan nama_user (dari JOIN).
 *
 * Prinsip OOP yang diterapkan:
 * - Inheritance   : extends BaseEntity — mewarisi field {@code id}
 * - Abstraction   : class ini abstract sehingga tidak bisa diinstansiasi langsung
 * - Encapsulation : semua field private, diakses via getter dan setter
 * - DRY Principle : field tanggal, idUser, deskripsi, namaUser tidak perlu
 *                   ditulis ulang di Transaksi maupun Pengeluaran
 *
 * Subclass yang menggunakan class ini: {@link Transaksi}, {@link Pengeluaran}
 */
public abstract class BaseTransaksiEntity extends BaseEntity {

    /**
     * Tanggal pencatatan transaksi/pengeluaran.
     * Tipe {@link java.sql.Date} digunakan agar kompatibel dengan kolom DATE di MySQL.
     */
    private Date tanggal;

    /**
     * Foreign key ke tabel users — menunjukkan siapa yang mencatat data ini.
     * Nilainya diambil dari {@link guibyme.config.SessionManager#getIdUser()}.
     */
    private int idUser;

    /**
     * Catatan / keterangan tambahan yang bersifat opsional (boleh null).
     * Tersimpan di kolom "deskripsi" pada tabel database.
     */
    private String deskripsi;

    /**
     * Nama pengguna hasil JOIN dari tabel users (kolom "username").
     * Field ini TIDAK disimpan ke database — hanya diisi saat membaca data
     * menggunakan query JOIN agar nama bisa langsung ditampilkan di UI
     * tanpa perlu query tambahan.
     */
    private String namaUser;

    // ── Konstruktor ───────────────────────────────────────────────────────────

    /**
     * Konstruktor no-arg untuk subclass.
     * Memanggil super() untuk menginisialisasi field {@code id} di BaseEntity.
     */
    protected BaseTransaksiEntity() {
        super(); // inisialisasi field id di BaseEntity dengan nilai default 0
    }

    /**
     * Konstruktor berparameter untuk subclass.
     * Memanggil super(id) untuk mengisi field {@code id} di BaseEntity,
     * lalu mengisi field-field milik class ini.
     *
     * @param id        primary key entitas (dari database)
     * @param tanggal   tanggal pencatatan transaksi
     * @param idUser    FK ke tabel users
     * @param deskripsi catatan tambahan (boleh null)
     */
    protected BaseTransaksiEntity(int id, Date tanggal, int idUser, String deskripsi) {
        super(id);              // meneruskan id ke constructor BaseEntity
        this.tanggal   = tanggal;   // simpan tanggal ke field milik class ini
        this.idUser    = idUser;    // simpan id user ke field milik class ini
        this.deskripsi = deskripsi; // simpan keterangan ke field milik class ini
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    /** Mengembalikan tanggal transaksi/pengeluaran. */
    public Date getTanggal() { return tanggal; }

    /** Mengembalikan id_user yang mencatat transaksi/pengeluaran ini. */
    public int getIdUser() { return idUser; }

    /** Mengembalikan keterangan/catatan tambahan (bisa null). */
    public String getDeskripsi() { return deskripsi; }

    /**
     * Mengembalikan nama user dari hasil JOIN.
     * Hanya terisi setelah DAO mengisi field ini dari ResultSet.
     */
    public String getNamaUser() { return namaUser; }

    // ── Setters ───────────────────────────────────────────────────────────────

    /** Mengatur tanggal transaksi/pengeluaran. */
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    /** Mengatur id_user (FK ke tabel users). */
    public void setIdUser(int idUser) { this.idUser = idUser; }

    /** Mengatur keterangan/catatan tambahan. */
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    /**
     * Mengatur nama user dari hasil JOIN.
     * Dipanggil oleh DAO setelah membaca kolom "nama_user" atau "nama_kasir" dari ResultSet.
     */
    public void setNamaUser(String namaUser) { this.namaUser = namaUser; }
}
