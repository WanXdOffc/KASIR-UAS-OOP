package guibyme.dao.impl;

import guibyme.config.DBConnection;
import guibyme.dao.UserDAO;
import guibyme.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementasi JDBC dari interface {@link UserDAO}.
 *
 * Kelas ini bertanggung jawab untuk semua operasi database yang berhubungan
 * dengan tabel {@code users}, menggunakan JDBC langsung (tanpa ORM).
 *
 * Seluruh query menggunakan {@link PreparedStatement} untuk dua alasan:
 * 1. Keamanan : mencegah SQL Injection (parameter dikirim terpisah dari query)
 * 2. Performa : query dapat di-precompile oleh database engine
 *
 * Sumber daya (Connection, PreparedStatement, ResultSet) dikelola menggunakan
 * try-with-resources agar otomatis ditutup walaupun terjadi exception.
 */
public class UserDAOImpl implements UserDAO {

    /**
     * Logger untuk mencatat error ke konsol/log file.
     * Menggunakan nama kelas secara otomatis sebagai nama logger.
     */
    private static final Logger logger = Logger.getLogger(UserDAOImpl.class.getName());

    /**
     * Query SQL untuk mencari user berdasarkan username dan password.
     *
     * Fungsi SHA2(?, 256) digunakan di sisi database untuk meng-hash password
     * yang dikirim dari aplikasi, lalu dibandingkan dengan hash yang tersimpan.
     * Tanda "?" adalah placeholder yang akan diisi oleh PreparedStatement.
     */
    private static final String SQL_FIND_BY_CREDENTIALS =
        "SELECT * FROM users WHERE username = ? AND password = SHA2(?, 256)";

    /**
     * Query SQL untuk mengambil semua data user, diurutkan berdasarkan id_user.
     * ORDER BY id_user memastikan urutan tampilan yang konsisten.
     */
    private static final String SQL_FIND_ALL =
        "SELECT * FROM users ORDER BY id_user";

    /**
     * Query SQL untuk mencari satu user berdasarkan primary key id_user.
     * Tanda "?" adalah placeholder yang akan diisi oleh PreparedStatement.
     */
    private static final String SQL_FIND_BY_ID =
        "SELECT * FROM users WHERE id_user = ?";

    // ── findByUsernameAndPassword ─────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: mengirim username dan password ke database.
     * Database yang melakukan pengecekan hash SHA2-256.
     * Jika ada baris yang cocok, kembalikan objek User.
     */
    @Override
    public User findByUsernameAndPassword(String username, String password) {
        // try-with-resources: Connection dan PreparedStatement otomatis ditutup setelah blok ini
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CREDENTIALS)) {

            // Parameter ke-1: username yang dimasukkan pengguna
            ps.setString(1, username);
            // Parameter ke-2: password plain text — akan di-hash di sisi database
            ps.setString(2, password);

            // Eksekusi query dan buka ResultSet di dalam try-with-resources juga
            try (ResultSet rs = ps.executeQuery()) {
                // Jika ada baris hasil (user ditemukan), petakan ke objek User dan kembalikan
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            // Catat pesan error ke log — tidak dilempar ke atas agar UI tidak crash
            logger.severe("findByUsernameAndPassword gagal: " + e.getMessage());
        }
        // Kembalikan null jika tidak ditemukan atau terjadi error (login gagal)
        return null;
    }

    // ── findAll ───────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: ambil semua baris dari tabel users dan petakan ke List of User.
     */
    @Override
    public List<User> findAll() {
        // Inisialisasi list kosong untuk menampung hasil
        List<User> list = new ArrayList<>();
        // try-with-resources: Connection, PreparedStatement, dan ResultSet otomatis ditutup
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) { // langsung eksekusi karena tidak ada parameter
            // Iterasi setiap baris hasil, petakan ke User, dan tambahkan ke list
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            // Catat error dan kembalikan list kosong yang tidak bisa dimodifikasi
            logger.severe("findAll gagal: " + e.getMessage());
            return Collections.emptyList(); // aman untuk digunakan di for-each tanpa null check
        }
        // Kembalikan list yang sudah terisi data user
        return list;
    }

    // ── findById ──────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari satu baris di tabel users berdasarkan id_user.
     */
    @Override
    public User findById(int id) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            // Isi placeholder "?" dengan nilai id yang dicari
            ps.setInt(1, id);
            // Buka ResultSet di dalam try-with-resources tersendiri
            try (ResultSet rs = ps.executeQuery()) {
                // Jika baris ditemukan, petakan ke objek User dan kembalikan
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            // Catat id yang gagal dicari beserta pesan error untuk memudahkan debugging
            logger.severe("findById gagal (id=" + id + "): " + e.getMessage());
        }
        // Kembalikan null jika user tidak ditemukan atau terjadi error
        return null;
    }

    // ── mapper ────────────────────────────────────────────────────────────────

    /**
     * Memetakan (mapping) satu baris {@link ResultSet} ke objek {@link User}.
     *
     * Method ini adalah helper private yang hanya digunakan di dalam kelas ini.
     * Tujuannya menghindari duplikasi kode pengisian field User di setiap method.
     *
     * @param rs {@link ResultSet} yang sudah diposisikan pada baris yang valid
     *           (setelah memanggil rs.next() yang mengembalikan true)
     * @return objek {@link User} yang sudah terisi dari kolom-kolom ResultSet
     * @throws SQLException jika terjadi error saat membaca kolom dari ResultSet
     */
    private User map(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id_user"),       // baca kolom id_user sebagai int
            rs.getString("username"),   // baca kolom username sebagai String
            rs.getString("password"),   // baca kolom password (hash SHA2-256) sebagai String
            rs.getString("role")        // baca kolom role ("admin"/"kasir") sebagai String
        );
    }
}
