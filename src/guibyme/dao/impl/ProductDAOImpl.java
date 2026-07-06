package guibyme.dao.impl;

import guibyme.config.DBConnection;
import guibyme.dao.ProductDAO;
import guibyme.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Implementasi JDBC dari interface {@link ProductDAO}.
 *
 * Kelas ini bertanggung jawab untuk semua operasi database (CRUD) pada tabel {@code products},
 * menggunakan JDBC langsung dengan {@link PreparedStatement} dan try-with-resources.
 *
 * Semua operasi database menggunakan try-with-resources agar sumber daya
 * (Connection, PreparedStatement, ResultSet) selalu ditutup secara otomatis,
 * baik dalam kondisi normal maupun saat terjadi exception — mencegah resource leak.
 */
public class ProductDAOImpl implements ProductDAO {

    /**
     * Logger untuk mencatat pesan error ke konsol/log file.
     * Nama logger mengikuti nama kelas secara otomatis.
     */
    private static final Logger LOGGER = Logger.getLogger(ProductDAOImpl.class.getName());

    // ── Konstanta SQL Queries ─────────────────────────────────────────────────
    // Disimpan sebagai konstanta static final agar mudah dibaca, dipelihara,
    // dan tidak tersebar di seluruh method.

    /**
     * Query untuk mengambil semua produk, diurutkan berdasarkan id_produk secara ascending.
     * Pengurutan memastikan tampilan di UI selalu konsisten.
     */
    private static final String SQL_FIND_ALL =
            "SELECT * FROM products ORDER BY id_produk";

    /**
     * Query untuk mencari satu produk berdasarkan id_produk.
     * "?" adalah placeholder PreparedStatement untuk nilai id.
     */
    private static final String SQL_FIND_BY_ID =
            "SELECT * FROM products WHERE id_produk=?";

    /**
     * Query untuk menyimpan produk baru.
     * id_produk tidak di-insert karena di-generate otomatis oleh AUTO_INCREMENT database.
     * "?" placeholder untuk: nama_produk, harga, stok.
     */
    private static final String SQL_SAVE =
            "INSERT INTO products (nama_produk, harga, stok) VALUES (?,?,?)";

    /**
     * Query untuk memperbarui data produk yang sudah ada.
     * WHERE id_produk=? memastikan hanya baris yang tepat yang diperbarui.
     * "?" placeholder untuk: nama_produk, harga, stok, id_produk (kondisi WHERE).
     */
    private static final String SQL_UPDATE =
            "UPDATE products SET nama_produk=?, harga=?, stok=? WHERE id_produk=?";

    /**
     * Query untuk menghapus satu produk berdasarkan id_produk.
     * "?" adalah placeholder untuk nilai id yang akan dihapus.
     */
    private static final String SQL_DELETE =
            "DELETE FROM products WHERE id_produk=?";

    // ── Implementasi Method Public ────────────────────────────────────────────

    /**
     * {@inheritDoc}
     *
     * Implementasi: ambil semua baris dari tabel products dan petakan ke List.
     */
    @Override
    public List<Product> findAll() {
        // List untuk menampung semua produk yang ditemukan
        List<Product> list = new ArrayList<>();
        // try-with-resources: Connection, PreparedStatement, ResultSet otomatis ditutup
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) { // langsung eksekusi, tidak ada parameter "?"

            // Iterasi setiap baris hasil query
            while (rs.next()) {
                // Petakan baris ke objek Product dan tambahkan ke list
                list.add(mapToProduct(rs));
            }

        } catch (SQLException e) {
            // Catat error ke log dan kembalikan list kosong yang aman
            LOGGER.severe("findAll gagal: " + e.getMessage());
            return Collections.emptyList(); // aman untuk diiterasi tanpa null check
        }
        // Kembalikan list yang sudah terisi data produk
        return list;
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: cari satu baris berdasarkan id_produk menggunakan PreparedStatement.
     */
    @Override
    public Product findById(int id) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {

            // Isi placeholder "?" pertama dengan nilai id yang dicari
            ps.setInt(1, id);
            // Buka ResultSet di dalam try-with-resources tersendiri
            try (ResultSet rs = ps.executeQuery()) {
                // Jika baris ditemukan (rs.next() == true), petakan dan kembalikan
                if (rs.next()) {
                    return mapToProduct(rs);
                }
            }

        } catch (SQLException e) {
            // Sertakan id di pesan error agar mudah di-debug
            LOGGER.severe("findById gagal (id=" + id + "): " + e.getMessage());
        }
        // Kembalikan null jika tidak ditemukan atau error
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: insert baris baru ke tabel products tanpa id_produk
     * (karena AUTO_INCREMENT di database).
     */
    @Override
    public boolean save(Product product) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_SAVE)) {

            // Parameter ke-1: nama produk
            ps.setString(1, product.getNamaProduk());
            // Parameter ke-2: harga satuan (double)
            ps.setDouble(2, product.getHarga());
            // Parameter ke-3: jumlah stok awal (int)
            ps.setInt(3, product.getStok());

            // executeUpdate() mengembalikan jumlah baris yang terpengaruh.
            // Jika > 0 berarti insert berhasil.
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            // Catat error ke log dan kembalikan false sebagai tanda gagal
            LOGGER.severe("save gagal: " + e.getMessage());
            return false;
        }
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: update baris yang ada berdasarkan id_produk.
     */
    @Override
    public boolean update(Product product) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            // Parameter ke-1 s/d ke-3: data produk yang diperbarui
            ps.setString(1, product.getNamaProduk()); // nama produk baru
            ps.setDouble(2, product.getHarga());      // harga baru
            ps.setInt(3, product.getStok());           // stok baru
            // Parameter ke-4: id_produk untuk kondisi WHERE — menentukan baris yang diupdate
            ps.setInt(4, product.getIdProduk());

            // Kembalikan true jika setidaknya 1 baris berhasil diperbarui
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            // Sertakan id produk di pesan error agar mudah di-debug
            LOGGER.severe("update gagal (id=" + product.getIdProduk() + "): " + e.getMessage());
            return false;
        }
    }

    /**
     * {@inheritDoc}
     *
     * Implementasi: hapus satu baris dari tabel products berdasarkan id_produk.
     */
    @Override
    public boolean delete(int id) {
        // try-with-resources untuk Connection dan PreparedStatement
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            // Isi placeholder "?" dengan id produk yang akan dihapus
            ps.setInt(1, id);
            // Kembalikan true jika setidaknya 1 baris berhasil dihapus
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            // Sertakan id di pesan error agar mudah di-debug
            LOGGER.severe("delete gagal (id=" + id + "): " + e.getMessage());
            return false;
        }
    }

    // ── Helper Private ────────────────────────────────────────────────────────

    /**
     * Memetakan (mapping) satu baris {@link ResultSet} ke objek {@link Product}.
     *
     * Method ini adalah helper private untuk menghindari duplikasi kode
     * pengisian field Product di setiap method (findAll, findById).
     *
     * @param rs {@link ResultSet} yang sudah diposisikan pada baris yang valid
     * @return objek {@link Product} yang sudah terisi dari kolom ResultSet
     * @throws SQLException jika terjadi error saat membaca kolom dari ResultSet
     */
    private Product mapToProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id_produk"),       // baca primary key produk
                rs.getString("nama_produk"),  // baca nama produk
                rs.getDouble("harga"),        // baca harga satuan
                rs.getInt("stok")             // baca jumlah stok
        );
    }
}
