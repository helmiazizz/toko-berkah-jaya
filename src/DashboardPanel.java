import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

public class DashboardPanel extends JPanel {
    private final Color BG = new Color(245, 247, 250);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_PRIMARY = new Color(31, 41, 55);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private final Color TABLE_ROW_ALT = new Color(249, 250, 251);

    private JLabel lblTotalBarang, lblTotalCustomer, lblTotalTransaksi, lblTotalPendapatan;
    private DefaultTableModel tableModel;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Header
        JLabel header = new JLabel("Dashboard");
        header.setFont(new Font("Segoe UI", Font.BOLD, 24));
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setOpaque(false);

        // Cards row
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        lblTotalBarang = new JLabel("0");
        lblTotalCustomer = new JLabel("0");
        lblTotalTransaksi = new JLabel("0");
        lblTotalPendapatan = new JLabel("Rp 0");

        cardsPanel.add(createCard("Total Barang", lblTotalBarang,
            new Color(79, 134, 247), new Color(55, 100, 220)));
        cardsPanel.add(createCard("Total Customer", lblTotalCustomer,
            new Color(72, 187, 120), new Color(50, 160, 95)));
        cardsPanel.add(createCard("Total Transaksi", lblTotalTransaksi,
            new Color(237, 137, 54), new Color(210, 110, 35)));
        cardsPanel.add(createCard("Total Pendapatan", lblTotalPendapatan,
            new Color(190, 75, 219), new Color(155, 50, 190)));

        centerPanel.add(cardsPanel, BorderLayout.NORTH);

        // Recent transactions table
        JPanel tableCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        tableCard.setOpaque(false);
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lblRecent = new JLabel("Transaksi Terbaru");
        lblRecent.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRecent.setForeground(TEXT_PRIMARY);
        lblRecent.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        tableCard.add(lblRecent, BorderLayout.NORTH);

        String[] cols = {"No", "Tanggal", "No. Faktur", "Customer", "Item", "Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = createStyledTable(tableModel);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(CARD_BG);
        tableCard.add(sp, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createCard(String title, JLabel valueLabel, Color c1, Color c2) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(255, 255, 255, 180));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lbl);
        card.add(Box.createVerticalStrut(8));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(valueLabel);

        return card;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(true);
        table.setGridColor(new Color(229, 231, 235));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        // Header
        JTableHeader th = table.getTableHeader();
        th.setBackground(new Color(243, 244, 246));
        th.setForeground(TEXT_SECONDARY);
        th.setFont(new Font("Segoe UI", Font.BOLD, 12));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(229, 231, 235)));
        th.setReorderingAllowed(false);

        // Alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (sel) {
                    setBackground(new Color(219, 234, 254));
                } else {
                    setBackground(r % 2 == 0 ? CARD_BG : TABLE_ROW_ALT);
                }
                setForeground(TEXT_PRIMARY);
                return this;
            }
        });

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(50);

        return table;
    }

    public void refreshData() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        try (Connection conn = Koneksi.getConnection()) {
            if (conn == null) return;

            // Total barang
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM tb_barang");
            if (rs.next()) lblTotalBarang.setText(String.valueOf(rs.getInt(1)));

            // Total customer
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM tb_customer");
            if (rs.next()) lblTotalCustomer.setText(String.valueOf(rs.getInt(1)));

            // Total transaksi
            rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM tb_penjualan");
            if (rs.next()) lblTotalTransaksi.setText(String.valueOf(rs.getInt(1)));

            // Total pendapatan
            rs = conn.createStatement().executeQuery(
                "SELECT COALESCE(SUM(total_bayar),0) FROM tb_penjualan");
            if (rs.next()) lblTotalPendapatan.setText(nf.format(rs.getDouble(1)));

            // Recent transactions (header-level)
            tableModel.setRowCount(0);
            String sql = "SELECT p.tgl_transaksi, p.no_faktur, c.nama_customer, " +
                "p.total_bayar, COUNT(d.id_detail) AS jumlah_item " +
                "FROM tb_penjualan p " +
                "LEFT JOIN tb_customer c ON p.id_customer=c.id_customer " +
                "LEFT JOIN tb_detail_penjualan d ON p.id_jual=d.id_jual " +
                "GROUP BY p.id_jual " +
                "ORDER BY p.id_jual DESC LIMIT 10";
            rs = conn.createStatement().executeQuery(sql);
            int no = 1;
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    no++,
                    rs.getString("tgl_transaksi"),
                    rs.getString("no_faktur"),
                    rs.getString("nama_customer"),
                    rs.getInt("jumlah_item") + " item",
                    nf.format(rs.getDouble("total_bayar"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
