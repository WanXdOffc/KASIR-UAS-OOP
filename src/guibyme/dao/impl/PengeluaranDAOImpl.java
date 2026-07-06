package guibyme.dao.impl;

import guibyme.config.DBConnection;
import guibyme.dao.PengeluaranDAO;
import guibyme.model.Pengeluaran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementasi JDBC dari interface {@link PengeluaranDAO}.
 *
 * Kelas ini mengelola operasi CRUD pada tabel {@code pengeluaran} yang menyimpan
 * semua biaya operasional toko (bahan baku, gaji, utilitas, dll.).
 *
 * Struktur kolom tabel pengeluaran (versi 2 dengan kolom id_user):
 *   id_pengeluaran (PK) | tanggal | id_user (FK) | kategori | keterangan | total | deskripsi
 *
 * Semua query yang membaca data menggunakan JOIN ke tabel users agar
 * nama pencatat (username) tersedia langsung di objek tanpa query tambahan.
 *
 * Pola yang digunakan:
 * - try-with-resources : semua resource JDBC selalu ditutup otomatis
 * - PreparedStatement  : mencegah SQL Injection
 * - Konstanta SQL      : semua query terpusat, mudah dipelihara
 */
public class PengeluaranDAOImpl implements PengeluaranDAO {

    /** Logger untuk mencatat error — nama logger mengikuti nama kelas. */
    private static final Logger logger = Logger.getLogger(PengeluaranDAOImpl.class.getName());

    // ── Konstanta SQL ─────────────────────────────────────────────────────────

    /**
     * Query untuk mengambil semua pengeluaran beserta nama user pencatatnya.
     * JOIN ke users mengambil kolom username dengan alias "nama_user".
     * Diurutkan dari tanggal + id terbaru agar data terkini muncul di atas.
     */
    private static final String SQL_FIND_ALL =
        "SELECT p.*, u.username AS nama_user " +
        "FROM pengeluaran p " +
        "INNER JOIN users u ON p.id_user = u.id_user " +
        "ORDER BY p.tanggal DESC, p.id_pengeluaran DESC";

    /**
     * Query untuk mencari satu pengeluaran berdasarkan id_pengeluaran.
     * Juga JOIN ke users untuk mendapatkan nama pencatat.
     * Parameter "?" diisi dengan nilai id_pengeluaran.
     */
    private static final String SQL_FIND_BY_ID =
        "SELECT p.*, u.username AS nama_user " +
        "FROM pengeluaran p " +
        "INNER JOIN users u ON p.id_user = u.id_user " +
        "WHERE p.id_pengeluaran = ?";

    /**
     * Query untuk menyimpan pengeluaran baru.
     * id_pengeluaran tidak di-insert karena AUTO_INCREMENT.
     * Parameter: tanggal, id_user, kategori, keterangan, total, deskripsi.
     */
    private static final String SQL_SAVE =
        "INSERT INTO pengeluaran (tanggal, id_user, kategori, keterangan, total, deskripsi) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    /**
     * Query untuk memperbarui pengeluaran yang sudah ada.
     * WHERE id_pengeluaran=? memastikan hanya baris yang tepat yang diubah.
     * Parameter: tanggal, id_user, kategori, keterangan, total, deskripsi, id_pengeluaran.
     */
    private static final String SQL_UPDATE =
        "UPDATE pengeluaran SET tanggal=?, id_user=?, kategori=?, keterangan=?, total=?, deskripsi=? " +
        "WHERE id_pengeluaran=?";

    /**
     * Query untuk menghapus satu pengeluaran berdasarkan id_pengeluaran.
     * Parameter "?" diisi dengan id_pengeluaran yang akan dihapus.
     */
    private static final String SQL_DELETE =
        "DELETE FROM pengeluaran WHERE id_pengeluaran = ?";

    /**
     * Query untuk mencari semua pengeluaran pada tanggal tertentu.
     * Digunakan untuk laporan pengeluaran harian.
     * Parameter "?" diisi dengan tanggal yang dicari.
     */
    private static final String SQL_FIND_BY_TANGGAL =
        "SELECT p.*, u.username AS nama_user " +
        "FROM pengeluaran p " +
        "INNER JOIN users u ON p.id_user = u.id_user " +
        "WHERE p.tanggal = ? ORDER BY p.id_pengeluaran";

