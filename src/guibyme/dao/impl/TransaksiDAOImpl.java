package guibyme.dao.impl;

import guibyme.config.DBConnection;
import guibyme.dao.TransaksiDAO;
import guibyme.model.Transaksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementasi JDBC dari interface {@link TransaksiDAO}.
 *
 * Kelas ini bertanggung jawab untuk semua operasi database pada tabel {@code transaksi},
 * termasuk query JOIN ke tabel {@code users} untuk mendapatkan nama kasir.
 *
 * Pola yang digunakan:
 * - try-with-resources  : memastikan semua resource JDBC selalu ditutup
 * - PreparedStatement   : mencegah SQL Injection dan meningkatkan performa
 * - Konstanta SQL       : query terpusat di atas kelas, mudah dipelihara
 *
 * Catatan: method save() menggunakan {@code Statement.RETURN_GENERATED_KEYS}
 * agar id_transaksi yang baru di-generate database bisa dikembalikan ke caller.
 * Hal ini diperlukan karena id tersebut digunakan sebagai FK di detail_transaksi.
 */
public class TransaksiDAOImpl implements TransaksiDAO {

    /** Logger untuk mencatat error — menggunakan nama kelas otomatis. */
    private static final Logger logger = Logger.getLogger(TransaksiDAOImpl.class.getName());

    /**
     * Query untuk mengambil semua transaksi beserta nama kasir.
     * INNER JOIN ke users agar kolom "nama_kasir" (alias username) tersedia di ResultSet.
     * Diurutkan dari tanggal + id terbaru agar tampilan UI menampilkan data terkini di atas.
     */
    private static final String SQL_FIND_ALL =
        "SELECT t.*, u.username AS nama_kasir " +
        "FROM transaksi t " +
        "INNER JOIN users u ON t.id_user = u.id_user " +
        "ORDER BY t.tanggal DESC, t.id_transaksi DESC";

    /**
     * Query untuk mencari satu transaksi berdasarkan id_transaksi.
     * Juga JOIN ke users agar nama kasir tersedia.
     */
    private static final String SQL_FIND_BY_ID =
        "SELECT t.*, u.username AS nama_kasir " +
        "FROM transaksi t " +
        "INNER JOIN users u ON t.id_user = u.id_user " +
        "WHERE t.id_transaksi = ?";

    /**
     * Query untuk menyimpan header transaksi baru.
     * id_transaksi tidak di-insert karena AUTO_INCREMENT database.
     * Parameter: tanggal, id_user, total_harga, deskripsi.
     */
    private static final String SQL_SAVE =
        "INSERT INTO transaksi (tanggal, id_user, total_harga, deskripsi) VALUES (?, ?, ?, ?)";

    /**
     * Query untuk memperbarui header transaksi yang sudah ada.
     * Parameter: tanggal, id_user, total_harga, deskripsi, id_transaksi (WHERE).
     */
    private static final String SQL_UPDATE =
        "UPDATE transaksi SET tanggal=?, id_user=?, total_harga=?, deskripsi=? " +
        "WHERE id_transaksi=?";

    /**
     * Query untuk menghapus satu transaksi berdasarkan id_transaksi.
     * Detail item di tabel detail_transaksi ikut terhapus (CASCADE DELETE dari FK).
     */
    private static final String SQL_DELETE =
        "DELETE FROM transaksi WHERE id_transaksi=?";

    /**
     * Query untuk mencari semua transaksi pada tanggal tertentu.
     * Digunakan untuk laporan penjualan harian.
     */
    private static final String SQL_FIND_BY_TANGGAL =
        "SELECT t.*, u.username AS nama_kasir " +
        "FROM transaksi t " +
        "INNER JOIN users u ON t.id_user = u.id_user " +
        "WHERE t.tanggal = ? ORDER BY t.id_transaksi";

    /**
     * Query untuk menghitung total penjualan pada tanggal tertentu.
     * COALESCE memastikan hasilnya 0 (bukan NULL) jika tidak ada transaksi.
     */
    private static final String SQL_TOTAL_BY_TANGGAL =
        "SELECT COALESCE(SUM(total_harga), 0) FROM transaksi WHERE tanggal = ?";

