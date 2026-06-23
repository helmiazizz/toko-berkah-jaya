import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class LaporanPanel extends JPanel {
    private final Color BG = new Color(245, 247, 250);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_PRIMARY = new Color(31, 41, 55);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private final Color ACCENT = new Color(59, 130, 246);
    private final Color TABLE_ALT = new Color(249, 250, 251);

    private DatePickerField dateDari, dateSampai;
    private DefaultTableModel tableModel;
    private JLabel lblTotalPendapatan, lblTotalTransaksi;

    public LaporanPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel header = new JLabel("Laporan Penjualan");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);

        // Filter bar
        JPanel filterCard = createRoundedCard();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        filterCard.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblDari = new JLabel("Dari:");
        lblDari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDari.setForeground(TEXT_SECONDARY);
        filterCard.add(lblDari);

        dateDari = new DatePickerField();
        filterCard.add(dateDari);

        JLabel lblSampai = new JLabel("  Sampai:");
        lblSampai.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSampai.setForeground(TEXT_SECONDARY);
        filterCard.add(lblSampai);

        dateSampai = new DatePickerField();
        filterCard.add(dateSampai);

        // Set default: awal tahun sampai hari ini
        java.util.Calendar cal = java.util.Calendar.getInstance();
        dateSampai.setDate(cal);
        cal.set(java.util.Calendar.MONTH, 0);
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
        dateDari.setDate(cal);

        filterCard.add(Box.createHorizontalStrut(8));
        filterCard.add(createButton("Tampilkan", ACCENT, e -> refreshData()));
        filterCard.add(createButton("Hari Ini", new Color(16, 185, 129), e -> {
            java.util.Calendar today = java.util.Calendar.getInstance();
            dateDari.setDate(today);
            dateSampai.setDate(today);
            refreshData();
        }));
        filterCard.add(createButton("Bulan Ini", new Color(139, 92, 246), e -> {
            java.util.Calendar c = java.util.Calendar.getInstance();
            dateSampai.setDate(c);
            c.set(java.util.Calendar.DAY_OF_MONTH, 1);
            dateDari.setDate(c);
            refreshData();
        }));
        filterCard.add(createButton("Semua", new Color(100, 110, 140), e -> {
            java.util.Calendar c2 = java.util.Calendar.getInstance();
            c2.set(2020, 0, 1);
            dateDari.setDate(c2);
            c2.set(2030, 11, 31);
            dateSampai.setDate(c2);
            refreshData();
        }));

        centerPanel.add(filterCard, BorderLayout.NORTH);

        // Table
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel tblTitle = new JLabel("Riwayat Transaksi");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tblTitle.setForeground(TEXT_PRIMARY);
        tableCard.add(tblTitle, BorderLayout.NORTH);

        String[] cols = {"No", "No. Faktur", "Tanggal", "Customer", "Barang", "Qty", "Harga", "Subtotal", "Kasir"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(tableModel);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD_BG);
        tableCard.add(sp, BorderLayout.CENTER);

        // Summary footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        footer.setOpaque(false);

        lblTotalTransaksi = new JLabel("Total Transaksi: 0");
        lblTotalTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalTransaksi.setForeground(new Color(16, 185, 129));
        footer.add(lblTotalTransaksi);

        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTotalPendapatan.setForeground(ACCENT);
        footer.add(lblTotalPendapatan);

        tableCard.add(footer, BorderLayout.SOUTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        refreshData();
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
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }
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
        btn.setPreferredSize(new Dimension(120, 34));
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
        t.getColumnModel().getColumn(0).setPreferredWidth(40);
        t.getColumnModel().getColumn(4).setPreferredWidth(50);
        return t;
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        double totalPendapatan = 0;
        int totalTrx = 0;

        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;
            String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, b.nama_barang, " +
                "d.harga_satuan, d.jumlah_beli, d.subtotal, u.nama_lengkap " +
                "FROM tb_penjualan p " +
                "LEFT JOIN tb_detail_penjualan d ON p.id_jual=d.id_jual " +
                "LEFT JOIN tb_customer c ON p.id_customer=c.id_customer " +
                "LEFT JOIN tb_barang b ON d.id_barang=b.id_barang " +
                "LEFT JOIN tb_user u ON p.id_user=u.id_user " +
                "WHERE p.tgl_transaksi BETWEEN ? AND ? " +
                "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC, d.id_detail";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, dateDari.getDateText());
            ps.setString(2, dateSampai.getDateText());
            ResultSet rs = ps.executeQuery();
            int no = 1;
            while (rs.next()) {
                double subtotal = rs.getDouble("subtotal");
                totalPendapatan += subtotal;
                totalTrx++;
                tableModel.addRow(new Object[]{
                    no++,
                    rs.getString("no_faktur"),
                    rs.getString("tgl_transaksi"),
                    rs.getString("nama_customer"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah_beli"),
                    nf.format(rs.getDouble("harga_satuan")),
                    nf.format(subtotal),
                    rs.getString("nama_lengkap")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error memuat data",
                "Error", JOptionPane.ERROR_MESSAGE);
        }

        lblTotalTransaksi.setText("Total Item: " + totalTrx);
        lblTotalPendapatan.setText("Total Pendapatan: " + nf.format(totalPendapatan));
    }
}
