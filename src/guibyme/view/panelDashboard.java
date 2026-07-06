/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package guibyme.view;

/**
 *
 * @author iketu
 */
public class panelDashboard extends javax.swing.JPanel {
    
    
    // CLASS CUSTOM RENDERER UNTUK PEMASUKAN & PENGELUARAN
    class TransaksiRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            // Font tebal khas Style Neo Brutalism
            setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
            
            // Rata tengah atau kiri (ubah ke LEFT jika ingin rata kiri)
            setHorizontalAlignment(javax.swing.JLabel.CENTER); 

            // Efek saat baris di-klik oleh user (Warna Highlight)
            if (isSelected) {
                setBackground(new java.awt.Color(32, 30, 35)); // Hitam pekat
                setForeground(java.awt.Color.WHITE);           // Teks putih
            } else {
                // Logika warna blok background berdasarkan teks "Pemasukan" atau "Pengeluaran"
                if (value != null) {
                    String jenisTransaksi = value.toString().trim().toLowerCase();
                    
                    if (jenisTransaksi.contains("pemasukan") || jenisTransaksi.contains("pendapatan")) {
                        setBackground(new java.awt.Color(200, 255, 200)); // Background Hijau Muda
                        setForeground(new java.awt.Color(0, 150, 0));     // Teks Hijau Tua
                    } 
                    else if (jenisTransaksi.contains("pengeluaran")) {
                        setBackground(new java.awt.Color(255, 200, 200)); // Background Merah Muda
                        setForeground(new java.awt.Color(200, 0, 0));     // Teks Merah Tua
                    } 
                    else {
                        // Jika isinya selain pemasukan/pengeluaran, gunakan warna default
                        setBackground(table.getBackground());
                        setForeground(table.getForeground());
                    }
                } else {
                    setBackground(table.getBackground());
                    setForeground(table.getForeground());
                }
            }
            return this;
        }
    }

    private guibyme.controller.TransaksiController transaksiController;
    private guibyme.controller.PengeluaranController pengeluaranController;
    private guibyme.controller.ProductController productController;

    // Tabel transaksi terbaru — gabungan transaksi + pengeluaran
    private java.util.List<Object[]> transaksiList = new java.util.ArrayList<>();
    private int currentPage = 1;
    private static final int PAGE_SIZE = 10;
    private javax.swing.table.DefaultTableModel tableModel;

    /**
     * Creates new form panelOverview
     */
    public panelDashboard() {
        initComponents();
        
        table_Transaksi.getTableHeader().setReorderingAllowed(false);
        
        table_Transaksi.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Atur warna Background dan Text Header
                setBackground(new java.awt.Color(135, 127, 193)); // Unggu
                setForeground(new java.awt.Color(32, 30, 35));    // Teks Hitam Gelap
                setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
                setHorizontalAlignment(javax.swing.JLabel.CENTER);
                
                // Tambahkan border tebal hitam di setiap sel header
                setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(32, 30, 35), 2));
                return this;
            }
        });
        
        table_Transaksi.getColumnModel().getColumn(1).setCellRenderer(new TransaksiRenderer());
        
        tableModel = (javax.swing.table.DefaultTableModel) table_Transaksi.getModel();
        transaksiController = new guibyme.controller.TransaksiController(
            new guibyme.dao.impl.TransaksiDAOImpl(),
            new guibyme.dao.impl.DetailTransaksiDAOImpl()
        );
        pengeluaranController = new guibyme.controller.PengeluaranController(new guibyme.dao.impl.PengeluaranDAOImpl());
        productController = new guibyme.controller.ProductController(new guibyme.dao.impl.ProductDAOImpl());

        // Tampilkan info user yang sedang login di jLabel1
        String namaUser = guibyme.config.SessionManager.getUsername();
        String roleUser = guibyme.config.SessionManager.getCurrentUser() != null
                          ? guibyme.config.SessionManager.getCurrentUser().getRole()
                          : "tamu";
        jLabel1.setText("Transaksi Terbaru  \u2014  Login sebagai: "
                         + namaUser + " (" + roleUser + ")");

        loadDashboardData();
    }

    /**
     * Memuat dan menampilkan data ringkasan untuk dashboard.
     * Menghitung total pemasukan dan pengeluaran hari ini,
     * serta menampilkan jumlah stok barang yang tersedia.
     *
     * Requirements: 6.3
     */
    private void loadDashboardData() {
        // Muat semua produk untuk total stok
        java.util.List<guibyme.model.Product> allProducts = productController.loadAll();

        // Ambil semua transaksi (pemasukan) dan pengeluaran
        java.util.List<guibyme.model.Transaksi> allTransaksi = transaksiController.loadAll();
        java.util.List<guibyme.model.Pengeluaran> allPengeluaran = pengeluaranController.loadAll();

        // Hitung total hari ini
        java.time.LocalDate todayLocal = java.time.LocalDate.now();

        double totalPemasukan = allTransaksi.stream()
                .filter(t -> t.getTanggal() != null
                        && t.getTanggal().toLocalDate().equals(todayLocal))
                .mapToDouble(guibyme.model.Transaksi::getTotalHarga)
                .sum();

        double totalPengeluaran = allPengeluaran.stream()
                .filter(p -> p.getTanggal() != null
                        && p.getTanggal().toLocalDate().equals(todayLocal))
                .mapToDouble(guibyme.model.Pengeluaran::getTotal)
                .sum();

        lb_Perjualan.setText("Rp" + String.format("%,.0f", totalPemasukan));
        lb_Pengeluaran.setText("Rp" + String.format("%,.0f", totalPengeluaran));
        lb_Pendapatan.setText("Rp" + String.format("%,.0f", totalPemasukan - totalPengeluaran));
        lb_StokBarang.setText(allProducts.size() + " Barang");

        // Bangun list transaksi gabungan untuk tabel
        transaksiList.clear();
        for (guibyme.model.Transaksi t : allTransaksi) {
            String kasir = t.getNamaKasir() != null ? t.getNamaKasir() : "Kasir";
            transaksiList.add(new Object[]{
                t.getTanggal(),
                "Pemasukan",
                "Nota#" + t.getIdTransaksi() + " — " + kasir,
                "Rp" + String.format("%,.0f", t.getTotalHarga())
            });
        }
        for (guibyme.model.Pengeluaran p : allPengeluaran) {
            String kategori   = p.getKategori()   != null ? p.getKategori()   : "Lain-lain";
            String keterangan = p.getKeterangan() != null ? p.getKeterangan() : "";
            transaksiList.add(new Object[]{
                p.getTanggal(),
                "Pengeluaran",
                kategori + (keterangan.isEmpty() ? "" : " — " + keterangan),
                "Rp" + String.format("%,.0f", p.getTotal())
            });
        }
        // Urutkan dari terbaru ke terlama
        transaksiList.sort((a, b) -> {
            java.sql.Date da = (java.sql.Date) a[0];
            java.sql.Date db = (java.sql.Date) b[0];
            if (da == null && db == null) return 0;
            if (da == null) return 1;
            if (db == null) return -1;
            return db.compareTo(da);
        });
        currentPage = 1;
        renderTransaksiPage();
    }

    private void renderTransaksiPage() {
        tableModel.setRowCount(0);
        int totalPages = (int) Math.ceil((double) transaksiList.size() / PAGE_SIZE);
        if (totalPages == 0) totalPages = 1;
        int start = (currentPage - 1) * PAGE_SIZE;
        int end   = Math.min(start + PAGE_SIZE, transaksiList.size());
        for (int i = start; i < end; i++) {
            tableModel.addRow(transaksiList.get(i));
        }
        lb_Pagination.setText("Page " + currentPage + " of " + totalPages);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pn_Cards = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lb_Perjualan = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lb_Pengeluaran = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lb_Pendapatan = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        lb_StokBarang = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        pn_Table = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table_Transaksi = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        btnBackPage = new javax.swing.JLabel();
        lb_Pagination = new javax.swing.JLabel();
        btnNextPage = new javax.swing.JLabel();

        pn_Cards.setPreferredSize(new java.awt.Dimension(1189, 200));
        pn_Cards.setLayout(new java.awt.GridLayout(1, 4, 20, 0));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 6, 0, 0, new java.awt.Color(135, 127, 193)));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel3.setText("Penjualan hari ini");
        jLabel3.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        lb_Perjualan.setFont(new java.awt.Font("SansSerif", 1, 40)); // NOI18N
        lb_Perjualan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lb_Perjualan.setText("Rp25.000");
        lb_Perjualan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Cash.png"))); // NOI18N
        jLabel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_Perjualan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 22, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(46, Short.MAX_VALUE)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_Perjualan)
                .addGap(8, 8, 8))
        );

        pn_Cards.add(jPanel1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 6, 0, 0, new java.awt.Color(204, 0, 51)));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel4.setText("Pengeluaran");
        jLabel4.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        lb_Pengeluaran.setFont(new java.awt.Font("SansSerif", 1, 40)); // NOI18N
        lb_Pengeluaran.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lb_Pengeluaran.setText("Rp25.000");
        lb_Pengeluaran.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Down Arrow.png"))); // NOI18N
        jLabel7.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lb_Pengeluaran, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 22, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(46, Short.MAX_VALUE)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_Pengeluaran)
                .addGap(8, 8, 8))
        );

        pn_Cards.add(jPanel2);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 6, 0, 0, new java.awt.Color(0, 255, 204)));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel6.setText("Pendapatan");
        jLabel6.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        lb_Pendapatan.setFont(new java.awt.Font("SansSerif", 1, 40)); // NOI18N
        lb_Pendapatan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lb_Pendapatan.setText("Rp25.000");
        lb_Pendapatan.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Up Arrow.png"))); // NOI18N
        jLabel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lb_Pendapatan, javax.swing.GroupLayout.DEFAULT_SIZE, 241, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap(46, Short.MAX_VALUE)
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_Pendapatan)
                .addGap(8, 8, 8))
        );

        pn_Cards.add(jPanel3);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 6, 0, 0, new java.awt.Color(255, 153, 51)));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel8.setText("Stok Barang");
        jLabel8.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        lb_StokBarang.setFont(new java.awt.Font("SansSerif", 1, 40)); // NOI18N
        lb_StokBarang.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lb_StokBarang.setText("10 Barang");
        lb_StokBarang.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Error.png"))); // NOI18N
        jLabel10.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 16, 0, 0));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lb_StokBarang, javax.swing.GroupLayout.DEFAULT_SIZE, 241, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(46, Short.MAX_VALUE)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lb_StokBarang)
                .addGap(8, 8, 8))
        );

        pn_Cards.add(jPanel4);

        pn_Table.setBackground(new java.awt.Color(255, 255, 255));
        pn_Table.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(204, 204, 204)));
        pn_Table.setPreferredSize(new java.awt.Dimension(466, 560));

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        jLabel1.setText("Transaksi Terbaru");

        table_Transaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tanggal", "Jenis", "Keterangan", "Jumlah"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table_Transaksi.setFillsViewportHeight(true);
        table_Transaksi.setGridColor(new java.awt.Color(204, 204, 204));
        table_Transaksi.setRowHeight(44);
        table_Transaksi.setShowHorizontalLines(true);
        table_Transaksi.setShowVerticalLines(true);
        jScrollPane1.setViewportView(table_Transaksi);
        if (table_Transaksi.getColumnModel().getColumnCount() > 0) {
            table_Transaksi.getColumnModel().getColumn(0).setResizable(false);
            table_Transaksi.getColumnModel().getColumn(1).setResizable(false);
            table_Transaksi.getColumnModel().getColumn(2).setResizable(false);
            table_Transaksi.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel5.setOpaque(false);

        btnBackPage.setBackground(new java.awt.Color(135, 127, 193));
        btnBackPage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Back To.png"))); // NOI18N
        btnBackPage.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 16, 2, 16));
        btnBackPage.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBackPage.setOpaque(true);
        btnBackPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBackPageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnBackPageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnBackPageMouseExited(evt);
            }
        });
        jPanel5.add(btnBackPage);

        lb_Pagination.setFont(new java.awt.Font("Monospaced", 1, 18)); // NOI18N
        lb_Pagination.setText("Page 1 of 5");
        lb_Pagination.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 6));
        jPanel5.add(lb_Pagination);

        btnNextPage.setBackground(new java.awt.Color(135, 127, 193));
        btnNextPage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Next Page.png"))); // NOI18N
        btnNextPage.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 16, 2, 16));
        btnNextPage.setOpaque(true);
        btnNextPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnNextPageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnNextPageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnNextPageMouseExited(evt);
            }
        });
        jPanel5.add(btnNextPage);

        javax.swing.GroupLayout pn_TableLayout = new javax.swing.GroupLayout(pn_Table);
        pn_Table.setLayout(pn_TableLayout);
        pn_TableLayout.setHorizontalGroup(
            pn_TableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_TableLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pn_TableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pn_TableLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jScrollPane1)
                    .addGroup(pn_TableLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pn_TableLayout.setVerticalGroup(
            pn_TableLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_TableLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 472, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pn_Cards, javax.swing.GroupLayout.DEFAULT_SIZE, 1096, Short.MAX_VALUE)
                    .addComponent(pn_Table, javax.swing.GroupLayout.DEFAULT_SIZE, 1096, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pn_Cards, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pn_Table, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(50, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackPageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBackPageMouseEntered
        btnBackPage.setBackground(new java.awt.Color(105, 15, 133));
    }//GEN-LAST:event_btnBackPageMouseEntered

    private void btnBackPageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBackPageMouseExited
        btnBackPage.setBackground(new java.awt.Color(135,127,193));
    }//GEN-LAST:event_btnBackPageMouseExited

    private void btnBackPageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBackPageMouseClicked
        if (currentPage > 1) {
            currentPage--;
            renderTransaksiPage();
        }
    }//GEN-LAST:event_btnBackPageMouseClicked

    private void btnNextPageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnNextPageMouseClicked
        int totalPages = (int) Math.ceil((double) transaksiList.size() / PAGE_SIZE);
        if (currentPage < totalPages) {
            currentPage++;
            renderTransaksiPage();
        }
    }//GEN-LAST:event_btnNextPageMouseClicked

    private void btnNextPageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnNextPageMouseEntered
        btnNextPage.setBackground(new java.awt.Color(105, 15, 133));
    }//GEN-LAST:event_btnNextPageMouseEntered

    private void btnNextPageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnNextPageMouseExited
        btnNextPage.setBackground(new java.awt.Color(135,127,193));
    }//GEN-LAST:event_btnNextPageMouseExited


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnBackPage;
    private javax.swing.JLabel btnNextPage;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lb_Pagination;
    private javax.swing.JLabel lb_Pendapatan;
    private javax.swing.JLabel lb_Pengeluaran;
    private javax.swing.JLabel lb_Perjualan;
    private javax.swing.JLabel lb_StokBarang;
    private javax.swing.JPanel pn_Cards;
    private javax.swing.JPanel pn_Table;
    private javax.swing.JTable table_Transaksi;
    // End of variables declaration//GEN-END:variables
}
