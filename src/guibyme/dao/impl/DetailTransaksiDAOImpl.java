package guibyme.dao.impl;

import guibyme.config.DBConnection;
import guibyme.dao.DetailTransaksiDAO;
import guibyme.model.DetailTransaksi;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementasi JDBC dari interface {@link DetailTransaksiDAO}.
 *
 * Kelas ini mengelola operasi database pada tabel {@code detail_transaksi},
 * yang menyimpan setiap item/produk dalam satu nota transaksi.
 *
 * Semua query yang membaca data menggunakan JOIN ke tabel {@code products}
 * agar nama produk langsung tersedia di objek {@link DetailTransaksi}
 * tanpa memerlukan query tambahan dari kode UI.
 *
 * Pola yang digunakan:
 * - try-with-resources : memastikan Connection/PreparedStatement/ResultSet selalu ditutup
 * - PreparedStatement  : mencegah SQL Injection
 * - Konstanta SQL      : semua query terpusat, mudah dipelihara
 */
public class DetailTransaksiDAOImpl implements DetailTransaksiDAO {

    /** Logger untuk mencatat error — nama logger mengikuti nama kelas. */
    private static final Logger logger = Logger.getLogger(DetailTransaksiDAOImpl.class.getName());

    /**
     * Query untuk mengambil semua item belanja dari satu transaksi.
     * JOIN ke products (alias p) mengambil kolom nama_produk.
     * Diurutkan berdasarkan id_detail (urutan penambahan item ke nota).
     * Parameter "?" diisi dengan id_transaksi yang dicari.
     */
    private static final String SQL_FIND_BY_TRANSAKSI =
        "SELECT dt.*, p.nama_produk " +
        "FROM detail_transaksi dt " +
        "INNER JOIN products p ON dt.id_produk = p.id_produk " +
        "WHERE dt.id_transaksi = ? ORDER BY dt.id_detail";

    /**
     * Query untuk menyimpan satu item baru ke tabel detail_transaksi.
     * id_detail tidak di-insert karena AUTO_INCREMENT.
     * Parameter: id_transaksi, id_produk, quantity, harga_satuan, subtotal.
     */
    private static final String SQL_SAVE =
        "INSERT INTO detail_transaksi (id_transaksi, id_produk, quantity, harga_satuan, subtotal) " +
        "VALUES (?, ?, ?, ?, ?)";

    /**
     * Query untuk menghapus SEMUA item dari satu transaksi.
     * Digunakan saat nota akan diedit dari awal (hapus semua, simpan ulang).
     * Parameter "?" diisi dengan id_transaksi.
     */
    private static final String SQL_DELETE_BY_TRANSAKSI =
        "DELETE FROM detail_transaksi WHERE id_transaksi = ?";

    /**
     * Query untuk menghapus satu item berdasarkan primary key id_detail.
     * Digunakan saat user menghapus satu produk tertentu dari nota.
     * Parameter "?" diisi dengan id_detail.
     */
    private static final String SQL_DELETE_BY_ID =
        "DELETE FROM detail_transaksi WHERE id_detail = ?";

