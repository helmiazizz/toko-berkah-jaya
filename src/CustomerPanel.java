import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;

public class CustomerPanel extends JPanel {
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

    private JTextField txtId, txtNama, txtTelepon, txtSearch;
    private JTextArea txtAlamat;
    private DefaultTableModel tableModel;
    private JTable table;

    public CustomerPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Data Customer");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(16, 0));
        contentPanel.setOpaque(false);

        // Left form
        JPanel formCard = createRoundedCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formCard.setPreferredSize(new Dimension(300, 0));

        JLabel formTitle = new JLabel("Form Customer");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(formTitle);
        formCard.add(Box.createVerticalStrut(16));

        txtId = addFormField(formCard, "ID Customer");
        txtNama = addFormField(formCard, "Nama Customer");

        JLabel lblAlamat = new JLabel("Alamat");
        lblAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAlamat.setForeground(TEXT_SECONDARY);
        lblAlamat.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblAlamat);
        formCard.add(Box.createVerticalStrut(4));

        txtAlamat = new JTextArea(3, 20);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAlamat.setBackground(FIELD_BG);
        txtAlamat.setForeground(TEXT_PRIMARY);
        txtAlamat.setCaretColor(ACCENT);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        JScrollPane alamatSp = new JScrollPane(txtAlamat);
        alamatSp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        alamatSp.setAlignmentX(LEFT_ALIGNMENT);
        alamatSp.setBorder(BorderFactory.createEmptyBorder());
        formCard.add(alamatSp);
        formCard.add(Box.createVerticalStrut(10));

        txtTelepon = addFormField(formCard, "No. Telepon");

        formCard.add(Box.createVerticalStrut(16));

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        btnPanel.setAlignmentX(LEFT_ALIGNMENT);
        btnPanel.add(createButton("Tambah", ACCENT, e -> tambah()));
        btnPanel.add(createButton("Update", SUCCESS, e -> update()));
        btnPanel.add(createButton("Hapus", DANGER, e -> hapus()));
        btnPanel.add(createButton("Clear", new Color(100, 110, 140), e -> clearForm()));
        formCard.add(btnPanel);

        contentPanel.add(formCard, BorderLayout.WEST);

        // Right table
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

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

        String[] cols = {"ID", "Nama Customer", "Alamat", "Telepon"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = createStyledTable(tableModel);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { fillForm(); }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD_BG);
        tableCard.add(sp, BorderLayout.CENTER);

        contentPanel.add(tableCard, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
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
        t.setRowHeight(34); t.setShowGrid(true);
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
                setBackground(sel ? new Color(219, 234, 254) : (r % 2 == 0 ? CARD_BG : TABLE_ALT));
                setForeground(TEXT_PRIMARY);
                return this;
            }
        });
        return t;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM tb_customer ORDER BY id_customer");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_customer"), rs.getString("nama_customer"),
                    rs.getString("alamat"), rs.getString("telepon")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void searchData() {
        String kw = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM tb_customer WHERE LOWER(nama_customer) LIKE ? OR LOWER(id_customer) LIKE ?");
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_customer"), rs.getString("nama_customer"),
                    rs.getString("alamat"), rs.getString("telepon")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(tableModel.getValueAt(row, 0).toString());
        txtNama.setText(tableModel.getValueAt(row, 1).toString());
        txtAlamat.setText(tableModel.getValueAt(row, 2) != null ? tableModel.getValueAt(row, 2).toString() : "");
        txtTelepon.setText(tableModel.getValueAt(row, 3) != null ? tableModel.getValueAt(row, 3).toString() : "");
        txtId.setEditable(false);
    }

    private void tambah() {
        if (!validateForm()) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES (?,?,?,?)");
            ps.setString(1, txtId.getText().trim());
            ps.setString(2, txtNama.getText().trim());
            ps.setString(3, txtAlamat.getText().trim());
            ps.setString(4, txtTelepon.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer berhasil ditambahkan!");
            clearForm(); refreshData();
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "ID Customer sudah ada!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void update() {
        if (!validateForm()) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE tb_customer SET nama_customer=?, alamat=?, telepon=? WHERE id_customer=?");
            ps.setString(1, txtNama.getText().trim());
            ps.setString(2, txtAlamat.getText().trim());
            ps.setString(3, txtTelepon.getText().trim());
            ps.setString(4, txtId.getText().trim());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Customer berhasil diupdate!");
                clearForm(); refreshData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih customer!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Yakin hapus customer ini?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement("DELETE FROM tb_customer WHERE id_customer=?");
            ps.setString(1, txtId.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer berhasil dihapus!");
            clearForm(); refreshData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID dan Nama harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void clearForm() {
        txtId.setText(""); txtNama.setText(""); txtAlamat.setText(""); txtTelepon.setText("");
        txtId.setEditable(true); table.clearSelection();
    }
}
