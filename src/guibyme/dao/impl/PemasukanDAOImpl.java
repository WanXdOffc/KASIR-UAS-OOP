package guibyme.dao.impl;

import guibyme.config.DBConnection;
import guibyme.dao.PemasukanDAO;
import guibyme.model.Pemasukan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementasi JDBC untuk PemasukanDAO.
 * Kolom tabel: id_pemasukan | tanggal | id_produk | quantity | total | deskripsi
 */
public class PemasukanDAOImpl implements PemasukanDAO {

    private static final Logger logger = Logger.getLogger(PemasukanDAOImpl.class.getName());

    // ── SQL ───────────────────────────────────────────────────────────────────

    private static final String SQL_FIND_ALL =
            "SELECT * FROM pemasukan ORDER BY tanggal DESC, id_pemasukan DESC";

    private static final String SQL_FIND_BY_ID =
            "SELECT * FROM pemasukan WHERE id_pemasukan = ?";

    private static final String SQL_SAVE =
            "INSERT INTO pemasukan (tanggal, id_produk, quantity, total, deskripsi) " +
            "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE pemasukan SET tanggal=?, id_produk=?, quantity=?, total=?, deskripsi=? " +
            "WHERE id_pemasukan=?";

    private static final String SQL_DELETE =
            "DELETE FROM pemasukan WHERE id_pemasukan = ?";

    private static final String SQL_FIND_BY_TANGGAL =
            "SELECT * FROM pemasukan WHERE tanggal = ? ORDER BY id_pemasukan";

    // ── findAll ───────────────────────────────────────────────────────────────

    @Override
    public List<Pemasukan> findAll() {
        List<Pemasukan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            logger.severe("findAll gagal: " + e.getMessage());
            return Collections.emptyList();
        }
        return list;
    }

    // ── findById ──────────────────────────────────────────────────────────────

    @Override
    public Pemasukan findById(int id) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            logger.severe("findById gagal (id=" + id + "): " + e.getMessage());
        }
        return null;
    }

    // ── save ──────────────────────────────────────────────────────────────────

    @Override
    public boolean save(Pemasukan p) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            ps.setDate  (1, p.getTanggal());
            ps.setInt   (2, p.getIdProduk());
            ps.setInt   (3, p.getQuantity());
            ps.setDouble(4, p.getTotal());
            ps.setString(5, p.getDeskripsi());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("save gagal: " + e.getMessage());
        }
        return false;
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Override
    public boolean update(Pemasukan p) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setDate  (1, p.getTanggal());
            ps.setInt   (2, p.getIdProduk());
            ps.setInt   (3, p.getQuantity());
            ps.setDouble(4, p.getTotal());
            ps.setString(5, p.getDeskripsi());
            ps.setInt   (6, p.getIdPemasukan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("update gagal (id=" + p.getIdPemasukan() + "): " + e.getMessage());
        }
        return false;
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Override
    public boolean delete(int id) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.severe("delete gagal (id=" + id + "): " + e.getMessage());
        }
        return false;
    }

    // ── findByTanggal ─────────────────────────────────────────────────────────

    @Override
    public List<Pemasukan> findByTanggal(java.sql.Date tanggal) {
        List<Pemasukan> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_TANGGAL)) {
            ps.setDate(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            logger.severe("findByTanggal gagal (" + tanggal + "): " + e.getMessage());
            return Collections.emptyList();
        }
        return list;
    }

    // ── mapping ───────────────────────────────────────────────────────────────

    private Pemasukan map(ResultSet rs) throws SQLException {
        return new Pemasukan(
            rs.getInt   ("id_pemasukan"),
            rs.getDate  ("tanggal"),
            rs.getInt   ("id_produk"),
            rs.getInt   ("quantity"),
            rs.getDouble("total"),
            rs.getString("deskripsi")
        );
    }
}
