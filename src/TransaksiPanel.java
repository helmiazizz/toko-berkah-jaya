import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TransaksiPanel extends JPanel {
    private final Color BG = new Color(245, 247, 250);
    private final Color CARD_BG = Color.WHITE;
    private final Color FIELD_BG = new Color(243, 244, 246);
    private final Color FIELD_BORDER = new Color(209, 213, 219);
    private final Color TEXT_PRIMARY = new Color(31, 41, 55);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private final Color ACCENT = new Color(59, 130, 246);
    private final Color SUCCESS = new Color(16, 185, 129);
    private final Color DANGER = new Color(239, 83, 80);
    private final Color TABLE_ALT = new Color(249, 250, 251);

    private JComboBox<String> cmbCustomer, cmbBarang;
    private JTextField txtHarga, txtJumlah, txtSubtotal, txtStokInfo;
    private JLabel lblGrandTotal;
    private DefaultTableModel cartModel, historyModel;
    private JTable cartTable;
    private int idUser;

    private java.util.List<String> customerIds = new java.util.ArrayList<>();
    private java.util.List<String> barangIds = new java.util.ArrayList<>();
    private java.util.List<String> barangNames = new java.util.ArrayList<>();
    private java.util.List<Double> barangHarga = new java.util.ArrayList<>();
    private java.util.List<Integer> barangStok = new java.util.ArrayList<>();

    private final NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public TransaksiPanel(int idUser) {
        this.idUser = idUser;
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Transaksi Penjualan");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);

        // === TOP: Form input ===
        JPanel formCard = createRoundedCard();
        formCard.setLayout(new BorderLayout());
        formCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 14, 10));
        formGrid.setOpaque(false);

        JPanel pCustomer = createFieldPanel("Customer");
        cmbCustomer = new JComboBox<>();
        styleComboBox(cmbCustomer);
        pCustomer.add(cmbCustomer);
        formGrid.add(pCustomer);

        JPanel pBarang = createFieldPanel("Barang");
        cmbBarang = new JComboBox<>();
        styleComboBox(cmbBarang);
        cmbBarang.addActionListener(e -> onBarangSelected());
        pBarang.add(cmbBarang);
        formGrid.add(pBarang);

        JPanel pHarga = createFieldPanel("Harga Satuan");
        txtHarga = createStyledField();
        txtHarga.setEditable(false);
        pHarga.add(txtHarga);
        formGrid.add(pHarga);

        JPanel pStok = createFieldPanel("Stok");
        txtStokInfo = createStyledField();
        txtStokInfo.setEditable(false);
        pStok.add(txtStokInfo);
        formGrid.add(pStok);

        JPanel pJumlah = createFieldPanel("Jumlah");
        txtJumlah = createStyledField();
        txtJumlah.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { hitungSubtotal(); }
        });
        pJumlah.add(txtJumlah);
        formGrid.add(pJumlah);

        JPanel pSubtotal = createFieldPanel("Subtotal");
        txtSubtotal = createStyledField();
        txtSubtotal.setEditable(false);
        txtSubtotal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pSubtotal.add(txtSubtotal);
        formGrid.add(pSubtotal);

        // Buttons: Tambah Keranjang + Hapus Item
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        btnPanel.add(createButton("+ Keranjang", SUCCESS, e -> tambahKeKeranjang()));
        btnPanel.add(createButton("Hapus Item", DANGER, e -> hapusDariKeranjang()));
        formGrid.add(btnPanel);

        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);
        formGrid.add(emptyPanel);

        formCard.add(formGrid, BorderLayout.CENTER);
        centerPanel.add(formCard, BorderLayout.NORTH);

        // === MIDDLE: Cart + Simpan ===
        JPanel middlePanel = new JPanel(new BorderLayout(0, 8));
        middlePanel.setOpaque(false);

        JPanel cartCard = createRoundedCard();
        cartCard.setLayout(new BorderLayout(0, 8));
        cartCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel cartTitle = new JLabel("Keranjang Belanja");
        cartTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cartTitle.setForeground(TEXT_PRIMARY);
        cartCard.add(cartTitle, BorderLayout.NORTH);

        String[] cartCols = {"Barang", "Harga Satuan", "Qty", "Subtotal"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = createStyledTable(cartModel);
        JScrollPane cartSp = new JScrollPane(cartTable);
        cartSp.setBorder(BorderFactory.createEmptyBorder());
        cartSp.getViewport().setBackground(CARD_BG);
        cartSp.setPreferredSize(new Dimension(0, 140));
        cartCard.add(cartSp, BorderLayout.CENTER);

        // Footer: Grand Total + Simpan
        JPanel cartFooter = new JPanel(new BorderLayout(12, 0));
        cartFooter.setOpaque(false);
        cartFooter.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        lblGrandTotal = new JLabel("Total: Rp0");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGrandTotal.setForeground(ACCENT);
        cartFooter.add(lblGrandTotal, BorderLayout.WEST);

        JPanel saveBtnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        saveBtnPanel.setOpaque(false);
        saveBtnPanel.setPreferredSize(new Dimension(300, 38));
        saveBtnPanel.add(createButton("Simpan Transaksi", ACCENT, e -> simpanTransaksi()));
        saveBtnPanel.add(createButton("Reset", new Color(100, 110, 140), e -> resetForm()));
        cartFooter.add(saveBtnPanel, BorderLayout.EAST);

        cartCard.add(cartFooter, BorderLayout.SOUTH);
        middlePanel.add(cartCard, BorderLayout.CENTER);

        // === BOTTOM: History ===
        JPanel historyCard = createRoundedCard();
        historyCard.setLayout(new BorderLayout(0, 8));
        historyCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel histTitle = new JLabel("Riwayat Transaksi Hari Ini");
        histTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        histTitle.setForeground(TEXT_PRIMARY);
        historyCard.add(histTitle, BorderLayout.NORTH);

        String[] histCols = {"No", "No. Faktur", "Customer", "Total", "Kasir"};
        historyModel = new DefaultTableModel(histCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable histTable = createStyledTable(historyModel);
        JScrollPane histSp = new JScrollPane(histTable);
        histSp.setBorder(BorderFactory.createEmptyBorder());
        histSp.getViewport().setBackground(CARD_BG);
        historyCard.add(histSp, BorderLayout.CENTER);

        // Stack cart + history vertically without manual divider
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new GridLayout(2, 1, 0, 12));
        bottomPanel.setOpaque(false);
        bottomPanel.add(middlePanel);
        bottomPanel.add(historyCard);
        centerPanel.add(bottomPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        loadCustomers();
        loadBarang();
        refreshData();
    }

    // === UI Helpers ===
    private JPanel createFieldPanel(String label) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        return p;
    }

    private void styleComboBox(JComboBox<String> cmb) {
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmb.setBackground(FIELD_BG);
        cmb.setForeground(TEXT_PRIMARY);
        cmb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmb.setAlignmentX(LEFT_ALIGNMENT);
    }

    private JTextField createStyledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    private JPanel createRoundedCard() {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
    }

    private JButton createButton(String text, Color color, ActionListener al) {
        JButton btn = new JButton(text) {
            boolean hover = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? color.brighter() : color);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(0, 36));
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(al);
        return btn;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(CARD_BG); t.setForeground(TEXT_PRIMARY);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(32); t.setShowGrid(true);
        t.setGridColor(new Color(229, 231, 235)); t.setIntercellSpacing(new Dimension(1, 1));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setFillsViewportHeight(true);
        JTableHeader th = t.getTableHeader();
        th.setBackground(new Color(243, 244, 246)); th.setForeground(TEXT_SECONDARY);
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));
        th.setReorderingAllowed(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object v,
                boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(sel ? new Color(219, 234, 254) : (r % 2 == 0 ? CARD_BG : TABLE_ALT));
                setForeground(TEXT_PRIMARY);
                return this;
            }
        });
        return t;
    }

    // === Data Loading ===
    private void loadCustomers() {
        cmbCustomer.removeAllItems();
        customerIds.clear();
        cmbCustomer.addItem("-- Pilih Customer --");
        customerIds.add("");
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id_customer, nama_customer FROM tb_customer ORDER BY nama_customer");
            while (rs.next()) {
                customerIds.add(rs.getString("id_customer"));
                cmbCustomer.addItem(rs.getString("id_customer") + " - " + rs.getString("nama_customer"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadBarang() {
        cmbBarang.removeAllItems();
        barangIds.clear(); barangNames.clear();
        barangHarga.clear(); barangStok.clear();
        cmbBarang.addItem("-- Pilih Barang --");
        barangIds.add(""); barangNames.add("");
        barangHarga.add(0.0); barangStok.add(0);
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id_barang, nama_barang, harga_jual, stok FROM tb_barang ORDER BY nama_barang");
            while (rs.next()) {
                barangIds.add(rs.getString("id_barang"));
                barangNames.add(rs.getString("nama_barang"));
                barangHarga.add(rs.getDouble("harga_jual"));
                barangStok.add(rs.getInt("stok"));
                cmbBarang.addItem(rs.getString("id_barang") + " - " + rs.getString("nama_barang"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void onBarangSelected() {
        int idx = cmbBarang.getSelectedIndex();
        if (idx <= 0) { txtHarga.setText(""); txtStokInfo.setText(""); txtSubtotal.setText(""); return; }
        txtHarga.setText(nf.format(barangHarga.get(idx)));
        txtStokInfo.setText(String.valueOf(barangStok.get(idx)));
        hitungSubtotal();
    }

    private void hitungSubtotal() {
        int idx = cmbBarang.getSelectedIndex();
        if (idx <= 0) return;
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            txtSubtotal.setText(nf.format(barangHarga.get(idx) * jumlah));
        } catch (NumberFormatException e) { txtSubtotal.setText(""); }
    }

    // === Cart Operations ===
    private void tambahKeKeranjang() {
        int idx = cmbBarang.getSelectedIndex();
        if (idx <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih barang!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus angka positif!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int stok = barangStok.get(idx);
        if (jumlah > stok) {
            JOptionPane.showMessageDialog(this, "Stok tidak cukup! Tersedia: " + stok, "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idBarang = barangIds.get(idx);
        String namaBarang = barangNames.get(idx);
        double harga = barangHarga.get(idx);
        double subtotal = harga * jumlah;

        // Check if item already in cart, merge qty
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if (cartModel.getValueAt(i, 0).toString().startsWith(idBarang + " - ")) {
                // Can't easily merge, just add as new row
                break;
            }
        }

        cartModel.addRow(new Object[]{
            idBarang + " - " + namaBarang,
            nf.format(harga),
            jumlah,
            nf.format(subtotal)
        });

        updateGrandTotal();
        // Reset barang selection
        cmbBarang.setSelectedIndex(0);
        txtJumlah.setText("");
        txtHarga.setText("");
        txtStokInfo.setText("");
        txtSubtotal.setText("");
    }

    private void hapusDariKeranjang() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item di keranjang!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cartModel.removeRow(row);
        updateGrandTotal();
    }

    private void updateGrandTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String subtotalStr = cartModel.getValueAt(i, 3).toString()
                .replace("Rp", "").replace(".", "").replace(",", ".").trim();
            try { total += Double.parseDouble(subtotalStr); } catch (Exception e) {}
        }
        lblGrandTotal.setText("Total: " + nf.format(total));
    }

    private double getGrandTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            // Recalculate from raw data
            String itemStr = cartModel.getValueAt(i, 0).toString();
            String idBarang = itemStr.split(" - ")[0];
            int qty = Integer.parseInt(cartModel.getValueAt(i, 2).toString());
            int idx = barangIds.indexOf(idBarang);
            if (idx >= 0) {
                total += barangHarga.get(idx) * qty;
            }
        }
        return total;
    }

    // === Save Transaction ===
    private String generateNoFaktur(Connection conn) throws SQLException {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "INV-" + today + "-";
        ResultSet rs = conn.createStatement().executeQuery(
            "SELECT no_faktur FROM tb_penjualan WHERE no_faktur LIKE '" + prefix + "%' ORDER BY no_faktur DESC LIMIT 1");
        int seq = 1;
        if (rs.next()) {
            String last = rs.getString("no_faktur");
            seq = Integer.parseInt(last.substring(last.lastIndexOf("-") + 1)) + 1;
        }
        return prefix + String.format("%03d", seq);
    }

    private void simpanTransaksi() {
        if (cmbCustomer.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih customer!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang kosong! Tambah barang dulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idCustomer = customerIds.get(cmbCustomer.getSelectedIndex());
        double grandTotal = getGrandTotal();

        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            conn.setAutoCommit(false);
            try {
                String noFaktur = generateNoFaktur(conn);

                // Insert header
                PreparedStatement psHeader = conn.prepareStatement(
                    "INSERT INTO tb_penjualan (no_faktur, tgl_transaksi, id_customer, total_bayar, id_user) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS);
                psHeader.setString(1, noFaktur);
                psHeader.setDate(2, Date.valueOf(LocalDate.now()));
                psHeader.setString(3, idCustomer);
                psHeader.setDouble(4, grandTotal);
                psHeader.setInt(5, idUser);
                psHeader.executeUpdate();

                ResultSet keys = psHeader.getGeneratedKeys();
                keys.next();
                int idJual = keys.getInt(1);

                // Insert details + update stok
                PreparedStatement psDetail = conn.prepareStatement(
                    "INSERT INTO tb_detail_penjualan (id_jual, id_barang, harga_satuan, jumlah_beli, subtotal) VALUES (?,?,?,?,?)");
                PreparedStatement psStok = conn.prepareStatement(
                    "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?");

                for (int i = 0; i < cartModel.getRowCount(); i++) {
                    String itemStr = cartModel.getValueAt(i, 0).toString();
                    String idBarang = itemStr.split(" - ")[0];
                    int qty = Integer.parseInt(cartModel.getValueAt(i, 2).toString());
                    int idx = barangIds.indexOf(idBarang);
                    double harga = barangHarga.get(idx);
                    double subtotal = harga * qty;

                    psDetail.setInt(1, idJual);
                    psDetail.setString(2, idBarang);
                    psDetail.setDouble(3, harga);
                    psDetail.setInt(4, qty);
                    psDetail.setDouble(5, subtotal);
                    psDetail.addBatch();

                    psStok.setInt(1, qty);
                    psStok.setString(2, idBarang);
                    psStok.addBatch();
                }
                psDetail.executeBatch();
                psStok.executeBatch();

                conn.commit();
                JOptionPane.showMessageDialog(this,
                    "Transaksi berhasil!\nNo. Faktur: " + noFaktur + "\nTotal: " + nf.format(grandTotal),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetForm();
                loadBarang();
                refreshData();

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // === Refresh & Reset ===
    public void refreshData() {
        loadCustomers();
        loadBarang();
        historyModel.setRowCount(0);
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            String sql = "SELECT p.no_faktur, c.nama_customer, p.total_bayar, u.nama_lengkap " +
                "FROM tb_penjualan p " +
                "LEFT JOIN tb_customer c ON p.id_customer=c.id_customer " +
                "LEFT JOIN tb_user u ON p.id_user=u.id_user " +
                "WHERE p.tgl_transaksi = CURDATE() ORDER BY p.id_jual DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            int no = 1;
            while (rs.next()) {
                historyModel.addRow(new Object[]{
                    no++, rs.getString("no_faktur"), rs.getString("nama_customer"),
                    nf.format(rs.getDouble("total_bayar")), rs.getString("nama_lengkap")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void resetForm() {
        cmbCustomer.setSelectedIndex(0);
        cmbBarang.setSelectedIndex(0);
        txtHarga.setText(""); txtJumlah.setText("");
        txtSubtotal.setText(""); txtStokInfo.setText("");
        cartModel.setRowCount(0);
        lblGrandTotal.setText("Total: Rp0");
    }
}
