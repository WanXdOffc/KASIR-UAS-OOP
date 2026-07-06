package guibyme.dao;

import guibyme.model.Product;
import java.util.List;

/**
 * Interface (kontrak) untuk akses data entitas {@link Product}.
 *
 * Mendefinisikan operasi CRUD (Create, Read, Update, Delete) yang harus
 * diimplementasikan oleh kelas konkret {@link guibyme.dao.impl.ProductDAOImpl}.
 *
 * Prinsip OOP yang diterapkan:
 * - Abstraction          : interface mendefinisikan kontrak tanpa implementasi
 * - Dependency Inversion : ProductController bergantung pada interface ini,
 *                          bukan pada implementasi konkret ProductDAOImpl
 */
public interface ProductDAO extends BaseDAO<Product> {

    /**
     * Mengambil semua data produk dari tabel products.
     *
     * Digunakan untuk mengisi tabel produk di UI dan sebagai sumber data
     * pencarian produk saat kasir membuat transaksi.
     *
     * @return {@link List} berisi semua {@link Product} diurutkan berdasarkan id_produk,
     *         atau list kosong jika tidak ada data / terjadi error
     */
    List<Product> findAll();

    /**
     * Mencari satu produk berdasarkan primary key (id_produk).
     *
     * Berguna saat perlu mengambil data produk tertentu, misalnya untuk
     * menampilkan detail produk yang dipilih pengguna, atau mengecek stok
     * sebelum transaksi.
     *
     * @param id nilai id_produk yang dicari
     * @return objek {@link Product} jika ditemukan,
     *         atau {@code null} jika tidak ada produk dengan id tersebut
     */
    Product findById(int id);

    /**
     * Menyimpan produk baru ke tabel products.
     *
     * Kolom id_produk diabaikan karena nilainya di-generate otomatis
     * oleh database (AUTO_INCREMENT).
     *
     * @param product objek {@link Product} yang berisi data produk baru
     * @return {@code true} jika penyimpanan berhasil (setidaknya 1 baris terpengaruh),
     *         {@code false} jika terjadi error
     */
    boolean save(Product product);

    /**
     * Memperbarui data produk yang sudah ada di database.
     *
     * Field id_produk di dalam objek {@code product} digunakan sebagai
     * kondisi WHERE untuk menentukan baris mana yang akan diperbarui.
     *
     * @param product objek {@link Product} dengan data yang sudah diperbarui;
     *                id_produk harus sudah terisi dengan nilai yang benar
     * @return {@code true} jika pembaruan berhasil,
     *         {@code false} jika terjadi error atau produk tidak ditemukan
     */
    boolean update(Product product);

    /**
     * Menghapus produk dari database berdasarkan primary key.
     *
     * Perhatian: hapus tidak bisa dilakukan jika produk masih direferensikan
     * oleh baris di detail_transaksi (constraint FK RESTRICT).
     *
     * @param id nilai id_produk yang akan dihapus
     * @return {@code true} jika penghapusan berhasil,
     *         {@code false} jika terjadi error atau produk tidak ditemukan
     */
    boolean delete(int id);
}
