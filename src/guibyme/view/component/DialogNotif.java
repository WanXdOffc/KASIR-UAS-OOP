/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package guibyme.view.component;

/**
 *
 * @author iketu
 */
public class DialogNotif extends javax.swing.JDialog {
    
    // Variabel statis untuk melacak notifikasi yang sedang aktif (agar bisa menumpuk)
    private static java.util.List<DialogNotif> daftarNotifAktif = new java.util.ArrayList<>();
    
    private javax.swing.Timer timer;
    private int durasiTotal = 3000; // 3000 ms = 3 detik
    private int waktuSisa = 3000;
    private javax.swing.JFrame frameInduk;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DialogNotif.class.getName());

    /**
     * Creates new form DialogNotif
     */
    public DialogNotif(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }
    
    public void tampilkanToast(javax.swing.JFrame parentFrame, String pesan, String tipe) {
        this.frameInduk = parentFrame;
        lbl_Pesan.setText(pesan);
        
        // Agar pengguna tetap bisa mengetik/klik di form utama saat notif muncul
        this.setFocusableWindowState(false); 
        // --- STYLING WARNA NEO BRUTALISM ---
        java.awt.Color biru = new java.awt.Color(59, 130, 246);
        java.awt.Color kuning = new java.awt.Color(234, 179, 8);
        java.awt.Color merah = new java.awt.Color(239, 68, 68);
        java.awt.Color hitam = new java.awt.Color(32, 30, 35);
        
        // --- STYLING BORDER NEO BRUTALISM UNTUK WADAH UTAMA ---
        // 1. Membuat garis luar hitam tebal (3px)
        javax.swing.border.Border garisLuar = javax.swing.BorderFactory.createLineBorder(hitam, 3);
        
        // 2. Membuat bayangan keras (solid shadow) di kanan & bawah (6px tebalnya)
        javax.swing.border.Border bayanganKeras = javax.swing.BorderFactory.createMatteBorder(0, 0, 6, 6, hitam);
        
        // 3. Gabungkan keduanya dan terapkan ke panelUtama
        panelUtama.setBorder(javax.swing.BorderFactory.createCompoundBorder(bayanganKeras, garisLuar));
        
        // 4. Buat background asli JDialog menjadi transparan agar bentuk bayangan menonjol
        this.setBackground(new java.awt.Color(0, 0, 0, 0));
        
        switch (tipe.toUpperCase()) {
            case "SAVE":
                panelProgress.setBackground(biru); // Warna progress bar senada
                break;
            case "EDIT":
                panelProgress.setBackground(kuning);
                break;
            case "DELETE":
                panelProgress.setBackground(merah);
                break;
            default:
                panelProgress.setBackground(hitam);
        }

        // --- LOGIKA PENUMPUKAN (MAKSIMAL 3) ---
        if (daftarNotifAktif.size() >= 3) {
            // Jika sudah ada 3, tutup secara paksa yang paling lama (index 0)
            daftarNotifAktif.get(0).tutupOtomatis(); 
        }
        
        // --- LOGIKA POSISI (KANAN ATAS, DI BAWAH HEADER) ---
        int index = daftarNotifAktif.size();
        int tinggiHeader = 70; // Sesuaikan dengan tinggi header dashboard-mu
        int jarakAntarNotif = 15; // Jarak antar tumpukan notif
        
        // Rumus Posisi X (Kanan): Lebar Frame Utama - Lebar Notif - Jarak Margin
        int targetX = parentFrame.getX() + parentFrame.getWidth() - this.getWidth() - 30;
        
        // Rumus Posisi Y (Atas ke Bawah menumpuk)
        int targetY = parentFrame.getY() + tinggiHeader + (index * (this.getHeight() + jarakAntarNotif));
        
        this.setLocation(targetX, targetY);
        
        // Daftarkan notifikasi ini ke dalam daftar aktif
        daftarNotifAktif.add(this);

        // --- ANIMASI TIMER & PROGRESS BAR ---
        int intervalTick = 15; // Update setiap 15 milidetik (agar mulus)
        int lebarAwal = panelProgress.getWidth(); 
        
        timer = new javax.swing.Timer(intervalTick, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                waktuSisa -= intervalTick;
                
                if (waktuSisa <= 0) {
                    tutupOtomatis();
                } else {
                    // Kalkulasi lebar baru untuk efek menyusut
                    int lebarBaru = (int) ((double) waktuSisa / durasiTotal * lebarAwal);
                    
                    // Update ukuran lebarnya saja, tinggi dan koordinat awal tetap
                    panelProgress.setSize(lebarBaru, panelProgress.getHeight());
                }
            }
        });
        
        this.setVisible(true);
        timer.start();
    }
    
    private void tutupOtomatis() {
        if (timer != null) {
            timer.stop();
        }
        this.dispose(); // Hapus notif dari layar
        daftarNotifAktif.remove(this); // Hapus dari daftar memori
        
        geserNotifikasiSisaNaik();
    }

    private void geserNotifikasiSisaNaik() {
        int tinggiHeader = 70;
        int jarakAntarNotif = 15;
        
        // Menyusun ulang posisi Y untuk notifikasi yang masih tampil
        for (int i = 0; i < daftarNotifAktif.size(); i++) {
            DialogNotif notif = daftarNotifAktif.get(i);
            int targetYBaru = frameInduk.getY() + tinggiHeader + (i * (notif.getHeight() + jarakAntarNotif));
            notif.setLocation(notif.getX(), targetYBaru);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelUtama = new javax.swing.JPanel();
        panelProgress = new javax.swing.JPanel();
        lbl_Pesan = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setAlwaysOnTop(true);
        setUndecorated(true);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelUtama.setBackground(new java.awt.Color(255, 255, 255));

        panelProgress.setBackground(new java.awt.Color(0, 0, 0));
        panelProgress.setPreferredSize(new java.awt.Dimension(100, 5));

        javax.swing.GroupLayout panelProgressLayout = new javax.swing.GroupLayout(panelProgress);
        panelProgress.setLayout(panelProgressLayout);
        panelProgressLayout.setHorizontalGroup(
            panelProgressLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 350, Short.MAX_VALUE)
        );
        panelProgressLayout.setVerticalGroup(
            panelProgressLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 12, Short.MAX_VALUE)
        );

        lbl_Pesan.setFont(new java.awt.Font("Courier New", 1, 16)); // NOI18N
        lbl_Pesan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Alarm.png"))); // NOI18N
        lbl_Pesan.setText("Tampilkan Pesan");
        lbl_Pesan.setIconTextGap(10);

        javax.swing.GroupLayout panelUtamaLayout = new javax.swing.GroupLayout(panelUtama);
        panelUtama.setLayout(panelUtamaLayout);
        panelUtamaLayout.setHorizontalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lbl_Pesan, javax.swing.GroupLayout.DEFAULT_SIZE, 338, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelProgress, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 350, Short.MAX_VALUE))
        );
        panelUtamaLayout.setVerticalGroup(
            panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelUtamaLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lbl_Pesan, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
            .addGroup(panelUtamaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelUtamaLayout.createSequentialGroup()
                    .addGap(0, 58, Short.MAX_VALUE)
                    .addComponent(panelProgress, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        getContentPane().add(panelUtama, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 350, 70));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                DialogNotif dialog = new DialogNotif(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_Pesan;
    private javax.swing.JPanel panelProgress;
    private javax.swing.JPanel panelUtama;
    // End of variables declaration//GEN-END:variables
}
