package guibyme.dao;

import guibyme.model.User;
import java.util.List;

/**
 * Interface (kontrak) untuk akses data entitas {@link User}.
 *
 * Interface ini mendefinisikan KONTRAK operasi database yang harus
 * diimplementasikan oleh kelas konkret (seperti {@link guibyme.dao.impl.UserDAOImpl}).
 *
 * Prinsip OOP yang diterapkan:
 * - Abstraction          : interface hanya mendefinisikan "apa yang bisa dilakukan",
 *                          bukan "bagaimana caranya" — detail ada di implementasi
 * - Dependency Inversion : LoginController bergantung pada interface ini,
 *                          BUKAN pada kelas konkret UserDAOImpl.
 *                          Ini memudahkan penggantian implementasi (misal: dari MySQL ke H2)
 *                          tanpa perlu mengubah controller.
 */
public interface UserDAO {

    /**
     * Mencari user berdasarkan kombinasi username dan password.
     *
     * Digunakan saat proses login: jika ada user yang cocok, login berhasil.
     * Password dicocokkan menggunakan fungsi hash SHA2-256 di sisi database.
     * Implementasi harus menggunakan {@link java.sql.PreparedStatement} untuk
     * mencegah SQL Injection.
     *
     * @param username username yang dimasukkan pengguna di form login
     * @param password password plain text yang dimasukkan pengguna (akan di-hash di query)
     * @return objek {@link User} jika ditemukan (login berhasil),
     *         atau {@code null} jika kredensial salah / user tidak ditemukan
     */
    User findByUsernameAndPassword(String username, String password);

    /**
     * Mengambil semua data user dari tabel users.
     *
     * Biasanya digunakan untuk menampilkan daftar pengguna di panel manajemen user.
     *
     * @return {@link List} berisi semua {@link User},
     *         atau list kosong jika tidak ada data / terjadi error
     */
    List<User> findAll();

    /**
     * Mencari satu user berdasarkan primary key (id_user).
     *
     * Berguna untuk mengambil data user tertentu, misalnya untuk keperluan
     * pengeditan profil atau verifikasi hak akses.
     *
     * @param id nilai id_user yang dicari
     * @return objek {@link User} jika ditemukan,
     *         atau {@code null} jika tidak ada user dengan id tersebut
     */
    User findById(int id);
}
