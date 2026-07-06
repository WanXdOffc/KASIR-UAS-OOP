package guibyme.dao;

import java.util.List;

/**
 * Interface dasar (kontrak) untuk operasi CRUD standar pada semua entitas database.
 *
 * Prinsip OOP yang diterapkan:
 * - Abstraction       : mendefinisikan kontrak CRUD tanpa implementasi
 * - Dependency Inversion : controller bergantung ke interface ini dan turunannya,
 *                          bukan ke implementasi konkret (DAOImpl)
 * - Generic Type <T>  : satu interface berlaku untuk semua tipe entitas
 *
 * DAO yang mengimplementasikan interface ini:
 * - {@link ProductDAO}     extends BaseDAO<Product>
 * - {@link TransaksiDAO}   extends BaseDAO<Transaksi>
 * - {@link PengeluaranDAO} extends BaseDAO<Pengeluaran>
 *
 * DAO yang TIDAK mengimplementasikan (kontraknya berbeda):
 * - {@link DetailTransaksiDAO} : tidak punya findAll() dan update()
 * - {@link UserDAO}            : hanya read-only, tidak punya save/update/delete
 *
 * @param <T> tipe model entitas, contoh: Product, Transaksi, Pengeluaran
 */
public interface BaseDAO<T> {

    /**
     * Mengambil semua data entitas dari database.
     *
     * @return List semua entitas, atau list kosong jika tidak ada data
     */
    List<T> findAll();

    /**
     * Mencari satu entitas berdasarkan primary key.
     *
     * @param id primary key entitas yang dicari
     * @return objek entitas jika ditemukan, atau null jika tidak ada
     */
    T findById(int id);

    /**
     * Menyimpan entitas baru ke database.
     * Primary key (id) diabaikan — di-generate otomatis oleh DB (AUTO_INCREMENT).
     *
     * @param entity objek entitas yang akan disimpan
     * @return true jika berhasil, false jika gagal
     */
    boolean save(T entity);

    /**
     * Memperbarui data entitas yang sudah ada.
     * Primary key di dalam objek digunakan sebagai kondisi WHERE.
     *
     * @param entity objek entitas dengan data terbaru
     * @return true jika berhasil, false jika gagal
     */
    boolean update(T entity);

    /**
     * Menghapus entitas berdasarkan primary key.
     *
     * @param id primary key entitas yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    boolean delete(int id);
}
