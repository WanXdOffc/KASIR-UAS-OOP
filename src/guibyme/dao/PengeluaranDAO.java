package guibyme.dao;

import guibyme.model.Pengeluaran;
import java.sql.Date;
import java.util.List;

/**
 * Interface (kontrak) untuk akses data entitas {@link Pengeluaran}.
 *
 * Mendefinisikan operasi CRUD dan query khusus yang harus diimplementasikan
 * oleh kelas konkret {@link guibyme.dao.impl.PengeluaranDAOImpl}.
 *
 * Prinsip OOP yang diterapkan:
 * - Abstraction          : interface mendefinisikan kontrak tanpa implementasi
 * - Dependency Inversion : PengeluaranController bergantung pada interface ini,
 *                          bukan pada implementasi konkret PengeluaranDAOImpl.
 *                          Memungkinkan penggantian implementasi tanpa mengubah controller.
 */
public interface PengeluaranDAO extends BaseDAO<Pengeluaran> {

    /**
     * Mengambil semua data pengeluaran beserta nama user yang mencatat
     * (menggunakan JOIN ke tabel users), diurutkan dari tanggal terbaru.
     *
     * Digunakan untuk mengisi tabel riwayat pengeluaran di UI.
     *
     * @return {@link List} berisi semua {@link Pengeluaran},
     *         atau list kosong jika tidak ada data / terjadi error
     */
    List<Pengeluaran> findAll();

    /**
     * Mencari satu pengeluaran berdasarkan primary key (id_pengeluaran).
     *
     * Digunakan untuk mengambil data pengeluaran yang ingin diedit atau dihapus.
     *
     * @param id nilai id_pengeluaran yang dicari
     * @return objek {@link Pengeluaran} jika ditemukan,
     *         atau {@code null} jika tidak ada pengeluaran dengan id tersebut
     */
    Pengeluaran findById(int id);

    /**
     * Menyimpan data pengeluaran baru ke tabel pengeluaran.
     *
     * Kolom id_pengeluaran diabaikan karena nilainya di-generate otomatis
     * oleh database (AUTO_INCREMENT).
     *
     * @param pengeluaran objek {@link Pengeluaran} berisi data yang akan disimpan
     * @return {@code true} jika penyimpanan berhasil,
     *         {@code false} jika terjadi error
     */
    boolean save(Pengeluaran pengeluaran);

    /**
     * Memperbarui data pengeluaran yang sudah ada di database.
     *
     * Field id_pengeluaran di dalam objek {@code pengeluaran} digunakan sebagai
     * kondisi WHERE untuk menentukan baris mana yang akan diperbarui.
     *
     * @param pengeluaran objek {@link Pengeluaran} dengan data terbaru;
     *                    id_pengeluaran harus sudah terisi dengan nilai yang benar
     * @return {@code true} jika pembaruan berhasil,
     *         {@code false} jika terjadi error atau data tidak ditemukan
     */
    boolean update(Pengeluaran pengeluaran);

    /**
     * Menghapus data pengeluaran dari database berdasarkan primary key.
     *
     * @param id nilai id_pengeluaran yang akan dihapus
     * @return {@code true} jika penghapusan berhasil,
     *         {@code false} jika terjadi error atau data tidak ditemukan
     */
    boolean delete(int id);

    /**
     * Mencari semua pengeluaran yang terjadi pada tanggal tertentu.
     *
     * Digunakan untuk mengisi laporan pengeluaran harian.
     *
     * @param tanggal filter tanggal yang ingin dicari (tipe {@link java.sql.Date})
     * @return {@link List} berisi semua {@link Pengeluaran} pada tanggal tersebut,
     *         atau list kosong jika tidak ada pengeluaran pada tanggal itu
     */
    List<Pengeluaran> findByTanggal(Date tanggal);
}
