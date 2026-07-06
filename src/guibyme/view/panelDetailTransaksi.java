package guibyme.view;

import guibyme.controller.DetailTransaksiController;
import guibyme.controller.ProductController;
import guibyme.dao.impl.DetailTransaksiDAOImpl;
import guibyme.dao.impl.ProductDAOImpl;
import guibyme.model.DetailTransaksi;
import guibyme.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Panel untuk mengelola data Detail Transaksi.
 * Kolom tabel: ID Detail | ID Transaksi | ID Produk | Nama Produk | Quantity | Harga Satuan | Subtotal
 * - id_detail   : auto increment dari DB
 * - id_transaksi: diisi manual, harus ada di tabel transaksi
 * - id_produk   : dipilih dari ComboBox produk
 * - quantity    : diisi manual, harga_satuan otomatis dari produk,
 *                 subtotal = harga_satuan * quantity (otomatis)
 */
public class panelDetailTransaksi extends JPanel {

    // Controllers
    private DetailTransaksiController detailController;
    private ProductController productController;

    // Table
    private DefaultTableModel tableModel;
    private JTable table_Detail;

    // Form fields
    private JTextField inputIdTransaksi;
    private JTextField inputIdProduk;      // read-only, terisi saat pilih combo
    private JComboBox<String> comboProduk;
    private JTextField inputQuantity;
    private JTextField inputHargaSatuan;   // read-only, otomatis
    private JTextField inputSubtotal;      // read-only, otomatis

    // Pagination
    private List<DetailTransaksi> currentList = new java.util.ArrayList<>();
    private int currentPage = 1;
    private static final int PAGE_SIZE = 10;
    private JLabel lb_Pagination;

    // Product cache
    private List<Product> productList = new java.util.ArrayList<>();

    // Tombol & search
    private JLabel btnSave;
    private JLabel btnDelete;
    private JLabel btnBackPage;
    private JLabel btnNextPage;
    private JTextField fl_Search;

    // Format Rupiah
    private static final NumberFormat RUPIAH =
        NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    // ─────────────────────────────────────────────────────────────────────────

    public panelDetailTransaksi() {
        setupControllers();
        initComponents();
        buildTablePanel();
        loadProducts();
        loadDataToTable();
    }

    // ── Setup Controllers ─────────────────────────────────────────────────────

    private void setupControllers() {
        detailController = new DetailTransaksiController(new DetailTransaksiDAOImpl());
        productController = new ProductController(new ProductDAOImpl());
    }

    // ── Load produk ke ComboBox ───────────────────────────────────────────────

    private void loadProducts() {
        productList = productController.loadAll();
        comboProduk.removeAllItems();
        comboProduk.addItem("-- Pilih Produk --");
        for (Product p : productList) {
            comboProduk.addItem(p.getIdProduk() + " - " + p.getNamaProduk());
        }
    }

    // ── Event: pilih produk → isi id produk & harga satuan otomatis ──────────

    private void onProdukSelected() {
        int idx = comboProduk.getSelectedIndex();
        if (idx <= 0) {
            inputIdProduk.setText("");
            inputHargaSatuan.setText("");
            inputSubtotal.setText("");
            return;
        }
        Product p = productList.get(idx - 1); // idx-1 karena item 0 adalah placeholder
        inputIdProduk.setText(String.valueOf(p.getIdProduk()));
        inputHargaSatuan.setText(String.valueOf(p.getHarga()));
        hitungSubtotal();
    }

    // ── Hitung subtotal otomatis via controller ───────────────────────────────

    private void hitungSubtotal() {
        int idx = comboProduk.getSelectedIndex();
        if (idx <= 0) { inputSubtotal.setText(""); return; }
        Product p = productList.get(idx - 1);
        try {
            int qty = Integer.parseInt(inputQuantity.getText().trim());
            // Controller yang menghitung — bukan UI
            double sub = detailController.hitungSubtotal(p, qty);
            inputSubtotal.setText(sub >= 0 ? String.valueOf(sub) : "");
        } catch (NumberFormatException e) {
            inputSubtotal.setText("");
        }
    }

    // ── Load semua detail transaksi ke tabel ──────────────────────────────────

    private void loadDataToTable() {
        // Ambil semua detail dari semua transaksi: load berdasarkan search atau semua
        currentList = detailController.loadAll();
        currentPage = 1;
        renderPage();
    }

    // ── Filter tabel ──────────────────────────────────────────────────────────

