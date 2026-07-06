package guibyme.dao;

import guibyme.model.DetailTransaksi;
import java.util.List;

/**
 * Interface (kontrak) untuk akses data tabel {@code detail_transaksi}.
 *
 * Mendefinisikan operasi yang harus diimplementasikan oleh
 * {@link guibyme.dao.impl.DetailTransaksiDAOImpl}.
 *
 * Setiap transaksi (header/nota) memiliki satu atau lebih baris detail
 * yang masing-masing merepresentasikan satu produk yang dibeli.
 * Interface ini menyediakan cara untuk membaca dan mengelola baris-baris tersebut.
 *
 * Prinsip OOP:
 * - Abstraction          : interface mendefinisikan kontrak tanpa implementasi
 * - Dependency Inversion : TransaksiController dan DetailTransaksiController
 *                          bergantung pada interface ini, bukan implementasi konkretnya
 */
public interface DetailTransaksiDAO {

    /**
     * Mengambil semua item belanja untuk satu transaksi tertentu.
     *
     * Query melakukan JOIN ke tabel products agar nama_produk tersedia langsung
     * pada setiap objek {@link DetailTransaksi} tanpa query tambahan.
     * Hasil diurutkan berdasarkan id_detail (urutan penambahan item).
     *
     * @param idTransaksi id_transaksi yang detail itemnya ingin diambil
     * @return {@link List} berisi semua item belanja dalam transaksi tersebut,
     *         atau list kosong jika tidak ada item / terjadi error
     */
    List<DetailTransaksi> findByTransaksi(int idTransaksi);

    /**
     * Menyimpan satu baris baru ke tabel detail_transaksi.
     *
     * Dipanggil untuk setiap item belanja saat menyimpan transaksi baru.
     * Field id_detail diabaikan karena di-generate otomatis oleh database (AUTO_INCREMENT).
     *
     * @param detail objek {@link DetailTransaksi} berisi data item yang akan disimpan;
     *               id_transaksi harus sudah terisi dengan id transaksi yang valid
     * @return {@code true} jika penyimpanan berhasil,
     *         {@code false} jika terjadi error
     */
    boolean save(DetailTransaksi detail);

    /**
     * Menghapus semua item belanja yang berelasi dengan satu transaksi tertentu.
     *
     * Digunakan saat ingin memperbarui seluruh isi nota — hapus semua dulu,
     * lalu simpan ulang dengan data yang baru.
     *
     * @param idTransaksi id_transaksi yang semua detail-nya akan dihapus
     * @return {@code true} jika operasi berhasil (termasuk jika tidak ada yang dihapus),
     *         {@code false} jika terjadi error koneksi
     */
    boolean deleteByTransaksi(int idTransaksi);

    /**
     * Menghapus satu item belanja berdasarkan primary key-nya (id_detail).
     *
     * Digunakan saat pengguna ingin menghapus satu produk tertentu dari nota,
     * tanpa menghapus item lainnya.
     *
     * @param idDetail id_detail dari item yang akan dihapus
     * @return {@code true} jika penghapusan berhasil,
     *         {@code false} jika terjadi error atau item tidak ditemukan
     */
    boolean deleteById(int idDetail);
}