    // ── Implementasi Method ───────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: eksekusi SQL_FIND_ALL dan petakan setiap baris ke objek Transaksi.
     */
    @Override
    public List<Transaksi> findAll() {
        // List untuk menampung semua transaksi yang ditemukan
        List<Transaksi> list = new ArrayList<>();
        // try-with-resources: Connection, PreparedStatement, ResultSet otomatis ditutup
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) { // langsung eksekusi karena tidak ada parameter
            // Iterasi setiap baris, petakan ke Transaksi, tambahkan ke list
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            // Catat error dan kembalikan list kosong yang aman
            logger.severe("findAll gagal: " + e.getMessage());
            return Collections.emptyList();
        }
        return list; // kembalikan semua transaksi yang berhasil di-load
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari satu baris transaksi berdasarkan id_transaksi.
     */
    @Override
    public Transaksi findById(int id) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            // Isi placeholder "?" dengan id transaksi yang dicari
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                // Jika baris ditemukan, petakan dan kembalikan
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            // Catat id di pesan error untuk memudahkan debugging
            logger.severe("findById gagal (id=" + id + "): " + e.getMessage());
        }
        return null; // kembalikan null jika tidak ditemukan atau error
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: insert header transaksi dan ambil id yang baru di-generate.
     * Menggunakan {@code Statement.RETURN_GENERATED_KEYS} agar id bisa dikembalikan.
     */
    @Override
    public int saveAndGetId(Transaksi t) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE, Statement.RETURN_GENERATED_KEYS)) {
            return doSaveAndGetId(ps, t);
        } catch (SQLException e) {
            logger.severe("saveAndGetId gagal: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Overload yang menerima koneksi eksternal — digunakan oleh saveWithDetails()
     * agar header dan detail disimpan dalam satu transaksi DB yang sama.
     * Koneksi TIDAK ditutup di sini — tanggung jawab pemanggil.
     */
    public int saveAndGetId(Connection conn, Transaksi t) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE, Statement.RETURN_GENERATED_KEYS)) {
            return doSaveAndGetId(ps, t);
        }
    }

    /** Logika insert bersama, menghindari duplikasi kode. */
    private int doSaveAndGetId(PreparedStatement ps, Transaksi t) throws SQLException {
        ps.setDate  (1, t.getTanggal());
        ps.setInt   (2, t.getIdUser());
        ps.setDouble(3, t.getTotalHarga());
        ps.setString(4, t.getDeskripsi());
        int rows = ps.executeUpdate();
        if (rows > 0) {
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    @Override
    public boolean save(Transaksi t) {
        return saveAndGetId(t) > 0;
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: update baris transaksi berdasarkan id_transaksi.
     */
    @Override
    public boolean update(Transaksi t) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            // Parameter ke-1 s/d ke-4: kolom yang akan diperbarui
            ps.setDate  (1, t.getTanggal());       // perbarui tanggal
            ps.setInt   (2, t.getIdUser());        // perbarui id kasir
            ps.setDouble(3, t.getTotalHarga());    // perbarui total harga
            ps.setString(4, t.getDeskripsi());     // perbarui catatan
            // Parameter ke-5: kondisi WHERE untuk menentukan baris yang diupdate
            ps.setInt   (5, t.getIdTransaksi());
            // Kembalikan true jika setidaknya 1 baris berhasil diperbarui
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("update gagal: " + e.getMessage());
        }
        return false; // kembalikan false jika error atau tidak ada baris yang berubah
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: hapus satu baris transaksi. Detail otomatis terhapus (CASCADE DELETE).
     */
    @Override
    public boolean delete(int id) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            // Isi placeholder "?" dengan id transaksi yang akan dihapus
            ps.setInt(1, id);
            // Kembalikan true jika berhasil (setidaknya 1 baris terhapus)
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("delete gagal (id=" + id + "): " + e.getMessage());
        }
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari semua transaksi pada tanggal tertentu.
     */
    @Override
    public List<Transaksi> findByTanggal(java.sql.Date tanggal) {
        // List untuk menampung hasil pencarian berdasarkan tanggal
        List<Transaksi> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_TANGGAL)) {
            // Isi placeholder "?" dengan tanggal yang dicari
            ps.setDate(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                // Petakan setiap baris hasil ke objek Transaksi
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            logger.severe("findByTanggal gagal: " + e.getMessage());
            return Collections.emptyList(); // kembalikan list kosong jika error
        }
        return list;
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: hitung SUM total_harga pada tanggal tertentu.
     * COALESCE di query SQL memastikan hasil 0 jika tidak ada data.
     */
    @Override
    public double getTotalByTanggal(java.sql.Date tanggal) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_TOTAL_BY_TANGGAL)) {
            // Isi placeholder "?" dengan tanggal filter
            ps.setDate(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                // Ambil nilai kolom pertama (hasil COALESCE SUM) jika ada
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            logger.severe("getTotalByTanggal gagal: " + e.getMessage());
        }
        return 0.0; // kembalikan 0.0 jika tidak ada data atau terjadi error
    }

    // ── Helper Private ────────────────────────────────────────────────────────

    /**
     * Memetakan satu baris {@link ResultSet} ke objek {@link Transaksi}.
     *
     * Setelah membuat objek Transaksi dari kolom-kolom utama, method ini
     * juga mencoba membaca kolom "nama_kasir" dari hasil JOIN.
     * Pembacaan nama_kasir dibungkus try-catch tersendiri agar jika kolom
     * tidak ada (misalnya query tanpa JOIN), tidak melempar exception.
     *
     * @param rs {@link ResultSet} yang sudah diposisikan pada baris yang valid
     * @return objek {@link Transaksi} yang sudah terisi
     * @throws SQLException jika terjadi error saat membaca kolom utama
     */
    private Transaksi map(ResultSet rs) throws SQLException {
        // Buat objek Transaksi dari kolom-kolom tabel transaksi
        Transaksi t = new Transaksi(
            rs.getInt   ("id_transaksi"),  // primary key
            rs.getDate  ("tanggal"),       // tanggal transaksi
            rs.getInt   ("id_user"),       // FK ke tabel users
            rs.getDouble("total_harga"),   // total nilai penjualan
            rs.getString("deskripsi")      // catatan tambahan (boleh null)
        );
        // Coba baca kolom "nama_kasir" dari hasil JOIN users.
        // Dibungkus try-catch agar tidak error jika query tidak memiliki kolom ini.
        try {
            String namaKasir = rs.getString("nama_kasir");
            // Hanya set jika nilai tidak null (kolom ada dan terisi)
            if (namaKasir != null) t.setNamaKasir(namaKasir);
        } catch (SQLException ignored) {
            // Abaikan: kolom nama_kasir tidak ada di ResultSet ini
        }
        return t; // kembalikan objek Transaksi yang sudah terisi lengkap
    }
}
