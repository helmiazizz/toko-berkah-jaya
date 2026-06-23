import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;

public class KategoriPanel extends JPanel {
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

    private JTextField txtId, txtNama;
    private DefaultTableModel tableModel;
    private JTable table;

    public KategoriPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Data Kategori");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(16, 0));
        centerPanel.setOpaque(false);

        // Left form
        JPanel formCard = createRoundedCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        formCard.setPreferredSize(new Dimension(300, 0));

        JLabel formTitle = new JLabel("Form Kategori");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(TEXT_PRIMARY);
        formTitle.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(formTitle);
        formCard.add(Box.createVerticalStrut(16));

        JLabel lblId = new JLabel("ID Kategori");
        lblId.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblId.setForeground(TEXT_SECONDARY);
        lblId.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblId);
        formCard.add(Box.createVerticalStrut(4));
        txtId = createStyledField();
        txtId.setEditable(false);
        txtId.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtId.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(txtId);
        formCard.add(Box.createVerticalStrut(10));

        JLabel lblNama = new JLabel("Nama Kategori");
        lblNama.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblNama.setForeground(TEXT_SECONDARY);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(lblNama);
        formCard.add(Box.createVerticalStrut(4));
        txtNama = createStyledField();
        txtNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtNama.setAlignmentX(LEFT_ALIGNMENT);
        formCard.add(txtNama);
        formCard.add(Box.createVerticalStrut(20));

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        btnPanel.setAlignmentX(LEFT_ALIGNMENT);
        btnPanel.add(createButton("Tambah", ACCENT, e -> tambah()));
        btnPanel.add(createButton("Update", SUCCESS, e -> update()));
        btnPanel.add(createButton("Hapus", DANGER, e -> hapus()));
        btnPanel.add(createButton("Clear", new Color(100, 110, 140), e -> clearForm()));
        formCard.add(btnPanel);
        formCard.add(Box.createVerticalGlue());

        centerPanel.add(formCard, BorderLayout.WEST);

        // Right table
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel tblTitle = new JLabel("Daftar Kategori");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tblTitle.setForeground(TEXT_PRIMARY);
        tableCard.add(tblTitle, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Kategori"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = createStyledTable(tableModel);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtNama.setText(tableModel.getValueAt(row, 1).toString());
                }
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD_BG);
        tableCard.add(sp, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        refreshData();
    }

    private JTextField createStyledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(FIELD_BG); f.setForeground(TEXT_PRIMARY); f.setCaretColor(ACCENT);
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
        t.setRowHeight(34); t.setShowGrid(true);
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

    public void refreshData() {
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM tb_kategori ORDER BY id_kategori");
            while (rs.next()) {
                tableModel.addRow(new Object[]{rs.getInt("id_kategori"), rs.getString("nama_kategori")});
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void tambah() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement("INSERT INTO tb_kategori (nama_kategori) VALUES (?)");
            ps.setString(1, txtNama.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Kategori berhasil ditambahkan!");
            clearForm(); refreshData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void update() {
        if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dan isi nama!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement("UPDATE tb_kategori SET nama_kategori=? WHERE id_kategori=?");
            ps.setString(1, txtNama.getText().trim());
            ps.setInt(2, Integer.parseInt(txtId.getText().trim()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Kategori berhasil diupdate!");
            clearForm(); refreshData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih kategori!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Yakin hapus kategori?", "Konfirmasi",
            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            PreparedStatement ps = conn.prepareStatement("DELETE FROM tb_kategori WHERE id_kategori=?");
            ps.setInt(1, Integer.parseInt(txtId.getText().trim()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus!");
            clearForm(); refreshData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage() +
                "\nPastikan tidak ada barang yang menggunakan kategori ini.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtId.setText(""); txtNama.setText(""); table.clearSelection();
    }
}
