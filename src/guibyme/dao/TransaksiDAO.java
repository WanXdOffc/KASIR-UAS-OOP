package guibyme.dao;

import guibyme.model.Transaksi;
import java.sql.Date;
import java.util.List;

/**
 * Interface (kontrak) untuk akses data entitas {@link Transaksi} (header penjualan).
 *
 * Mendefinisikan operasi CRUD dan query khusus yang harus diimplementasikan
 * oleh kelas konkret {@link guibyme.dao.impl.TransaksiDAOImpl}.
 *
 * Prinsip OOP yang diterapkan:
 * - Abstraction          : interface mendefinisikan kontrak tanpa implementasi
 * - Dependency Inversion : TransaksiController bergantung pada interface ini,
 *                          bukan pada implementasi konkret TransaksiDAOImpl.
 *                          Memungkinkan penggantian implementasi tanpa mengubah controller.
 */
public interface TransaksiDAO extends BaseDAO<Transaksi> {

    /**
     * Mengambil semua transaksi beserta nama kasir (JOIN ke tabel users),
     * diurutkan dari tanggal terbaru ke terlama.
     *
     * Digunakan untuk mengisi tabel riwayat transaksi di UI.
     *
     * @return {@link List} berisi semua {@link Transaksi},
     *         atau list kosong jika tidak ada data / terjadi error
     */
    List<Transaksi> findAll();

    /**
     * Mencari satu transaksi berdasarkan primary key (id_transaksi).
     *
     * Digunakan untuk mengambil data header transaksi sebelum menampilkan
     * detail item belanjanya, atau sebelum melakukan update.
     *
     * @param id nilai id_transaksi yang dicari
     * @return objek {@link Transaksi} jika ditemukan,
     *         atau {@code null} jika tidak ada transaksi dengan id tersebut
     */
    Transaksi findById(int id);

    /**
     * Menyimpan header transaksi baru dan mengembalikan id yang di-generate DB.
     * Method ini adalah versi TransaksiDAO yang mengembalikan id_transaksi baru,
     * berbeda dengan BaseDAO.save() yang mengembalikan boolean.
     *
     * @param transaksi objek Transaksi yang akan disimpan
     * @return id_transaksi yang baru di-generate jika berhasil, atau -1 jika gagal
     */
    int saveAndGetId(Transaksi transaksi);

    /**
     * Memperbarui data header transaksi yang sudah ada di database.
     *
     * Biasanya dipanggil setelah total_harga dihitung ulang dari sum subtotal detail.
     *
     * @param transaksi objek {@link Transaksi} dengan data terbaru;
     *                  id_transaksi harus terisi dengan nilai yang benar
     * @return {@code true} jika pembaruan berhasil,
     *         {@code false} jika terjadi error atau transaksi tidak ditemukan
     */
    boolean update(Transaksi transaksi);

    /**
     * Menghapus transaksi beserta semua detail item-nya dari database.
     *
     * Penghapusan baris di tabel transaksi akan otomatis menghapus baris-baris
     * terkait di tabel detail_transaksi (CASCADE DELETE dari foreign key constraint).
     *
     * @param id nilai id_transaksi yang akan dihapus
     * @return {@code true} jika penghapusan berhasil,
     *         {@code false} jika terjadi error atau transaksi tidak ditemukan
     */
    boolean delete(int id);

    /**
     * Mencari semua transaksi yang terjadi pada tanggal tertentu.
     *
     * Digunakan untuk mengisi laporan penjualan harian.
     *
     * @param tanggal filter tanggal yang ingin dicari (tipe {@link java.sql.Date})
     * @return {@link List} berisi semua {@link Transaksi} pada tanggal tersebut,
     *         atau list kosong jika tidak ada transaksi
     */
    List<Transaksi> findByTanggal(Date tanggal);

    /**
     * Menghitung total nilai penjualan (SUM total_harga) pada tanggal tertentu.
     *
     * Menggunakan COALESCE di query SQL agar mengembalikan 0 (bukan NULL)
     * jika tidak ada transaksi pada tanggal tersebut.
     *
     * @param tanggal tanggal yang ingin dihitung totalnya
     * @return total nilai semua penjualan pada tanggal tersebut,
     *         atau {@code 0.0} jika tidak ada data
     */
    double getTotalByTanggal(Date tanggal);
}
