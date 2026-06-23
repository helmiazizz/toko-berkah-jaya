import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    @SuppressWarnings("unused")
    private int idUser;
    private String namaUser, levelUser;
    private JButton activeBtn = null;

    private final Color BG_PRIMARY = new Color(245, 247, 250);
    private final Color SIDEBAR_BG = Color.WHITE;
    private final Color SIDEBAR_HOVER = new Color(243, 244, 246);
    private final Color SIDEBAR_ACTIVE = new Color(59, 130, 246);
    private final Color TEXT_PRIMARY = new Color(31, 41, 55);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);

    public MainFrame(int idUser, String namaUser, String levelUser) {
        this.idUser = idUser;
        this.namaUser = namaUser;
        this.levelUser = levelUser;

        setTitle("Toko Berkah Jaya - Sistem Manajemen Penjualan");
        setSize(1280, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 650));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_PRIMARY);

        // Sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Content area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_PRIMARY);

        contentPanel.add(new DashboardPanel(), "dashboard");
        contentPanel.add(new BarangPanel(), "barang");
        contentPanel.add(new CustomerPanel(), "customer");
        contentPanel.add(new KategoriPanel(), "kategori");
        contentPanel.add(new TransaksiPanel(idUser), "transaksi");
        contentPanel.add(new LaporanPanel(), "laporan");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(229, 231, 235)));

        // Logo section
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));
        logoPanel.setMaximumSize(new Dimension(230, 100));

        JLabel lblLogo;
        try {
            BufferedImage logoImg = ImageIO.read(new File("resources/logo.png"));
            // Create rounded white badge with logo
            int badgeSize = 44;
            BufferedImage badge = new BufferedImage(badgeSize, badgeSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D bg = badge.createGraphics();
            bg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            bg.setColor(Color.WHITE);
            bg.fillRoundRect(0, 0, badgeSize, badgeSize, 10, 10);
            bg.drawImage(logoImg.getScaledInstance(32, 32, Image.SCALE_SMOOTH), 6, 6, null);
            bg.dispose();
            lblLogo = new JLabel("  Berkah Jaya", new ImageIcon(badge), SwingConstants.LEFT);
        } catch (Exception ex) {
            lblLogo = new JLabel("  Berkah Jaya");
        }
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(TEXT_PRIMARY);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoPanel.add(lblLogo);

        JLabel lblSub = new JLabel("Point of Sale System");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(TEXT_SECONDARY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoPanel.add(Box.createVerticalStrut(2));
        logoPanel.add(lblSub);

        sidebar.add(logoPanel);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(229, 231, 235));
        sep.setMaximumSize(new Dimension(230, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(12));

        // Menu label
        JLabel lblMenu = new JLabel("  MENU UTAMA");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenu.setForeground(TEXT_SECONDARY);
        lblMenu.setBorder(BorderFactory.createEmptyBorder(0, 18, 8, 0));
        lblMenu.setMaximumSize(new Dimension(230, 24));
        sidebar.add(lblMenu);

        // Nav buttons
        boolean isAdmin = levelUser.equalsIgnoreCase("Admin");

        JButton btnDashboard = createNavButton("Dashboard", "dashboard");
        JButton btnTransaksi = createNavButton("Transaksi", "transaksi");
        JButton btnCustomer = createNavButton("Data Customer", "customer");

        sidebar.add(btnDashboard);
        sidebar.add(Box.createVerticalStrut(2));

        // Admin-only menus
        if (isAdmin) {
            JButton btnBarang = createNavButton("Data Barang", "barang");
            sidebar.add(btnBarang);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(btnCustomer);
        sidebar.add(Box.createVerticalStrut(2));

        if (isAdmin) {
            JButton btnKategori = createNavButton("Data Kategori", "kategori");
            sidebar.add(btnKategori);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(btnTransaksi);
        sidebar.add(Box.createVerticalStrut(2));

        if (isAdmin) {
            JButton btnLaporan = createNavButton("Laporan", "laporan");
            sidebar.add(btnLaporan);
        }

        // Set dashboard as active
        activeBtn = btnDashboard;
        btnDashboard.setBackground(SIDEBAR_ACTIVE);

        sidebar.add(Box.createVerticalGlue());

        // User info at bottom
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(229, 231, 235));
        sep2.setMaximumSize(new Dimension(230, 1));
        sidebar.add(sep2);

        JPanel userPanel = new JPanel();
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        userPanel.setOpaque(false);
        userPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 8, 20));
        userPanel.setMaximumSize(new Dimension(230, 65));

        JLabel lblName = new JLabel(namaUser);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblName.setForeground(TEXT_PRIMARY);
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        userPanel.add(lblName);

        JLabel lblLevel = new JLabel(levelUser);
        lblLevel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblLevel.setForeground(new Color(59, 130, 246));
        lblLevel.setAlignmentX(Component.LEFT_ALIGNMENT);
        userPanel.add(lblLevel);
        sidebar.add(userPanel);

        // Logout button
        JButton btnLogout = createNavButton("Logout", "logout");
        btnLogout.setForeground(new Color(239, 83, 80));
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(12));

        return sidebar;
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (this == activeBtn) {
                    g2.setColor(SIDEBAR_ACTIVE);
                    g2.fill(new RoundRectangle2D.Float(8, 0, getWidth() - 16, getHeight(), 10, 10));
                    g2.setColor(Color.WHITE);
                } else if (getModel().isRollover()) {
                    g2.setColor(SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(8, 0, getWidth() - 16, getHeight(), 10, 10));
                    g2.setColor(TEXT_PRIMARY);
                } else {
                    g2.setColor(getForeground());
                }
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), 26, y);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_SECONDARY);
        btn.setPreferredSize(new Dimension(230, 40));
        btn.setMaximumSize(new Dimension(230, 40));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);

        btn.addActionListener(e -> {
            if (cardName.equals("logout")) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin logout?", "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dispose();
                    SwingUtilities.invokeLater(() -> {
                        LoginFrame lf = new LoginFrame();
                        lf.setVisible(true);
                    });
                }
                return;
            }
            activeBtn = btn;
            // Refresh panel data when switching
            Component[] comps = contentPanel.getComponents();
            for (Component c : comps) {
                if (c instanceof DashboardPanel && cardName.equals("dashboard")) {
                    ((DashboardPanel) c).refreshData();
                } else if (c instanceof BarangPanel && cardName.equals("barang")) {
                    ((BarangPanel) c).refreshData();
                } else if (c instanceof CustomerPanel && cardName.equals("customer")) {
                    ((CustomerPanel) c).refreshData();
                } else if (c instanceof KategoriPanel && cardName.equals("kategori")) {
                    ((KategoriPanel) c).refreshData();
                } else if (c instanceof TransaksiPanel && cardName.equals("transaksi")) {
                    ((TransaksiPanel) c).refreshData();
                } else if (c instanceof LaporanPanel && cardName.equals("laporan")) {
                    ((LaporanPanel) c).refreshData();
                }
            }
            cardLayout.show(contentPanel, cardName);
            contentPanel.getParent().repaint();
        });
        return btn;
    }
}