    // ── findAll ───────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: eksekusi SQL_FIND_ALL dan petakan setiap baris ke objek Pengeluaran.
     */
    @Override
    public List<Pengeluaran> findAll() {
        // List untuk menampung semua pengeluaran yang ditemukan
        List<Pengeluaran> list = new ArrayList<>();
        // try-with-resources: Connection, PreparedStatement, ResultSet otomatis ditutup
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) { // langsung eksekusi, tidak ada parameter "?"
            // Petakan setiap baris hasil ke objek Pengeluaran dan tambahkan ke list
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            // Catat error dan kembalikan list kosong yang aman
            logger.severe("findAll gagal: " + e.getMessage());
            return Collections.emptyList();
        }
        return list; // kembalikan semua pengeluaran yang berhasil di-load
    }

    // ── findById ──────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari satu baris pengeluaran berdasarkan id_pengeluaran.
     */
    @Override
    public Pengeluaran findById(int id) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            // Isi placeholder "?" dengan id pengeluaran yang dicari
            ps.setInt(1, id);
            // Buka ResultSet di dalam try-with-resources tersendiri
            try (ResultSet rs = ps.executeQuery()) {
                // Jika baris ditemukan, petakan ke objek Pengeluaran dan kembalikan
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            // Sertakan id di pesan error untuk memudahkan debugging
            logger.severe("findById gagal (id=" + id + "): " + e.getMessage());
        }
        return null; // kembalikan null jika tidak ditemukan atau error
    }

    // ── save ──────────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: insert baris baru ke tabel pengeluaran.
     */
    @Override
    public boolean save(Pengeluaran p) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            // Isi setiap parameter "?" secara berurutan sesuai urutan kolom di SQL_SAVE
            ps.setDate  (1, p.getTanggal());    // parameter ke-1: tanggal pengeluaran
            ps.setInt   (2, p.getIdUser());     // parameter ke-2: id user yang mencatat
            ps.setString(3, p.getKategori());   // parameter ke-3: jenis pengeluaran
            ps.setString(4, p.getKeterangan()); // parameter ke-4: keterangan detail
            ps.setDouble(5, p.getTotal());      // parameter ke-5: nominal rupiah
            ps.setString(6, p.getDeskripsi());  // parameter ke-6: catatan tambahan (boleh null)
            // Kembalikan true jika setidaknya 1 baris berhasil di-insert
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("save gagal: " + e.getMessage());
        }
        return false; // kembalikan false jika terjadi error
    }

    // ── update ────────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: update baris pengeluaran berdasarkan id_pengeluaran.
     */
    @Override
    public boolean update(Pengeluaran p) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            // Parameter ke-1 s/d ke-6: kolom yang akan diperbarui
            ps.setDate  (1, p.getTanggal());    // perbarui tanggal
            ps.setInt   (2, p.getIdUser());     // perbarui id user
            ps.setString(3, p.getKategori());   // perbarui kategori
            ps.setString(4, p.getKeterangan()); // perbarui keterangan
            ps.setDouble(5, p.getTotal());      // perbarui nominal
            ps.setString(6, p.getDeskripsi());  // perbarui catatan
            // Parameter ke-7: kondisi WHERE — menentukan baris mana yang diupdate
            ps.setInt   (7, p.getIdPengeluaran());
            // Kembalikan true jika setidaknya 1 baris berhasil diperbarui
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Sertakan id di pesan error untuk debugging
            logger.severe("update gagal (id=" + p.getIdPengeluaran() + "): " + e.getMessage());
        }
        return false;
    }

    // ── delete ────────────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: hapus satu baris pengeluaran berdasarkan id_pengeluaran.
     */
    @Override
    public boolean delete(int id) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            // Isi placeholder "?" dengan id pengeluaran yang akan dihapus
            ps.setInt(1, id);
            // Kembalikan true jika setidaknya 1 baris berhasil dihapus
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("delete gagal (id=" + id + "): " + e.getMessage());
        }
        return false;
    }

    // ── findByTanggal ─────────────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari semua pengeluaran pada tanggal tertentu.
     */
    @Override
    public List<Pengeluaran> findByTanggal(java.sql.Date tanggal) {
        // List untuk menampung hasil pencarian berdasarkan tanggal
        List<Pengeluaran> list = new ArrayList<>();
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_TANGGAL)) {
            // Isi placeholder "?" dengan tanggal yang dicari
            ps.setDate(1, tanggal);
            // Buka ResultSet di dalam try-with-resources tersendiri
            try (ResultSet rs = ps.executeQuery()) {
                // Petakan setiap baris ke objek Pengeluaran
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            // Sertakan tanggal di pesan error untuk debugging
            logger.severe("findByTanggal gagal (" + tanggal + "): " + e.getMessage());
            return Collections.emptyList(); // kembalikan list kosong jika error
        }
        return list;
    }

    // ── Helper Private ────────────────────────────────────────────────────────

    /**
     * Memetakan satu baris {@link ResultSet} ke objek {@link Pengeluaran}.
     *
     * Setelah membuat objek Pengeluaran dari kolom-kolom utama, method ini
     * juga mencoba membaca kolom "nama_user" dari hasil JOIN ke tabel users.
     * Pembacaan nama_user dibungkus try-catch tersendiri agar tidak melempar
     * exception jika query tidak memiliki kolom tersebut.
     *
     * @param rs {@link ResultSet} yang sudah diposisikan pada baris yang valid
     * @return objek {@link Pengeluaran} yang sudah terisi dari kolom ResultSet
     * @throws SQLException jika terjadi error saat membaca kolom utama
     */
    private Pengeluaran map(ResultSet rs) throws SQLException {
        // Buat objek Pengeluaran dari semua kolom tabel pengeluaran
        Pengeluaran p = new Pengeluaran(
            rs.getInt   ("id_pengeluaran"), // primary key
            rs.getDate  ("tanggal"),        // tanggal pengeluaran
            rs.getInt   ("id_user"),        // FK ke tabel users
            rs.getString("kategori"),       // jenis pengeluaran
            rs.getString("keterangan"),     // keterangan detail (bisa null)
            rs.getDouble("total"),          // nominal rupiah
            rs.getString("deskripsi")       // catatan tambahan (bisa null)
        );
        // Coba baca kolom "nama_user" dari hasil JOIN ke tabel users.
        // Dibungkus try-catch agar tidak error jika kolom ini tidak ada di ResultSet.
        try { p.setNamaUser(rs.getString("nama_user")); } catch (SQLException ignored) {
            // Abaikan jika kolom nama_user tidak tersedia (query tanpa JOIN)
        }
        return p; // kembalikan objek Pengeluaran yang sudah terisi lengkap
    }
}
