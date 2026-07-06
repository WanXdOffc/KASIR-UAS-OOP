package guibyme.model;

import java.sql.Date;

/**
 * Entitas yang merepresentasikan tabel pemasukan di database.
 * Kolom: id_pemasukan | tanggal | id_produk | quantity | total | deskripsi
 */
public class Pemasukan {

    private int    idPemasukan;
    private Date   tanggal;
    private int    idProduk;
    private int    quantity;
    private double total;
    private String deskripsi;

    /** Konstruktor no-arg */
    public Pemasukan() {}

    /** Konstruktor tanpa deskripsi (kompatibilitas kode lama) */
    public Pemasukan(int idPemasukan, int idProduk, int quantity, double total, Date tanggal) {
        this.idPemasukan = idPemasukan;
        this.tanggal     = tanggal;
        this.idProduk    = idProduk;
        this.quantity    = quantity;
        this.total       = total;
        this.deskripsi   = null;
    }

    /** Konstruktor lengkap */
    public Pemasukan(int idPemasukan, Date tanggal, int idProduk, int quantity, double total, String deskripsi) {
        this.idPemasukan = idPemasukan;
        this.tanggal     = tanggal;
        this.idProduk    = idProduk;
        this.quantity    = quantity;
        this.total       = total;
        this.deskripsi   = deskripsi;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public int    getIdPemasukan() { return idPemasukan; }
    public Date   getTanggal()     { return tanggal; }
    public int    getIdProduk()    { return idProduk; }
    public int    getQuantity()    { return quantity; }
    public double getTotal()       { return total; }
    public String getDeskripsi()   { return deskripsi; }

    // ── Setters ──────────────────────────────────────────────────────────────

    public void setIdPemasukan(int idPemasukan) { this.idPemasukan = idPemasukan; }
    public void setTanggal(Date tanggal)         { this.tanggal = tanggal; }
    public void setIdProduk(int idProduk)         { this.idProduk = idProduk; }
    public void setQuantity(int quantity)         { this.quantity = quantity; }
    public void setTotal(double total)             { this.total = total; }
    public void setDeskripsi(String deskripsi)     { this.deskripsi = deskripsi; }

    @Override
    public String toString() {
        return "Pemasukan{id=" + idPemasukan
                + ", tanggal=" + tanggal
                + ", idProduk=" + idProduk
                + ", quantity=" + quantity
                + ", total=" + total
                + ", deskripsi='" + deskripsi + "'}";
    }
}
