package guibyme.controller;

import guibyme.dao.DetailTransaksiDAO;
import guibyme.dao.PengeluaranDAO;
import guibyme.dao.TransaksiDAO;
import guibyme.model.DetailTransaksi;
import guibyme.model.Pengeluaran;
import guibyme.model.Transaksi;
import java.util.List;

/**
 * Controller untuk kalkulasi saldo bersih pada fitur cetak resi (V2).
 * Pemasukan = sum total_harga dari tabel transaksi
 * Pengeluaran = sum total dari tabel pengeluaran
 */
public class ResiController {

    private final TransaksiDAO       transaksiDAO;
    private final DetailTransaksiDAO detailDAO;
    private final PengeluaranDAO     pengeluaranDAO;

    /**
     * Konstruktor V2 — gunakan TransaksiDAO + DetailTransaksiDAO + PengeluaranDAO.
     */
    public ResiController(TransaksiDAO transaksiDAO,
                          DetailTransaksiDAO detailDAO,
                          PengeluaranDAO pengeluaranDAO) {
        this.transaksiDAO   = transaksiDAO;
        this.detailDAO      = detailDAO;
        this.pengeluaranDAO = pengeluaranDAO;
    }

    /**
     * Total pemasukan (sum total_harga transaksi) pada tanggal tertentu.
     */
    public double getTotalPemasukan(java.sql.Date tanggal) {
        return transaksiDAO.getTotalByTanggal(tanggal);
    }

    /**
     * Total pengeluaran pada tanggal tertentu.
     */
    public double getTotalPengeluaran(java.sql.Date tanggal) {
        return pengeluaranDAO.findByTanggal(tanggal)
                .stream()
                .mapToDouble(Pengeluaran::getTotal)
                .sum();
    }

    /**
     * Saldo bersih = pemasukan - pengeluaran.
     */
    public double getSaldoBersih(java.sql.Date tanggal) {
        return getTotalPemasukan(tanggal) - getTotalPengeluaran(tanggal);
    }

    /**
     * Daftar transaksi penjualan pada tanggal tertentu (beserta nama kasir).
     */
    public List<Transaksi> getTransaksiByTanggal(java.sql.Date tanggal) {
        return transaksiDAO.findByTanggal(tanggal);
    }

    /**
     * Detail item (detail_transaksi) untuk satu transaksi tertentu.
     */
    public List<DetailTransaksi> getDetailByTransaksi(int idTransaksi) {
        return detailDAO.findByTransaksi(idTransaksi);
    }

    /**
     * Daftar pengeluaran pada tanggal tertentu.
     */
    public List<Pengeluaran> getPengeluaranByTanggal(java.sql.Date tanggal) {
        return pengeluaranDAO.findByTanggal(tanggal);
    }
}
