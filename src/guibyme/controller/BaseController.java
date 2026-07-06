package guibyme.controller;

import java.util.List;

/**
 * Interface kontrak untuk semua controller entitas.
 *
 * Prinsip OOP:
 * - Abstraction       : mendefinisikan kontrak CRUD tanpa implementasi
 * - Dependency Inversion : UI bergantung ke interface ini, bukan ke
 *                          implementasi konkret (ProductController, dst.)
 * - Generic Type <T>  : satu interface bisa dipakai untuk semua entitas
 *
 * Semua controller entitas (Product, Pengeluaran, dll.) wajib
 * mengimplementasikan interface ini sehingga pola operasinya konsisten.
 *
 * @param <T> tipe model entitas, contoh: Product, Pengeluaran, DetailTransaksi
 */
public interface BaseController<T> {

    /**
     * Mengambil semua data entitas dari database.
     *
     * @return List semua entitas, atau list kosong jika tidak ada data
     */
    List<T> loadAll();

    /**
     * Mencari entitas berdasarkan kata kunci.
     * Implementasi menentukan field mana yang digunakan untuk pencarian.
     *
     * @param keyword kata kunci; jika null/kosong kembalikan semua data
     * @return List entitas yang cocok dengan keyword
     */
    List<T> search(String keyword);

    /**
     * Menyimpan entitas baru ke database.
     * Validasi input dilakukan di dalam implementasi — bukan di UI.
     *
     * @param entity objek entitas yang akan disimpan
     * @return true jika berhasil, false jika gagal (termasuk validasi gagal)
     */
    boolean save(T entity);

    /**
     * Menghapus entitas dari database berdasarkan ID.
     *
     * @param id primary key entitas yang akan dihapus
     * @return true jika berhasil, false jika gagal
     */
    boolean delete(int id);
}
