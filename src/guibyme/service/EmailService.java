package guibyme.service;

import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Service untuk mengirim notifikasi via email menggunakan JavaMail (SMTP Gmail).
 *
 * Cara pakai:
 *   EmailService.kirim(
 *       "penerima@gmail.com",
 *       "Subjek Email",
 *       "Isi pesan email"
 *   );
 *
 * Persyaratan:
 *   1. Tambahkan javax.mail.jar (atau jakarta.mail.jar) ke Libraries di NetBeans.
 *   2. Aktifkan "App Password" di akun Google pengirim:
 *      Google Account → Security → 2-Step Verification → App passwords
 *      (jangan pakai password akun biasa, gunakan App Password 16 karakter)
 *   3. Isi EMAIL_PENGIRIM dan APP_PASSWORD di bawah.
 */
public class EmailService {

    private static final Logger logger = Logger.getLogger(EmailService.class.getName());

    // ── Konfigurasi akun pengirim ──────────────────────────────────────────
    // Ganti dengan email dan App Password kamu
    private static final String EMAIL_PENGIRIM = "andrewkenny894@gmail.com";
    private static final String APP_PASSWORD    = "sbya umus woin cizrx"; // 16 karakter App Password

    // ── Konfigurasi SMTP Gmail ─────────────────────────────────────────────
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";            // TLS port

    /**
     * Mengirim email secara sinkron di thread yang memanggilnya.
     * Untuk UI, panggil via {@link #kirimAsync(String, String, String)} agar
     * tidak memblokir Event Dispatch Thread.
     *
     * @param tujuan   alamat email penerima
     * @param subjek   subjek email
     * @param isiPesan isi teks email (plain text)
     * @return true jika berhasil terkirim, false jika gagal
     */
    public static boolean kirim(String tujuan, String subjek, String isiPesan) {
        Properties props = new Properties();
        props.put("mail.smtp.auth",            "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host",            SMTP_HOST);
        props.put("mail.smtp.port",            SMTP_PORT);
        props.put("mail.smtp.ssl.trust",       SMTP_HOST);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_PENGIRIM, APP_PASSWORD);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_PENGIRIM, "Kasir App"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(tujuan));
            message.setSubject(subjek, "UTF-8");
            message.setText(isiPesan, "UTF-8");

            Transport.send(message);
            logger.info("Email berhasil dikirim ke: " + tujuan);
            return true;

        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            logger.log(Level.SEVERE, "Gagal mengirim email ke " + tujuan + ": " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * Mengirim email secara ASYNCHRONOUS (non-blocking).
     * Aman dipanggil dari Event Dispatch Thread (tombol/panel Swing).
     * Callback {@code onSelesai} dipanggil di thread background (bukan EDT).
     *
     * Contoh:
     *   EmailService.kirimAsync("tujuan@gmail.com", "Subjek", "Isi",
     *       berhasil -> SwingUtilities.invokeLater(() ->
     *           new DialogNotif(frame, false)
     *               .tampilkanToast(frame,
     *                   berhasil ? "Email terkirim!" : "Gagal kirim email",
     *                   berhasil ? "SAVE" : "DELETE")
     *       )
     *   );
     *
     * @param tujuan     alamat email penerima
     * @param subjek     subjek email
     * @param isiPesan   isi teks email
     * @param onSelesai  callback dengan parameter boolean (true = berhasil)
     */
    public static void kirimAsync(String tujuan, String subjek, String isiPesan,
                                   java.util.function.Consumer<Boolean> onSelesai) {
        new Thread(() -> {
            boolean hasil = kirim(tujuan, subjek, isiPesan);
            if (onSelesai != null) {
                onSelesai.accept(hasil);
            }
        }, "EmailThread").start();
    }

    // ── Template Pesan Siap Pakai ──────────────────────────────────────────

    /**
     * Template: Laporan ringkasan harian.
     *
     * @param tanggal         tanggal laporan, misal "2025-07-05"
     * @param totalPemasukan  total pemasukan hari itu
     * @param totalPengeluaran total pengeluaran hari itu
     * @return String isi pesan yang sudah diformat
     */
    public static String templateLaporanHarian(String tanggal,
                                                double totalPemasukan,
                                                double totalPengeluaran) {
        double saldo = totalPemasukan - totalPengeluaran;
        return  "===================================\n"
              + "   LAPORAN HARIAN KASIR\n"
              + "===================================\n"
              + "Tanggal       : " + tanggal + "\n"
              + "-----------------------------------\n"
              + "Total Pemasukan  : Rp " + String.format("%,.0f", totalPemasukan) + "\n"
              + "Total Pengeluaran: Rp " + String.format("%,.0f", totalPengeluaran) + "\n"
              + "-----------------------------------\n"
              + "Saldo Bersih     : Rp " + String.format("%,.0f", saldo) + "\n"
              + "===================================\n"
              + "\nEmail ini dikirim otomatis oleh Kasir App.";
    }

    /**
     * Template: Peringatan stok produk hampir habis.
     *
     * @param namaProduk nama produk
     * @param stokSisa   jumlah stok yang tersisa
     * @return String isi pesan peringatan stok
     */
    public static String templateStokHampirHabis(String namaProduk, int stokSisa) {
        return  "===================================\n"
              + "   PERINGATAN STOK HAMPIR HABIS\n"
              + "===================================\n"
              + "Produk  : " + namaProduk + "\n"
              + "Stok sisa: " + stokSisa + " unit\n"
              + "-----------------------------------\n"
              + "Segera lakukan restock!\n"
              + "===================================\n"
              + "\nEmail ini dikirim otomatis oleh Kasir App.";
    }

    /**
     * Template: Konfirmasi transaksi penjualan baru.
     *
     * @param namaProduk nama produk yang terjual
     * @param quantity   jumlah yang terjual
     * @param total      total nominal transaksi
     * @param tanggal    tanggal transaksi
     * @return String isi pesan konfirmasi transaksi
     */
    public static String templateTransaksiBaru(String namaProduk, int quantity,
                                                double total, String tanggal) {
        return  "===================================\n"
              + "   TRANSAKSI PENJUALAN BARU\n"
              + "===================================\n"
              + "Tanggal  : " + tanggal + "\n"
              + "Produk   : " + namaProduk + "\n"
              + "Qty      : " + quantity + "\n"
              + "Total    : Rp " + String.format("%,.0f", total) + "\n"
              + "===================================\n"
              + "\nEmail ini dikirim otomatis oleh Kasir App.";
    }
}