    private void filterTable() {
        String keyword = fl_Search.getText().trim();
        currentList = detailController.search(keyword);
        currentPage = 1;
        renderPage();
    }

    // ── Render halaman saat ini ───────────────────────────────────────────────

    private void renderPage() {
        tableModel.setRowCount(0);
        int totalPages = (int) Math.ceil((double) currentList.size() / PAGE_SIZE);
        if (totalPages == 0) totalPages = 1;
        int start = (currentPage - 1) * PAGE_SIZE;
        int end   = Math.min(start + PAGE_SIZE, currentList.size());
        for (int i = start; i < end; i++) {
            DetailTransaksi d = currentList.get(i);
            String namaProduk = d.getNamaProduk() != null ? d.getNamaProduk() : "ID:" + d.getIdProduk();
            tableModel.addRow(new Object[]{
                d.getIdDetail(),
                d.getIdTransaksi(),
                d.getIdProduk(),
                namaProduk,
                d.getQuantity(),
                "Rp " + RUPIAH.format(d.getHargaSatuan()),
                "Rp " + RUPIAH.format(d.getSubtotal())
            });
        }
        lb_Pagination.setText("Page " + currentPage + " of " + totalPages);
    }

    // ── Isi form dari baris tabel yang dipilih ────────────────────────────────

    private void fillFormFromTable(int row) {
        if (row < 0) return;
        inputIdTransaksi.setText(tableModel.getValueAt(row, 1).toString());
        int idProduk = (int) tableModel.getValueAt(row, 2);
        inputIdProduk.setText(String.valueOf(idProduk));
        // Pilih item di combo sesuai id produk
        for (int i = 0; i < productList.size(); i++) {
            if (productList.get(i).getIdProduk() == idProduk) {
                comboProduk.setSelectedIndex(i + 1);
                break;
            }
        }
        inputQuantity.setText(tableModel.getValueAt(row, 4).toString());
        // harga satuan & subtotal terisi dari hitungSubtotal / onProdukSelected
    }

    // ── Clear form ────────────────────────────────────────────────────────────

    private void clearForm() {
        inputIdTransaksi.setText("");
        inputIdProduk.setText("");
        inputQuantity.setText("");
        inputHargaSatuan.setText("");
        inputSubtotal.setText("");
        comboProduk.setSelectedIndex(0);
        table_Detail.clearSelection();
    }

    // ── Toast notifikasi ──────────────────────────────────────────────────────

    private void tampilNotif(String pesan, String tipe) {
        Window w = SwingUtilities.getWindowAncestor(this);
        if (w instanceof JFrame) {
            guibyme.view.component.DialogNotif notif =
                new guibyme.view.component.DialogNotif((JFrame) w, false);
            notif.tampilkanToast((JFrame) w, pesan, tipe);
        }
    }

    // ── Simpan (Save) ─────────────────────────────────────────────────────────

    private void doSave() {
        // UI hanya mengumpulkan data mentah, semua logic ada di controller
        int idx = comboProduk.getSelectedIndex();
        Product produkDipilih = (idx > 0) ? productList.get(idx - 1) : null;

        try {
            boolean ok = detailController.simpanBaru(
                inputIdTransaksi.getText(), // id transaksi (String)
                produkDipilih,              // objek Product — controller yang validasi
                inputQuantity.getText()     // quantity (String)
            );
            if (ok) {
                tampilNotif("Detail transaksi berhasil disimpan!", "SAVE");
            } else {
                tampilNotif("Gagal menyimpan! Pastikan ID Transaksi ada di database.", "DELETE");
            }
        } catch (IllegalArgumentException ex) {
            tampilNotif(ex.getMessage(), "DELETE");
            return;
        }
        loadDataToTable();
        clearForm();
    }

    // ── Hapus (Delete) ────────────────────────────────────────────────────────

    private void doDelete() {
        int selectedRow = table_Detail.getSelectedRow();
        if (selectedRow == -1) {
            tampilNotif("Pilih baris detail yang ingin dihapus!", "DELETE");
            return;
        }
        int idDetail = (int) tableModel.getValueAt(selectedRow, 0);
        boolean ok = detailController.delete(idDetail);
        if (ok) {
            tampilNotif("Detail transaksi berhasil dihapus!", "SAVE");
        } else {
            tampilNotif("Gagal menghapus detail transaksi!", "DELETE");
        }
        loadDataToTable();
        clearForm();
    }

    // ── initComponents ────────────────────────────────────────────────────────

