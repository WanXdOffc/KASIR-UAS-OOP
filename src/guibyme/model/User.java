package guibyme.model;

/**
 * Entitas pengguna aplikasi kasir — merepresentasikan satu baris di tabel {@code users}.
 *
 * Hierarki pewarisan:
 *   {@link BaseEntity} → {@link User}
 *
 * Prinsip OOP yang diterapkan:
 * - Inheritance   : mewarisi field {@code id} (beserta getter/setter) dari BaseEntity
 * - Encapsulation : semua field bersifat private; password tidak pernah ditampilkan
 *                   di {@link #toString()} demi keamanan
 * - Polymorphism  : meng-override toString() dari BaseEntity sesuai kebutuhan User
 *
 * Kolom tabel users:
 *   id_user (PK) | username (UNIQUE) | password (SHA2-256) | role (admin/kasir)
 */
public class User extends BaseEntity {

    /**
     * Nama login pengguna. Harus unik di seluruh tabel users.
     * Digunakan untuk autentikasi dan ditampilkan di UI.
     */
    private String username;

    /**
     * Password pengguna.
     * Disimpan dalam bentuk hash SHA2-256 di database (bukan plain text).
     * Tidak pernah ditampilkan di toString() demi keamanan data.
     */
    private String password;

    /**
     * Tingkat akses pengguna: {@code "admin"} atau {@code "kasir"}.
     * Digunakan oleh {@link guibyme.config.SessionManager#isAdmin()} untuk
     * menentukan fitur mana yang boleh diakses user ini.
     */
    private String role;

    // ── Konstruktor ───────────────────────────────────────────────────────────

    /**
     * Konstruktor no-arg — diperlukan oleh DAO saat membuat objek User
     * sebelum mengisi field-fieldnya satu per satu dari ResultSet.
     */
    public User() {
        super(); // inisialisasi field id di BaseEntity dengan nilai default 0
    }

    /**
     * Konstruktor lengkap — digunakan oleh DAO saat memetakan ResultSet ke objek User.
     *
     * @param idUser   primary key (auto increment dari DB)
     * @param username nama login pengguna
     * @param password hash password (SHA2-256) dari database
     * @param role     hak akses: "admin" atau "kasir"
     */
    public User(int idUser, String username, String password, String role) {
        super(idUser);          // kirim idUser ke BaseEntity untuk disimpan sebagai field id
        this.username = username; // simpan nama login ke field username
        this.password = password; // simpan hash password ke field password
        this.role     = role;     // simpan role ke field role
    }

    // ── Getter & Setter ───────────────────────────────────────────────────────

    /**
     * Alias {@link BaseEntity#getId()} yang lebih deskriptif untuk konteks user.
     * Mengembalikan nilai yang sama dengan getId().
     *
     * @return primary key user (id_user di database)
     */
    public int getIdUser() {
        return getId(); // delegasi ke getter id di BaseEntity
    }

    /**
     * Alias {@link BaseEntity#setId(int)} untuk konteks user.
     *
     * @param idUser nilai primary key yang akan diset
     */
    public void setIdUser(int idUser) {
        setId(idUser); // delegasi ke setter id di BaseEntity
    }

    /** Mengembalikan nama login pengguna. */
    public String getUsername() {
        return username;
    }

    /** Mengatur nama login pengguna. */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Mengembalikan hash password pengguna.
     * Digunakan oleh DAO untuk keperluan perbandingan — bukan untuk ditampilkan ke UI.
     */
    public String getPassword() {
        return password;
    }

    /** Mengatur nilai password (hash) pengguna. */
    public void setPassword(String password) {
        this.password = password;
    }

    /** Mengembalikan role pengguna ("admin" atau "kasir"). */
    public String getRole() {
        return role;
    }

    /** Mengatur role pengguna. */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Memeriksa apakah user ini memiliki hak akses admin.
     * Menggunakan equalsIgnoreCase agar tidak sensitif terhadap huruf besar/kecil.
     *
     * @return {@code true} jika role-nya "admin", {@code false} untuk role lainnya
     */
    public boolean isAdmin() {
        // Bandingkan role dengan "admin" tanpa memperhatikan huruf besar/kecil
        return "admin".equalsIgnoreCase(role);
    }

    // ── Override toString ─────────────────────────────────────────────────────

    /**
     * Mengembalikan representasi string dari objek User.
     * Password TIDAK ditampilkan — diganti teks "[PROTECTED]" demi keamanan.
     *
     * @return string deskripsi User (tanpa nilai password)
     */
    @Override
    public String toString() {
        // Menggunakan getIdUser() bukan id langsung karena id bersifat private di BaseEntity
        return "User{"
                + "idUser=" + getIdUser()
                + ", username='" + username + "'"
                + ", password='[PROTECTED]'"   // password sengaja disembunyikan dari log/output
                + ", role='" + role + "'"
                + "}";
    }
}