    // ── Implementasi Method ───────────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari semua item belanja untuk id_transaksi tertentu,
     * lengkap dengan nama produk dari hasil JOIN ke tabel products.
     */
    @Override
    public List<DetailTransaksi> findByTransaksi(int idTransaksi) {
        // List untuk menampung semua item belanja yang ditemukan
        List<DetailTransaksi> list = new ArrayList<>();
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_TRANSAKSI)) {
            // Isi placeholder "?" dengan id transaksi yang dicari
            ps.setInt(1, idTransaksi);
            // Buka ResultSet di dalam try-with-resources tersendiri
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Petakan kolom-kolom utama ke objek DetailTransaksi
                    DetailTransaksi d = map(rs);
                    // Coba baca kolom "nama_produk" dari hasil JOIN ke products
                    try { d.setNamaProduk(rs.getString("nama_produk")); }
                    catch (SQLException ignored) {
                        // Abaikan jika kolom nama_produk tidak tersedia di ResultSet
                    }
                    // Tambahkan item yang sudah lengkap ke list
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            // Catat error dan kembalikan list kosong yang aman
            logger.severe("findByTransaksi gagal: " + e.getMessage());
            return Collections.emptyList();
        }
        return list; // kembalikan semua item yang berhasil di-load
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: insert satu baris baru ke tabel detail_transaksi.
     */
    @Override
    public boolean save(DetailTransaksi d) {
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            return doSave(ps, d);
        } catch (SQLException e) {
            logger.severe("save detail gagal: " + e.getMessage());
        }
        return false;
    }

    /**
     * Overload yang menerima koneksi eksternal — digunakan oleh saveWithDetails()
     * agar header dan detail berada dalam satu transaksi DB yang sama.
     * Koneksi TIDAK ditutup di sini — tanggung jawab pemanggil.
     */
    public boolean save(Connection conn, DetailTransaksi d) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {
            return doSave(ps, d);
        }
    }

    /** Logika bind + execute bersama, menghindari duplikasi kode. */
    private boolean doSave(PreparedStatement ps, DetailTransaksi d) throws SQLException {
        ps.setInt   (1, d.getIdTransaksi());
        ps.setInt   (2, d.getIdProduk());
        ps.setInt   (3, d.getQuantity());
        ps.setDouble(4, d.getHargaSatuan());
        ps.setDouble(5, d.getSubtotal());
        return ps.executeUpdate() > 0;
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: hapus semua item belanja yang terhubung ke id_transaksi tertentu.
     * executeUpdate() >= 0 karena 0 baris terhapus (nota kosong) juga dianggap berhasil.
     */
    @Override
    public boolean deleteByTransaksi(int idTransaksi) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_BY_TRANSAKSI)) {
            // Isi placeholder "?" dengan id transaksi yang semua detail-nya akan dihapus
            ps.setInt(1, idTransaksi);
            // >= 0 karena 0 baris terhapus (transaksi tanpa item) masih dianggap operasi valid
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            logger.severe("deleteByTransaksi gagal: " + e.getMessage());
        }
        return false; // kembalikan false hanya jika terjadi SQLException
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: hapus satu item berdasarkan id_detail (primary key).
     */
    @Override
    public boolean deleteById(int idDetail) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_BY_ID)) {
            // Isi placeholder "?" dengan id item yang akan dihapus
            ps.setInt(1, idDetail);
            // Kembalikan true jika setidaknya 1 baris berhasil dihapus
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Sertakan id_detail di pesan error untuk memudahkan debugging
            logger.severe("deleteById gagal (id=" + idDetail + "): " + e.getMessage());
        }
        return false;
    }

    // ── Helper Private ────────────────────────────────────────────────────────

    /**
     * Memetakan satu baris {@link ResultSet} ke objek {@link DetailTransaksi}.
     *
     * Menggunakan konstruktor 6-parameter yang menerima subtotal eksplisit,
     * karena subtotal sudah tersimpan di database dan tidak perlu dihitung ulang.
     *
     * @param rs {@link ResultSet} yang sudah diposisikan pada baris yang valid
     * @return objek {@link DetailTransaksi} yang sudah terisi dari kolom ResultSet
     * @throws SQLException jika terjadi error saat membaca kolom dari ResultSet
     */
    private DetailTransaksi map(ResultSet rs) throws SQLException {
        return new DetailTransaksi(
            rs.getInt   ("id_detail"),      // primary key item
            rs.getInt   ("id_transaksi"),   // FK ke header transaksi
            rs.getInt   ("id_produk"),      // FK ke produk yang dibeli
            rs.getInt   ("quantity"),       // jumlah unit yang dibeli
            rs.getDouble("harga_satuan"),   // harga per unit saat transaksi (snapshot)
            rs.getDouble("subtotal")        // total harga item (dari database, bukan dihitung ulang)
        );
    }
}
