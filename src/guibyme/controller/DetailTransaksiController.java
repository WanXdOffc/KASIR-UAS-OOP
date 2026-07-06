package guibyme.controller;

import guibyme.config.DBConnection;
import guibyme.dao.DetailTransaksiDAO;
import guibyme.model.DetailTransaksi;
import guibyme.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Controller untuk logika bisnis detail_transaksi (item belanja per nota).
 * Mengimplementasikan {@link BaseController} untuk konsistensi pola CRUD.
 *
 * Tanggung jawab controller ini:
 * 1. Validasi input (idTransaksi > 0, produk dipilih, quantity > 0)
 * 2. Hitung subtotal dari hargaSatuan × quantity — BUKAN di UI
 * 3. Konstruksi objek DetailTransaksi dari data mentah yang dikirim UI
 * 4. Delegasi ke DAO untuk operasi database
 *
 * Prinsip OOP:
 * - Implements BaseController<DetailTransaksi> → interface usage
 * - Dependency Injection : DetailTransaksiDAO disuntikkan lewat konstruktor
 * - Single Responsibility : hanya menangani logika bisnis detail transaksi
 */
public class DetailTransaksiController implements BaseController<DetailTransaksi> {

    private static final Logger logger =
        Logger.getLogger(DetailTransaksiController.class.getName());

    /** SQL query untuk loadAll — diletakkan di sini karena tidak ada di DetailTransaksiDAO. */
    private static final String SQL_LOAD_ALL =
        "SELECT dt.id_detail, dt.id_transaksi, dt.id_produk, " +
        "       dt.quantity, dt.harga_satuan, dt.subtotal, p.nama_produk " +
        "FROM detail_transaksi dt " +
        "INNER JOIN products p ON dt.id_produk = p.id_produk " +
        "ORDER BY dt.id_transaksi, dt.id_detail";

    private final DetailTransaksiDAO detailDAO;

    public DetailTransaksiController(DetailTransaksiDAO detailDAO) {
        this.detailDAO = detailDAO;
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Override
    public List<DetailTransaksi> loadAll() {
        List<DetailTransaksi> list = new ArrayList<>();
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(SQL_LOAD_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DetailTransaksi d = map(rs);
                try { d.setNamaProduk(rs.getString("nama_produk")); }
                catch (SQLException ignored) {}
                list.add(d);
            }
        } catch (SQLException e) {
            logger.severe("loadAll gagal: " + e.getMessage());
            return Collections.emptyList();
        }
        return list;
    }

    @Override
    public List<DetailTransaksi> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return loadAll();
        String kw = keyword.toLowerCase();
        return loadAll().stream().filter(d ->
            String.valueOf(d.getIdDetail()).contains(kw)
            || String.valueOf(d.getIdTransaksi()).contains(kw)
            || String.valueOf(d.getIdProduk()).contains(kw)
            || (d.getNamaProduk() != null && d.getNamaProduk().toLowerCase().contains(kw))
        ).collect(Collectors.toList());
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Menerima data mentah dari UI, memvalidasi, menghitung subtotal,
     * lalu membangun objek DetailTransaksi dan menyimpannya.
     *
     * Tanggung jawab yang DIPINDAH dari UI ke sini:
     * - Parsing dan validasi idTransaksi
     * - Validasi produk tidak null
     * - Parsing dan validasi quantity
     * - Perhitungan subtotal = hargaSatuan × quantity
     * - Konstruksi objek DetailTransaksi
     *
     * @param idTransaksiStr  id transaksi dalam bentuk String dari input field
     * @param produkDipilih   objek Product yang dipilih user dari combobox
     * @param quantityStr     quantity dalam bentuk String dari input field
     * @return true jika valid dan berhasil disimpan
     * @throws IllegalArgumentException jika ada data yang tidak valid
     */
    public boolean simpanBaru(String idTransaksiStr, Product produkDipilih, String quantityStr) {
        // Parsing & validasi id_transaksi
        int idTransaksi;
        try {
            idTransaksi = Integer.parseInt(idTransaksiStr.trim());
            if (idTransaksi <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID Transaksi harus berupa angka positif!");
        }
        // Validasi produk dipilih
        if (produkDipilih == null) {
            throw new IllegalArgumentException("Pilih produk terlebih dahulu!");
        }
        // Parsing & validasi quantity
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr.trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity harus berupa bilangan bulat positif!");
        }
        // Hitung subtotal di controller — BUKAN di UI
        double hargaSatuan = produkDipilih.getHarga();
        double subtotal    = DetailTransaksi.hitungSubtotal(hargaSatuan, quantity);

        // Bangun objek dengan data yang sudah divalidasi (id_detail = 0 → auto increment)
        DetailTransaksi detail = new DetailTransaksi(
            0, idTransaksi, produkDipilih.getIdProduk(), quantity, hargaSatuan, subtotal
        );
        return detailDAO.save(detail);
    }

    /**
     * Menghitung subtotal dari produk dan quantity.
     * Dipanggil oleh UI untuk update field subtotal secara real-time.
     *
     * @param produk   objek Product yang dipilih
     * @param quantity jumlah unit
     * @return hasil harga × qty, atau -1 jika input tidak valid
     */
    public double hitungSubtotal(Product produk, int quantity) {
        if (produk == null || quantity <= 0) return -1;
        return DetailTransaksi.hitungSubtotal(produk.getHarga(), quantity);
    }

    /**
     * Validasi + simpan objek DetailTransaksi yang sudah jadi.
     *
     * @param detail objek DetailTransaksi yang akan disimpan
     * @return true jika berhasil
     * @throws IllegalArgumentException jika data tidak valid
     */
    @Override
    public boolean save(DetailTransaksi detail) {
        validasi(detail);
        return detailDAO.save(detail);
    }

    @Override
    public boolean delete(int idDetail) {
        return detailDAO.deleteById(idDetail);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void validasi(DetailTransaksi d) {
        if (d == null) throw new IllegalArgumentException("Objek detail tidak boleh null.");
        if (d.getIdTransaksi() <= 0)
            throw new IllegalArgumentException("ID Transaksi harus berupa angka positif!");
        if (d.getIdProduk() <= 0)
            throw new IllegalArgumentException("Pilih produk terlebih dahulu!");
        if (d.getQuantity() <= 0)
            throw new IllegalArgumentException("Quantity harus berupa bilangan bulat positif!");
    }

    private DetailTransaksi map(ResultSet rs) throws SQLException {
        return new DetailTransaksi(
            rs.getInt   ("id_detail"),
            rs.getInt   ("id_transaksi"),
            rs.getInt   ("id_produk"),
            rs.getInt   ("quantity"),
            rs.getDouble("harga_satuan"),
            rs.getDouble("subtotal")
        );
    }
}
