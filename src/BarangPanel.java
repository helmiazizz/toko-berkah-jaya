import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class BarangPanel extends JPanel {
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

    private JTextField txtId, txtNama, txtSatuan, txtHarga, txtStok, txtSearch;
    private JComboBox<String> cmbKategori;
    private DefaultTableModel tableModel;
    private JTable table;
    private java.util.List<Integer> kategoriIds = new java.util.ArrayList<>();

    public BarangPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Data Barang");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(16, 0));
        contentPanel.setOpaque(false);

        // Left: Form
        JPanel formCard = createRoundedCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formCard.setPreferredSize(new Dimension(300, 0));

        JLabel formTitle = new JLabel("Form Barang");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(formTitle);
        formCard.add(Box.createVerticalStrut(16));

        txtId = addFormField(formCard, "ID Barang");
        txtNama = addFormField(formCard, "Nama Barang");

        // Kategori combo
        JLabel lblKat = new JLabel("Kategori");
        lblKat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblKat.setForeground(TEXT_SECONDARY);
        lblKat.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblKat);
        formCard.add(Box.createVerticalStrut(4));

        cmbKategori = new JComboBox<>();
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbKategori.setBackground(FIELD_BG);
        cmbKategori.setForeground(TEXT_PRIMARY);
        cmbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbKategori.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(cmbKategori);
        formCard.add(Box.createVerticalStrut(10));

        txtSatuan = addFormField(formCard, "Satuan");
        txtHarga = addFormField(formCard, "Harga Jual");
        txtStok = addFormField(formCard, "Stok");

        formCard.add(Box.createVerticalStrut(16));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        btnPanel.setAlignmentX(LEFT_ALIGNMENT);

        btnPanel.add(createButton("Tambah", ACCENT, e -> tambahBarang()));
        btnPanel.add(createButton("Update", SUCCESS, e -> updateBarang()));
        btnPanel.add(createButton("Hapus", DANGER, e -> hapusBarang()));
        btnPanel.add(createButton("Clear", new Color(100, 110, 140), e -> clearForm()));
        formCard.add(btnPanel);

        contentPanel.add(formCard, BorderLayout.WEST);

        // Right: Table
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search bar
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        JLabel lblSearch = new JLabel("Cari: ");
        lblSearch.setForeground(TEXT_SECONDARY);
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchPanel.add(lblSearch, BorderLayout.WEST);
        txtSearch = createStyledField();
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { searchData(); }
        });
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        tableCard.add(searchPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Barang", "Kategori", "Satuan", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = createStyledTable(tableModel);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { fillFormFromTable(); }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD_BG);
        tableCard.add(sp, BorderLayout.CENTER);

        contentPanel.add(tableCard, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        loadKategori();
        refreshData();
    }

    private JTextField addFormField(JPanel parent, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        JTextField field = createStyledField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
        return field;
    }

    private JTextField createStyledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(FIELD_BG);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return f;
    }

    private JPanel createRoundedCard() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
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
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hover ? color.brighter() : color;
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(0, 36));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(al);
        return btn;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(CARD_BG);
        t.setForeground(TEXT_PRIMARY);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(34);
        t.setShowGrid(true);
        t.setGridColor(new Color(229, 231, 235)); t.setIntercellSpacing(new Dimension(1, 1));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(TEXT_PRIMARY);
        t.setFillsViewportHeight(true);

        JTableHeader th = t.getTableHeader();
        th.setBackground(new Color(243, 244, 246));
        th.setForeground(TEXT_SECONDARY);
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));
        th.setReorderingAllowed(false);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v,
                boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tbl, v, sel, foc, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) setBackground(new Color(219, 234, 254));
                else setBackground(r % 2 == 0 ? CARD_BG : TABLE_ALT);
                setForeground(TEXT_PRIMARY);
                return this;
            }
        });
        return t;
    }

    private void loadKategori() {
        cmbKategori.removeAllItems();
        kategoriIds.clear();
        cmbKategori.addItem("-- Pilih Kategori --");
        kategoriIds.add(0);
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM tb_kategori ORDER BY nama_kategori");
            while (rs.next()) {
                kategoriIds.add(rs.getInt("id_kategori"));
                cmbKategori.addItem(rs.getString("nama_kategori"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void refreshData() {
        loadKategori();
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                "LEFT JOIN tb_kategori k ON b.id_kategori=k.id_kategori ORDER BY b.id_barang";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("nama_kategori") != null ? rs.getString("nama_kategori") : "-",
                    rs.getString("satuan"),
                    nf.format(rs.getDouble("harga_jual")),
                    rs.getInt("stok")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void searchData() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            String sql = "SELECT b.*, k.nama_kategori FROM tb_barang b " +
                "LEFT JOIN tb_kategori k ON b.id_kategori=k.id_kategori " +
                "WHERE LOWER(b.nama_barang) LIKE ? OR LOWER(b.id_barang) LIKE ? ORDER BY b.id_barang";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("nama_kategori") != null ? rs.getString("nama_kategori") : "-",
                    rs.getString("satuan"),
                    nf.format(rs.getDouble("harga_jual")),
                    rs.getInt("stok")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtNama.setText(tableModel.getValueAt(row, 1).toString());
        String kat = tableModel.getValueAt(row, 2).toString();
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).equals(kat)) { cmbKategori.setSelectedIndex(i); break; }
        }
        txtSatuan.setText(tableModel.getValueAt(row, 3).toString());
        // Parse harga from formatted string
        String hargaStr = tableModel.getValueAt(row, 4).toString()
            .replaceAll("[^0-9,.]", "").replace(".", "").replace(",", ".");
        try {
            double harga = Double.parseDouble(hargaStr);
            txtHarga.setText(String.valueOf((int) harga));
        } catch (Exception e) { txtHarga.setText(""); }
        txtStok.setText(tableModel.getValueAt(row, 5).toString());
        txtId.setEditable(false);
    }

    private void tambahBarang() {
        if (!validateForm()) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            String sql = "INSERT INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok) VALUES (?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtId.getText().trim());
            ps.setInt(2, kategoriIds.get(cmbKategori.getSelectedIndex()));
            ps.setString(3, txtNama.getText().trim());
            ps.setString(4, txtSatuan.getText().trim());
            ps.setDouble(5, Double.parseDouble(txtHarga.getText().trim()));
            ps.setInt(6, Integer.parseInt(txtStok.getText().trim()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data barang berhasil ditambahkan!");
            clearForm();
            refreshData();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "ID Barang sudah ada!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBarang() {
        if (!validateForm()) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            String sql = "UPDATE tb_barang SET id_kategori=?, nama_barang=?, satuan=?, harga_jual=?, stok=? WHERE id_barang=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriIds.get(cmbKategori.getSelectedIndex()));
            ps.setString(2, txtNama.getText().trim());
            ps.setString(3, txtSatuan.getText().trim());
            ps.setDouble(4, Double.parseDouble(txtHarga.getText().trim()));
            ps.setInt(5, Integer.parseInt(txtStok.getText().trim()));
            ps.setString(6, txtId.getText().trim());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Data barang berhasil diupdate!");
                clearForm();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusBarang() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus barang ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement("DELETE FROM tb_barang WHERE id_barang=?");
            ps.setString(1, txtId.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data barang berhasil dihapus!");
            clearForm();
            refreshData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage() +
                "\nPastikan barang tidak sedang digunakan di transaksi.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty() ||
            txtHarga.getText().trim().isEmpty() || txtStok.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (cmbKategori.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(txtHarga.getText().trim());
            Integer.parseInt(txtStok.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        txtId.setText(""); txtNama.setText(""); txtSatuan.setText("");
        txtHarga.setText(""); txtStok.setText("");
        cmbKategori.setSelectedIndex(0);
        txtId.setEditable(true);
        table.clearSelection();
    }
}
