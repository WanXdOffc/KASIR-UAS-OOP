/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package guibyme.view;
public class Dashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dashboard.class.getName());
    
    //Menu aktip
    private javax.swing.JLabel activeMenu = null;

    // Konstanta Warna
    private final java.awt.Color COLOR_DEFAULT = new java.awt.Color(34, 32, 38); // Warna gelap dasar
    private final java.awt.Color COLOR_HOVER = new java.awt.Color(50, 48, 55);   // Warna saat di-hover
    private final java.awt.Color COLOR_ACTIVE = new java.awt.Color(135, 127, 193); // Warna Ungu aktif
    
    private javax.swing.Timer sidebarTimer;
    private boolean isSidebarExpanded = true; // Status awal sidebar terbuka
    private final int MAX_WIDTH = 250;        // Ukuran lebar saat terbuka
    private final int MIN_WIDTH = 65;         // Ukuran lebar saat mengecil (hanya muat ikon)
    private final int SPEED = 30;             // Jumlah pixel perubahan per tick (makin besar makin cepat)

    /**
     * Creates new form Dashboard
     */
    public Dashboard() {
        initComponents();
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        
        // Sambungkan tombol logout ke method doLogout()
        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                doLogout();
            }
        });
        
        // Tampilkan nama user yang login di header (jika tersedia)
        String namaUser = guibyme.config.SessionManager.getUsername();
        if (!"Tamu".equals(namaUser)) {
            headerDesc.setText("Selamat datang, " + namaUser + " \u2014 Ringkasan informasi toko anda");
        }

        // Tambahkan label ID User di pojok kanan header secara programatik
        tambahLabelUserHeader();

        switchPanel(new panelDashboard(), btnOverview, "Dashboard", "Ringkasan informasi toko anda");
    }
    private void setMenuTextVisibility(boolean visible) {
        if (visible) {
            lb_Title.setText("  Kasir"); 
            btnOverview.setText("  Overview");
            btnProduct.setText("  Input Produk");
            btnExpense.setText("  Input Pengeluaran");
            btnIncome.setText("  Input Pemasukan");
            btnDetail.setText("  Detail Transaksi");
            btnCetak.setText("  Cetak Resi");
            btnLogout.setText("  Keluar");
        } else {
            lb_Title.setText("");
            btnOverview.setText("");
            btnProduct.setText("");
            btnExpense.setText("");
            btnIncome.setText("");
            btnDetail.setText("");
            btnCetak.setText("");
            btnLogout.setText("");
        }
    }
    
    //animasi sideebar
    private void toggleSidebar() {
        // Jika animasi sebelumnya masih berjalan, abaikan klik baru agar tidak error
        if (sidebarTimer != null && sidebarTimer.isRunning()) {
            return;
        }

        // Tentukan target lebar berikutnya berdasarkan status saat ini
        final int targetWidth = isSidebarExpanded ? MIN_WIDTH : MAX_WIDTH;

        // Jika tujuannya MENGECEIL (hide text), kita hapus teksnya di AWAL animasi agar rapi
        if (isSidebarExpanded) {
            setMenuTextVisibility(false);
        }

        // Timer mengeksekusi kode di dalamnya setiap 10 milidetik
        sidebarTimer = new javax.swing.Timer(10, new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int currentWidth = pn_Sidebar.getWidth();

                if (isSidebarExpanded) {
                    // Proses Mengecilkan
                    currentWidth -= SPEED;
                    if (currentWidth <= targetWidth) {
                        currentWidth = targetWidth;
                        sidebarTimer.stop();
                        isSidebarExpanded = false; // Ubah status menjadi tertutup
                    }
                } else {
                    // Proses Melebarkan
                    currentWidth += SPEED;
                    if (currentWidth >= targetWidth) {
                        currentWidth = targetWidth;
                        sidebarTimer.stop();
                        isSidebarExpanded = true; // Ubah status menjadi terbuka
                        // Tampilkan teks KEMBALI setelah animasi melebar selesai
                        setMenuTextVisibility(true);
                    }
                }

                // Terapkan ukuran baru ke panel sidebar
                pn_Sidebar.setPreferredSize(new java.awt.Dimension(currentWidth, pn_Sidebar.getHeight()));

                // Refresh layout utama agar pn_Body ikut melebar secara responsif
                pn_Sidebar.revalidate();
                pn_Sidebar.repaint();
            }
        });

        // Jalankan timer animasi
        sidebarTimer.start();
    }
    
    private void switchPanel(javax.swing.JPanel newPanel, javax.swing.JLabel clickedMenu, String judul, String deskripsi) {
        // Bungkus panel dengan JScrollPane agar bisa di-scroll
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(newPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        scrollPane.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        // Panel switch
        pn_Content.removeAll();
        pn_Content.add(scrollPane, java.awt.BorderLayout.CENTER);
        pn_Content.repaint();
        pn_Content.revalidate();
        
        //set header
        headerTitle.setText(judul);
        headerDesc.setText(deskripsi);

        // 2. Reset warna menu aktif yang lama kembali ke warna default
        if (activeMenu != null) {
            activeMenu.setBackground(COLOR_DEFAULT);
        }

        // 3. Update menu aktif menjadi menu yang baru di-klik
        activeMenu = clickedMenu;

        // 4. Ubah warna menu yang baru di-klik menjadi ungu
        if (activeMenu != null) {
            activeMenu.setBackground(COLOR_ACTIVE);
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

        pn_Sidebar = new javax.swing.JPanel();
        lb_Title = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        btnOverview = new javax.swing.JLabel();
        btnProduct = new javax.swing.JLabel();
        btnExpense = new javax.swing.JLabel();
        btnIncome = new javax.swing.JLabel();
        btnLogout = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        btnCetak = new javax.swing.JLabel();
        btnDetail = new javax.swing.JLabel();
        pn_Body = new javax.swing.JPanel();
        pn_Header = new javax.swing.JPanel();
        btnMenu = new javax.swing.JLabel();
        headerTitle = new javax.swing.JLabel();
        headerDesc = new javax.swing.JLabel();
        pn_Content = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        pn_Sidebar.setBackground(new java.awt.Color(34, 32, 38));
        pn_Sidebar.setPreferredSize(new java.awt.Dimension(250, 768));

        lb_Title.setBackground(new java.awt.Color(135, 127, 193));
        lb_Title.setFont(new java.awt.Font("SansSerif", 1, 24)); // NOI18N
        lb_Title.setForeground(new java.awt.Color(255, 255, 255));
        lb_Title.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Checkout1.png"))); // NOI18N
        lb_Title.setText("Kasir");
        lb_Title.setIconTextGap(6);

        btnOverview.setBackground(new java.awt.Color(34, 32, 38));
        btnOverview.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnOverview.setForeground(new java.awt.Color(255, 255, 255));
        btnOverview.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Performance Macbook.png"))); // NOI18N
        btnOverview.setText("Dashboard");
        btnOverview.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnOverview.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnOverview.setIconTextGap(8);
        btnOverview.setOpaque(true);
        btnOverview.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnOverviewMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnOverviewMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnOverviewMouseExited(evt);
            }
        });

        btnProduct.setBackground(new java.awt.Color(34, 32, 38));
        btnProduct.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnProduct.setForeground(new java.awt.Color(255, 255, 255));
        btnProduct.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Box.png"))); // NOI18N
        btnProduct.setText("Input Produk");
        btnProduct.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnProduct.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnProduct.setIconTextGap(8);
        btnProduct.setOpaque(true);
        btnProduct.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnProductMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnProductMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnProductMouseExited(evt);
            }
        });

        btnExpense.setBackground(new java.awt.Color(34, 32, 38));
        btnExpense.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnExpense.setForeground(new java.awt.Color(255, 255, 255));
        btnExpense.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Login Rounded Up.png"))); // NOI18N
        btnExpense.setText("Input Pengeluaran");
        btnExpense.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnExpense.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnExpense.setIconTextGap(8);
        btnExpense.setOpaque(true);
        btnExpense.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnExpenseMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnExpenseMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnExpenseMouseExited(evt);
            }
        });

        btnIncome.setBackground(new java.awt.Color(34, 32, 38));
        btnIncome.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnIncome.setForeground(new java.awt.Color(255, 255, 255));
        btnIncome.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Move Down.png"))); // NOI18N
        btnIncome.setText("Input Pemasukan");
        btnIncome.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnIncome.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnIncome.setIconTextGap(8);
        btnIncome.setOpaque(true);
        btnIncome.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnIncomeMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnIncomeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnIncomeMouseExited(evt);
            }
        });

        btnLogout.setBackground(new java.awt.Color(34, 32, 38));
        btnLogout.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Import.png"))); // NOI18N
        btnLogout.setText("Input Produk");
        btnLogout.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLogout.setIconTextGap(8);
        btnLogout.setOpaque(true);
        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogoutMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogoutMouseExited(evt);
            }
        });

        btnCetak.setBackground(new java.awt.Color(34, 32, 38));
        btnCetak.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnCetak.setForeground(new java.awt.Color(255, 255, 255));
        btnCetak.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Print.png"))); // NOI18N
        btnCetak.setText("Cetak Resi");
        btnCetak.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnCetak.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCetak.setIconTextGap(8);
        btnCetak.setOpaque(true);
        btnCetak.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnCetakMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCetakMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCetakMouseExited(evt);
            }
        });

        btnDetail.setBackground(new java.awt.Color(34, 32, 38));
        btnDetail.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        btnDetail.setForeground(new java.awt.Color(255, 255, 255));
        btnDetail.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Transaction.png"))); // NOI18N
        btnDetail.setText("Detail Transaksi");
        btnDetail.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnDetail.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDetail.setIconTextGap(8);
        btnDetail.setOpaque(true);
        btnDetail.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDetailMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnDetailMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnDetailMouseExited(evt);
            }
        });

        javax.swing.GroupLayout pn_SidebarLayout = new javax.swing.GroupLayout(pn_Sidebar);
        pn_Sidebar.setLayout(pn_SidebarLayout);
        pn_SidebarLayout.setHorizontalGroup(
            pn_SidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addComponent(jSeparator2)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pn_SidebarLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pn_SidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnOverview, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pn_SidebarLayout.createSequentialGroup()
                        .addComponent(lb_Title)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(btnProduct, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                    .addComponent(btnExpense, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                    .addComponent(btnIncome, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                    .addComponent(btnCetak, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE)
                    .addComponent(btnDetail, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE))
                .addContainerGap())
        );
        pn_SidebarLayout.setVerticalGroup(
            pn_SidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pn_SidebarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lb_Title, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnOverview, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExpense, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnIncome, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDetail, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnCetak, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 79, Short.MAX_VALUE)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        getContentPane().add(pn_Sidebar, java.awt.BorderLayout.WEST);

        pn_Body.setLayout(new java.awt.BorderLayout());

        pn_Header.setBackground(new java.awt.Color(255, 255, 255));
        pn_Header.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(153, 153, 153)));
        pn_Header.setPreferredSize(new java.awt.Dimension(740, 70));
        pn_Header.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnMenu.setBackground(new java.awt.Color(255, 255, 255));
        btnMenu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/guibyme/assets/Menu.png"))); // NOI18N
        btnMenu.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 1, 1, 1, new java.awt.Color(153, 153, 153)));
        btnMenu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnMenu.setOpaque(true);
        btnMenu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnMenuMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnMenuMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnMenuMouseExited(evt);
            }
        });
        pn_Header.add(btnMenu, new org.netbeans.lib.awtextra.AbsoluteConstraints(8, 10, 52, 50));

        headerTitle.setFont(new java.awt.Font("Sans Serif Collection", 1, 18)); // NOI18N
        headerTitle.setText("Dashboard");
        pn_Header.add(headerTitle, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 350, 30));

        headerDesc.setFont(new java.awt.Font("Monospaced", 0, 14)); // NOI18N
        headerDesc.setText("Ringkasan informasi toko anda");
        pn_Header.add(headerDesc, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 30, 350, -1));

        pn_Body.add(pn_Header, java.awt.BorderLayout.PAGE_START);

        pn_Content.setLayout(new java.awt.CardLayout());
        pn_Body.add(pn_Content, java.awt.BorderLayout.CENTER);

        getContentPane().add(pn_Body, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnMenuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnMenuMouseClicked
        toggleSidebar();
    }//GEN-LAST:event_btnMenuMouseClicked

    private void btnOverviewMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnOverviewMouseEntered
        if (btnOverview != activeMenu) {
            btnOverview.setBackground(COLOR_HOVER);
        }
    }//GEN-LAST:event_btnOverviewMouseEntered

    private void btnOverviewMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnOverviewMouseExited
        if (btnOverview != activeMenu) {
            btnOverview.setBackground(COLOR_DEFAULT);
        }
    }//GEN-LAST:event_btnOverviewMouseExited

    private void btnMenuMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnMenuMouseEntered
        btnMenu.setBackground(new java.awt.Color(153,153,153));
    }//GEN-LAST:event_btnMenuMouseEntered

    private void btnMenuMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnMenuMouseExited
        btnMenu.setBackground(new java.awt.Color(255,255,255));
    }//GEN-LAST:event_btnMenuMouseExited

    private void btnProductMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProductMouseEntered
        if (btnProduct != activeMenu) {
            btnProduct.setBackground(COLOR_HOVER);
        }
    }//GEN-LAST:event_btnProductMouseEntered

    private void btnProductMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProductMouseExited
        if (btnProduct != activeMenu) {
            btnProduct.setBackground(COLOR_DEFAULT);
        }
    }//GEN-LAST:event_btnProductMouseExited

    private void btnExpenseMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnExpenseMouseEntered
        if (btnExpense != activeMenu) {
            btnExpense.setBackground(COLOR_HOVER);
        }
    }//GEN-LAST:event_btnExpenseMouseEntered

    private void btnExpenseMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnExpenseMouseExited
        if (btnExpense != activeMenu) {
            btnExpense.setBackground(COLOR_DEFAULT);
        }
    }//GEN-LAST:event_btnExpenseMouseExited

    private void btnIncomeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnIncomeMouseEntered
        if (btnIncome != activeMenu) {
            btnIncome.setBackground(COLOR_HOVER);
        }
    }//GEN-LAST:event_btnIncomeMouseEntered

    private void btnIncomeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnIncomeMouseExited
        if (btnIncome != activeMenu) {
            btnIncome.setBackground(COLOR_DEFAULT);
        }
    }//GEN-LAST:event_btnIncomeMouseExited

    private void btnLogoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnLogoutMouseEntered
        btnLogout.setBackground(new java.awt.Color(231, 76, 60));
    }//GEN-LAST:event_btnLogoutMouseEntered

    private void btnLogoutMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnLogoutMouseExited
        btnLogout.setBackground(new java.awt.Color(32, 30, 35));
    }//GEN-LAST:event_btnLogoutMouseExited

    // Logout: hapus sesi dan kembali ke LoginForm
    private void doLogout() {
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin keluar dari aplikasi?",
            "Konfirmasi Keluar",
            javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            new guibyme.controller.LoginController(
                new guibyme.dao.impl.UserDAOImpl()
            ).logout();
            dispose();
            new guibyme.view.LoginForm().setVisible(true);
        }
    }

    /**
     * Menambahkan panel info user (ID, nama, role) ke pojok kanan header secara programatik.
     * Dipanggil sekali di constructor setelah initComponents().
     */
    private void tambahLabelUserHeader() {
        int    idUser   = guibyme.config.SessionManager.getIdUser();
        String username = guibyme.config.SessionManager.getUsername();
        String role     = guibyme.config.SessionManager.getCurrentUser() != null
                          ? guibyme.config.SessionManager.getCurrentUser().getRole()
                          : "tamu";

        // Panel kontainer info user
        javax.swing.JPanel pnUser = new javax.swing.JPanel();
        pnUser.setLayout(new java.awt.BorderLayout(4, 0));
        pnUser.setBackground(new java.awt.Color(34, 32, 38));
        pnUser.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createMatteBorder(0, 0, 3, 3, new java.awt.Color(135, 127, 193)),
            javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));

        // Ikon user
        javax.swing.JLabel iconUser = new javax.swing.JLabel();
        try {
            iconUser.setIcon(new javax.swing.ImageIcon(
                getClass().getResource("/guibyme/assets/User.png")));
        } catch (Exception ignored) {}
        iconUser.setPreferredSize(new java.awt.Dimension(32, 32));
        pnUser.add(iconUser, java.awt.BorderLayout.WEST);

        // Teks info: baris atas = ID + nama, baris bawah = role
        javax.swing.JPanel pnTeks = new javax.swing.JPanel(new java.awt.GridLayout(2, 1, 0, 0));
        pnTeks.setOpaque(false);

        javax.swing.JLabel lbNama = new javax.swing.JLabel(
            "ID #" + idUser + "  \u2014  " + username);
        lbNama.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        lbNama.setForeground(java.awt.Color.WHITE);

        javax.swing.JLabel lbRole = new javax.swing.JLabel(role.toUpperCase());
        lbRole.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        lbRole.setForeground(new java.awt.Color(135, 127, 193)); // ungu muda

        pnTeks.add(lbNama);
        pnTeks.add(lbRole);
        pnUser.add(pnTeks, java.awt.BorderLayout.CENTER);

        // Ukur lebar panel agar muat konten
        pnUser.setPreferredSize(new java.awt.Dimension(220, 50));

        // Tambahkan ke pn_Header menggunakan ComponentListener agar tahu lebar header
        // AbsoluteLayout wajib menerima constraint — gunakan koordinat awal di kanan header
        // Lebar header saat init mungkin 0 (belum pack), pakai nilai fallback 800
        int headerW = pn_Header.getWidth() > 0 ? pn_Header.getWidth() : 800;
        int pw = 220, ph = 50;
        int initX = headerW - pw - 16;
        int initY = 10;

        pn_Header.add(pnUser,
            new org.netbeans.lib.awtextra.AbsoluteConstraints(initX, initY, pw, ph));

        // Perbarui posisi secara dinamis saat header di-resize (misal maximize window)
        pn_Header.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = pn_Header.getWidth();
                pnUser.setBounds(w - pw - 16, initY, pw, ph);
            }
        });

        pn_Header.revalidate();
        pn_Header.repaint();
    }
    private void btnOverviewMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnOverviewMouseClicked
        switchPanel(new panelDashboard(), btnOverview, "Dashboard", "Ringkasan informasi toko anda");
    }//GEN-LAST:event_btnOverviewMouseClicked

    private void btnProductMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProductMouseClicked
        switchPanel(new panelProduct(), btnProduct, "Input Produk", "Kelola data produk dan stok barang");
    }//GEN-LAST:event_btnProductMouseClicked

    private void btnExpenseMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnExpenseMouseClicked
        switchPanel(new panelPengeluaran(), btnExpense, "Input Pengeluaran", "Kelola data pengeluaran toko");
    }//GEN-LAST:event_btnExpenseMouseClicked

    private void btnIncomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnIncomeMouseClicked
        switchPanel(new panelPemasukan(), btnIncome, "Input Pemasukan", "Kelola data transaksi penjualan");
    }//GEN-LAST:event_btnIncomeMouseClicked

    private void btnCetakMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakMouseClicked
        switchPanel(new panelCetakResi(), btnCetak, "Cetak Resi", "Cetak data resi berdasarkan tanggal");
    }//GEN-LAST:event_btnCetakMouseClicked

    private void btnCetakMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakMouseEntered
        if (btnCetak != activeMenu) {
            btnCetak.setBackground(COLOR_HOVER);
        }
    }//GEN-LAST:event_btnCetakMouseEntered

    private void btnCetakMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCetakMouseExited
        if (btnCetak != activeMenu) {
            btnCetak.setBackground(COLOR_DEFAULT);
        }
    }//GEN-LAST:event_btnCetakMouseExited

    private void btnDetailMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDetailMouseClicked
        switchPanel(new panelDetailTransaksi(), btnDetail, "Detail Transaksi", "Lihat & kelola detail item per nota");
    }//GEN-LAST:event_btnDetailMouseClicked

    private void btnDetailMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDetailMouseEntered
        if (btnDetail != activeMenu) {
            btnDetail.setBackground(COLOR_HOVER);
        }
    }//GEN-LAST:event_btnDetailMouseEntered

    private void btnDetailMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDetailMouseExited
        if (btnDetail != activeMenu) {
            btnDetail.setBackground(COLOR_DEFAULT);
        }
    }//GEN-LAST:event_btnDetailMouseExited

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

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Dashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel btnCetak;
    private javax.swing.JLabel btnDetail;
    private javax.swing.JLabel btnExpense;
    private javax.swing.JLabel btnIncome;
    private javax.swing.JLabel btnLogout;
    private javax.swing.JLabel btnMenu;
    private javax.swing.JLabel btnOverview;
    private javax.swing.JLabel btnProduct;
    private javax.swing.JLabel headerDesc;
    private javax.swing.JLabel headerTitle;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lb_Title;
    private javax.swing.JPanel pn_Body;
    private javax.swing.JPanel pn_Content;
    private javax.swing.JPanel pn_Header;
    private javax.swing.JPanel pn_Sidebar;
    // End of variables declaration//GEN-END:variables
}