    private void initComponents() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── FORM PANEL (atas) ────────────────────────────────────────────────
        JPanel pnForm = new JPanel(new GridBagLayout());
        pnForm.setBackground(Color.WHITE);
        pnForm.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204), 1, true),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // Judul form
        JLabel lblJudul = new JLabel("Form Input Detail Transaksi");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        pnForm.add(lblJudul, gbc);
        gbc.gridwidth = 1;

        // ── Baris 1: ID Transaksi | Pilih Produk ────────────────────────────
        gbc.gridy = 1; gbc.gridx = 0; gbc.weightx = 0;
        pnForm.add(makeLabel("ID Transaksi"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        inputIdTransaksi = makeTextField(false, false);
        pnForm.add(inputIdTransaksi, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnForm.add(makeLabel("Produk"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        comboProduk = new JComboBox<>();
        comboProduk.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboProduk.setBackground(new Color(34, 32, 38));
        comboProduk.setForeground(Color.WHITE);
        comboProduk.addActionListener(e -> onProdukSelected());
        pnForm.add(comboProduk, gbc);

        // ── Baris 2: ID Produk | Quantity ───────────────────────────────────
        gbc.gridy = 2; gbc.gridx = 0; gbc.weightx = 0;
        pnForm.add(makeLabel("ID Produk"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        inputIdProduk = makeTextField(true, true);
        pnForm.add(inputIdProduk, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnForm.add(makeLabel("Quantity"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        inputQuantity = makeTextField(false, false);
        inputQuantity.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { hitungSubtotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { hitungSubtotal(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { hitungSubtotal(); }
        });
        pnForm.add(inputQuantity, gbc);

        // ── Baris 3: Harga Satuan | Subtotal ────────────────────────────────
        gbc.gridy = 3; gbc.gridx = 0; gbc.weightx = 0;
        pnForm.add(makeLabel("Harga Satuan"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        inputHargaSatuan = makeTextField(true, true);
        pnForm.add(inputHargaSatuan, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        pnForm.add(makeLabel("Subtotal"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5;
        inputSubtotal = makeTextField(true, true);
        pnForm.add(inputSubtotal, gbc);

        // ── Baris 4: Tombol ──────────────────────────────────────────────────
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 4;
        gbc.insets = new Insets(10, 8, 4, 8);
        JPanel pnButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnButtons.setOpaque(false);
        btnSave   = makeButton("Simpan",  new Color(34, 32, 38), "/guibyme/assets/Save.png");
        btnDelete = makeButton("Delete",  new Color(34, 32, 38), "/guibyme/assets/Delete.png");
        btnSave  .addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { doSave(); }
            public void mouseEntered(java.awt.event.MouseEvent e) { btnSave.setBackground(new Color(138, 110, 252)); }
            public void mouseExited (java.awt.event.MouseEvent e) { btnSave.setBackground(new Color(34, 32, 38)); }
        });
        btnDelete.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { doDelete(); }
            public void mouseEntered(java.awt.event.MouseEvent e) { btnDelete.setBackground(new Color(255, 71, 71)); }
            public void mouseExited (java.awt.event.MouseEvent e) { btnDelete.setBackground(new Color(34, 32, 38)); }
        });
        pnButtons.add(btnSave);
        pnButtons.add(btnDelete);
        pnForm.add(pnButtons, gbc);

        add(pnForm, BorderLayout.NORTH);
    }

    // ── Bagian tabel (dipanggil setelah initComponents, ditambah ke CENTER) ──

    // Ini dipanggil langsung di constructor via initComponents chain.
    // Karena kita perlu BorderLayout, kita build tabel setelah form.
    // initComponents() sudah add ke NORTH; sekarang build CENTER di sini.

    private void buildTablePanel() {
        JPanel pnTable = new JPanel(new BorderLayout(6, 6));
        pnTable.setBackground(Color.WHITE);
        pnTable.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204), 1, true),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        // Judul tabel
        JLabel lblTableTitle = new JLabel("Data Detail Transaksi");
        lblTableTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        pnTable.add(lblTableTitle, BorderLayout.NORTH);

        // Search bar
        JPanel pnSearch = new JPanel(new BorderLayout());
        pnSearch.setOpaque(false);
        pnSearch.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        JLabel iconSearch = new JLabel();
        iconSearch.setBackground(new Color(34, 32, 38));
        iconSearch.setOpaque(true);
        iconSearch.setPreferredSize(new Dimension(35, 35));
        try {
            iconSearch.setIcon(new ImageIcon(getClass().getResource("/guibyme/assets/Search.png")));
        } catch (Exception ignored) {}
        fl_Search = new JTextField();
        fl_Search.setBackground(new Color(34, 32, 38));
        fl_Search.setForeground(Color.WHITE);
        fl_Search.setCaretColor(Color.WHITE);
        fl_Search.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fl_Search.setBorder(null);
        fl_Search.addActionListener(e -> filterTable());
        pnSearch.add(iconSearch, BorderLayout.WEST);
        pnSearch.add(fl_Search,  BorderLayout.CENTER);

        // Gabung judul + search
        JPanel pnTop = new JPanel(new BorderLayout(0, 4));
        pnTop.setOpaque(false);
        pnTop.add(lblTableTitle, BorderLayout.NORTH);
        pnTop.add(pnSearch, BorderLayout.CENTER);
        pnTable.add(pnTop, BorderLayout.NORTH);

        // Tabel
        tableModel = new DefaultTableModel(
            new String[]{"ID Detail", "ID Transaksi", "ID Produk", "Nama Produk", "Qty", "Harga Satuan", "Subtotal"},
            0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table_Detail = new JTable(tableModel);
        table_Detail.setRowHeight(40);
        table_Detail.setShowHorizontalLines(true);
        table_Detail.setShowVerticalLines(true);
        table_Detail.setFillsViewportHeight(true);
        table_Detail.getTableHeader().setReorderingAllowed(false);
        table_Detail.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(new Color(135, 127, 193));
                setForeground(new Color(32, 30, 35));
                setFont(new Font("SansSerif", Font.BOLD, 13));
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createLineBorder(new Color(32, 30, 35), 1));
                return this;
            }
        });

        // Klik baris → isi form
        table_Detail.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromTable(table_Detail.getSelectedRow());
        });

        // Lebar kolom
        int[] widths = {80, 110, 90, 220, 60, 130, 130};
        for (int i = 0; i < widths.length; i++) {
            table_Detail.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table_Detail);
        pnTable.add(scroll, BorderLayout.CENTER);

        // Pagination
        JPanel pnPag = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        pnPag.setOpaque(false);
        btnBackPage = makePagBtn("/guibyme/assets/Back To.png");
        btnNextPage = makePagBtn("/guibyme/assets/Next Page.png");
        lb_Pagination = new JLabel("Page 1 of 1");
        lb_Pagination.setFont(new Font("Monospaced", Font.BOLD, 16));
        btnBackPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (currentPage > 1) { currentPage--; renderPage(); }
            }
            public void mouseEntered(java.awt.event.MouseEvent e) { btnBackPage.setBackground(new Color(105, 15, 133)); }
            public void mouseExited (java.awt.event.MouseEvent e) { btnBackPage.setBackground(new Color(135, 127, 193)); }
        });
        btnNextPage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int total = (int) Math.ceil((double) currentList.size() / PAGE_SIZE);
                if (currentPage < total) { currentPage++; renderPage(); }
            }
            public void mouseEntered(java.awt.event.MouseEvent e) { btnNextPage.setBackground(new Color(105, 15, 133)); }
            public void mouseExited (java.awt.event.MouseEvent e) { btnNextPage.setBackground(new Color(135, 127, 193)); }
        });
        pnPag.add(btnBackPage);
        pnPag.add(lb_Pagination);
        pnPag.add(btnNextPage);
        pnTable.add(pnPag, BorderLayout.SOUTH);

        add(pnTable, BorderLayout.CENTER);
    }

    // ── Helper builders ───────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return lbl;
    }

    private JTextField makeTextField(boolean readOnly, boolean dimmed) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tf.setBackground(dimmed ? new Color(60, 58, 65) : new Color(34, 32, 38));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        tf.setPreferredSize(new Dimension(0, 40));
        if (readOnly) tf.setEditable(false);
        return tf;
    }

    private JLabel makeButton(String text, Color bg, String iconPath) {
        JLabel btn = new JLabel(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setPreferredSize(new Dimension(140, 44));
        btn.setIconTextGap(6);
        try {
            btn.setIcon(new ImageIcon(getClass().getResource(iconPath)));
        } catch (Exception ignored) {}
        return btn;
    }

    private JLabel makePagBtn(String iconPath) {
        JLabel btn = new JLabel();
        btn.setBackground(new Color(135, 127, 193));
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        try {
            btn.setIcon(new ImageIcon(getClass().getResource(iconPath)));
        } catch (Exception ignored) {}
        return btn;
    }
}
