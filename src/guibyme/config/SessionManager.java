package guibyme.config;

import guibyme.model.User;

/**
 * Class SessionManager digunakan untuk menyimpan data user
 * yang sedang login selama aplikasi berjalan (session management sederhana).
 *
 * Semua field dan method bersifat static sehingga dapat diakses dari
 * seluruh class tanpa perlu membuat objek SessionManager.
 *
 * Alur penggunaan:
 *   Login berhasil → setCurrentUser(user)  ← data user tersimpan di sini
 *   Panel lain     → getIdUser()           ← mengambil ID untuk FK database
 *                  → getUsername()         ← mengambil nama untuk tampilan UI
 *                  → isAdmin()             ← mengecek hak akses
 *   Logout         → clear()              ← menghapus data sesi
 */
public class SessionManager {

    /**
     * Menyimpan objek User yang sedang aktif login.
     * Bersifat static agar hanya ada satu nilai di seluruh aplikasi.
     * Bernilai null jika belum ada user yang login.
     */
    private static User currentUser = null;

    /**
     * Constructor dibuat private agar class ini tidak bisa diinstansiasi.
     * Semua interaksi dilakukan melalui method static.
     */
    private SessionManager() {}

    /**
     * Menyimpan data user ke dalam sesi setelah proses login berhasil.
     * Method ini dipanggil oleh {@link guibyme.controller.LoginController#login(String, String)}
     * setelah kredensial berhasil divalidasi.
     *
     * @param user objek User yang berhasil login
     */
    public static void setCurrentUser(User user) {
        // Menyimpan referensi user ke variabel static currentUser
        // agar bisa diakses dari mana saja selama aplikasi berjalan.
        currentUser = user;
    }

    /**
     * Mengembalikan objek User yang sedang login.
     * Berguna jika komponen lain membutuhkan data lengkap dari user aktif.
     *
     * @return objek {@link User} yang sedang login, atau {@code null} jika belum ada yang login
     */
    public static User getCurrentUser() {
        // Mengembalikan referensi ke objek User yang tersimpan.
        // Pemanggil harus memeriksa null sebelum menggunakannya.
        return currentUser;
    }

    /**
     * Mengambil ID (primary key) dari user yang sedang login.
     * Digunakan sebagai nilai FK (id_user) saat menyimpan transaksi atau pengeluaran.
     *
     * @return id_user dari user yang login, atau {@code 1} sebagai fallback admin default
     *         jika belum ada yang login
     */
    public static int getIdUser() {
        // Jika currentUser tidak null, ambil id_user dari objek User.
        // Jika null (belum login), kembalikan 1 sebagai nilai default.
        return currentUser != null ? currentUser.getIdUser() : 1;
    }

    /**
     * Mengambil username dari user yang sedang login.
     * Digunakan untuk menampilkan nama pengguna di elemen-elemen UI (label, header, dll).
     *
     * @return username dari user yang login, atau {@code "Tamu"} jika belum ada yang login
     */
    public static String getUsername() {
        // Jika currentUser tidak null, ambil username dari objek User.
        // Jika null (belum login), kembalikan string "Tamu" sebagai label default.
        return currentUser != null ? currentUser.getUsername() : "Tamu";
    }

    /**
     * Mengecek apakah user yang sedang login memiliki role "admin".
     * Digunakan untuk mengontrol akses ke fitur-fitur yang hanya boleh diakses admin,
     * seperti manajemen produk atau laporan keuangan.
     *
     * @return {@code true} jika user yang login adalah admin,
     *         {@code false} jika bukan admin atau belum login
     */
    public static boolean isAdmin() {
        // currentUser != null  : pastikan ada user yang login terlebih dahulu
        // equalsIgnoreCase     : perbandingan role tidak mempermasalahkan huruf besar/kecil
        //                        ("Admin", "ADMIN", "admin" semuanya diterima)
        return currentUser != null &&
               "admin".equalsIgnoreCase(currentUser.getRole());
    }

    /**
     * Menghapus data sesi (logout).
     * Setelah method ini dipanggil, {@code currentUser} kembali menjadi {@code null}
     * dan user dianggap belum login.
     *
     * Dipanggil oleh {@link guibyme.controller.LoginController#logout()}
     * ketika pengguna menekan tombol "Keluar".
     */
    public static void clear() {
        // Mengatur ulang currentUser ke null untuk menandai bahwa
        // sesi pengguna telah berakhir.
        currentUser = null;
    }
}
