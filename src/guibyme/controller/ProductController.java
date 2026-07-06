package guibyme.controller;

import guibyme.dao.ProductDAO;
import guibyme.model.Product;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller untuk logika bisnis produk.
 * Mengimplementasikan {@link BaseController} sehingga pola CRUD konsisten
 * dengan controller lain (Pengeluaran, DetailTransaksi).
 *
 * Tanggung jawab controller ini:
 * 1. Validasi input (nama tidak boleh kosong, harga >= 0, stok >= 0)
 * 2. Konstruksi objek Product dari data mentah jika diperlukan
 * 3. Delegasi ke DAO untuk operasi database
 *
 * Prinsip OOP:
 * - Implements BaseController<Product> → Polymorphism & interface usage
 * - Dependency Injection : ProductDAO disuntikkan lewat konstruktor
 * - Single Responsibility : hanya menangani logika bisnis produk
 */
public class ProductController implements BaseController<Product> {

    private final ProductDAO productDAO;

    public ProductController(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Override
    public List<Product> loadAll() {
        return productDAO.findAll();
    }

    @Override
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return productDAO.findAll();
        String kw = keyword.toLowerCase();
        return productDAO.findAll().stream()
            .filter(p -> p.getNamaProduk() != null
                      && p.getNamaProduk().toLowerCase().contains(kw))
            .collect(Collectors.toList());
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Validasi + simpan produk baru.
     * Validasi dilakukan di sini — BUKAN di panel UI.
     *
     * Aturan validasi:
     * - nama tidak boleh kosong
     * - harga harus >= 0
     * - stok harus >= 0
     *
     * @param product objek Product yang akan disimpan
     * @return true jika valid dan berhasil disimpan, false jika tidak
     * @throws IllegalArgumentException jika data tidak valid
     */
    @Override
    public boolean save(Product product) {
        validasi(product);
        return productDAO.save(product);
    }

    /**
     * Validasi + perbarui produk yang sudah ada.
     * Membutuhkan idProduk > 0 agar UPDATE mengenai baris yang benar.
     *
     * @param product objek Product dengan data terbaru dan idProduk yang valid
     * @return true jika berhasil, false jika gagal
     * @throws IllegalArgumentException jika data tidak valid
     */
    public boolean update(Product product) {
        if (product.getIdProduk() <= 0) {
            throw new IllegalArgumentException("ID produk tidak valid untuk update.");
        }
        validasi(product);
        return productDAO.update(product);
    }

    @Override
    public boolean delete(int id) {
        return productDAO.delete(id);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    /**
     * Memvalidasi objek Product sebelum disimpan atau diperbarui.
     * Melempar {@link IllegalArgumentException} dengan pesan yang jelas
     * jika data tidak memenuhi aturan bisnis.
     *
     * @param product objek yang akan divalidasi
     * @throws IllegalArgumentException jika ada field yang tidak valid
     */
    private void validasi(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Objek produk tidak boleh null.");
        }
        if (product.getNamaProduk() == null || product.getNamaProduk().isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong!");
        }
        if (product.getHarga() < 0) {
            throw new IllegalArgumentException("Harga harus berupa angka positif!");
        }
        if (product.getStok() < 0) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat non-negatif!");
        }
    }
}
