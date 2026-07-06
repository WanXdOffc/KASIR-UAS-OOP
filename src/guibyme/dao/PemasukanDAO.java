package guibyme.dao;

import guibyme.model.Pemasukan;
import java.util.List;

/**
 * Interface kontrak akses data untuk entitas Pemasukan.
 * Requirement 3.3, 3.5
 */
public interface PemasukanDAO {

    /**
     * Mengambil semua data pemasukan dari database.
     *
     * @return List berisi semua Pemasukan, atau list kosong jika tidak ada data
     */
    List<Pemasukan> findAll();

    /**
     * Mencari pemasukan berdasarkan ID.
     *
     * @param id id_pemasukan yang dicari
     * @return objek Pemasukan jika ditemukan, atau null jika tidak ada
     */
    Pemasukan findById(int id);

    /**
     * Menyimpan data pemasukan baru ke database.
     *
     * @param pemasukan objek Pemasukan yang akan disimpan
     * @return true jika berhasil, false jika gagal
     */
    boolean save(Pemasukan pemasukan);

    /**
     * Memperbarui data pemasukan yang sudah ada di database.
     *
     * @param pemasukan objek Pemasukan dengan data yang sudah diperbarui
     * @return true jika berhasil, false jika gagal
     */
    boolean update(Pemasukan pemasukan);

    /**
     * Menghapus pemasukan berdasarkan ID.
     *
     * @param id id_pemasukan yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    boolean delete(int id);

    /**
     * Mencari semua pemasukan berdasarkan tanggal tertentu.
     *
     * @param tanggal tanggal yang dijadikan filter
     * @return List berisi Pemasukan yang sesuai tanggal, atau list kosong jika tidak ada
     */
    List<Pemasukan> findByTanggal(java.sql.Date tanggal);
}
