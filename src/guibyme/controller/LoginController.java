package guibyme.controller;

import guibyme.config.SessionManager;
import guibyme.dao.UserDAO;
import guibyme.model.User;

/**
 * Controller untuk logika autentikasi login pengguna.
 *
 * Bertanggung jawab untuk:
 * 1. Memvalidasi kredensial (username + password) ke database via {@link UserDAO}
 * 2. Menyimpan data user ke {@link SessionManager} setelah login berhasil
 * 3. Menghapus sesi saat user logout
 *
 * Setelah login berhasil, id_user yang tersimpan di SessionManager dapat digunakan
 * oleh panel-panel lain sebagai FK saat mencatat transaksi atau pengeluaran.
 *
 * Prinsip OOP yang diterapkan:
 * - Single Responsibility : hanya menangani logika autentikasi
 * - Dependency Injection  : UserDAO disuntikkan lewat konstruktor (bukan di-new di sini)
 * - Dependency Inversion  : bergantung pada interface UserDAO, bukan implementasi konkret
 */
public class LoginController {

    /**
     * DAO untuk mengakses data user dari database.
     * Dideklarasikan final agar tidak bisa diganti setelah disuntikkan.
     * Menggunakan interface UserDAO (bukan UserDAOImpl) untuk fleksibilitas.
     */
    private final UserDAO userDAO;

    /**
     * Konstruktor dengan Dependency Injection.
     * DAO disuntikkan dari luar agar LoginController tidak bergantung
     * pada implementasi konkret dan mudah di-unit test (bisa di-mock).
     *
     * @param userDAO implementasi DAO untuk operasi database user
     */
    public LoginController(UserDAO userDAO) {
        // Simpan referensi DAO ke field final agar bisa digunakan di method login()
        this.userDAO = userDAO;
    }

    /**
     * Memvalidasi kredensial pengguna dan menyimpan sesi jika berhasil.
     *
     * Alur:
     * 1. Kirim username dan password ke DAO (password di-hash di sisi database)
     * 2. Jika user ditemukan → simpan ke SessionManager → kembalikan true
     * 3. Jika tidak ditemukan → kembalikan false (login gagal)
     *
     * @param username username yang dimasukkan pengguna di form login
     * @param password password plain text yang dimasukkan pengguna
     * @return {@code true} jika kredensial valid dan login berhasil,
     *         {@code false} jika username/password salah atau tidak ditemukan
     */
    public boolean login(String username, String password) {
        // Delegasikan pencarian ke DAO — DAO yang melakukan query ke database
        // dengan pengecekan hash password menggunakan SHA2-256
        User user = userDAO.findByUsernameAndPassword(username, password);

        if (user != null) {
            // User ditemukan (login berhasil): simpan objek User ke sesi aplikasi
            // agar data user (id, username, role) bisa diakses dari panel mana pun
            SessionManager.setCurrentUser(user);
            return true; // beri tahu pemanggil bahwa login berhasil
        }

        // User tidak ditemukan (username/password salah): kembalikan false
        // Pemanggil (UI) bertanggung jawab menampilkan pesan error ke pengguna
        return false;
    }

    /**
     * Menghapus sesi pengguna yang sedang aktif (proses logout).
     * Dipanggil oleh Dashboard saat user menekan tombol Keluar.
     */
    public void logout() {
        SessionManager.clear();
    }
}
