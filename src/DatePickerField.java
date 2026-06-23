import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class DatePickerField extends JPanel {
    private JTextField txtDate;
    private Calendar selectedDate;
    private Calendar viewDate;
    private JPopupMenu popup;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    private final Color ACCENT = new Color(59, 130, 246);
    private final Color BG_FIELD = new Color(249, 250, 251);
    private final Color BORDER = new Color(209, 213, 219);
    private final Color TEXT_DARK = new Color(31, 41, 55);
    private final Color TEXT_GRAY = new Color(107, 114, 128);

    public DatePickerField() {
        selectedDate = Calendar.getInstance();
        viewDate = (Calendar) selectedDate.clone();
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);
        setPreferredSize(new Dimension(150, 34));

        txtDate = new JTextField(sdf.format(selectedDate.getTime()));
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDate.setBackground(BG_FIELD);
        txtDate.setForeground(TEXT_DARK);
        txtDate.setEditable(false);
        txtDate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        txtDate.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 4)));
        txtDate.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showCalendar(); }
        });

        add(txtDate, BorderLayout.CENTER);
    }

    private void showCalendar() {
        viewDate = (Calendar) selectedDate.clone();
        popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(BORDER));
        popup.add(buildCalendarPanel());
        popup.show(this, 0, getHeight());
    }

    private void refreshPopup() {
        popup.removeAll();
        popup.add(buildCalendarPanel());
        popup.pack();
        popup.revalidate();
        popup.repaint();
    }

    private JPanel buildCalendarPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // === Header: < Month Year > ===
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        String[] months = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};

        JButton btnPrev = new JButton("<");
        btnPrev.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrev.setForeground(ACCENT);
        btnPrev.setBackground(Color.WHITE);
        btnPrev.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnPrev.setFocusPainted(false);
        btnPrev.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrev.addActionListener(e -> {
            viewDate.add(Calendar.MONTH, -1);
            refreshPopup();
        });

        JButton btnNext = new JButton(">");
        btnNext.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnNext.setForeground(ACCENT);
        btnNext.setBackground(Color.WHITE);
        btnNext.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        btnNext.setFocusPainted(false);
        btnNext.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNext.addActionListener(e -> {
            viewDate.add(Calendar.MONTH, 1);
            refreshPopup();
        });

        JLabel lblMonth = new JLabel(
            months[viewDate.get(Calendar.MONTH)] + " " + viewDate.get(Calendar.YEAR),
            SwingConstants.CENTER);
        lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMonth.setForeground(TEXT_DARK);

        header.add(btnPrev, BorderLayout.WEST);
        header.add(lblMonth, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        // === Day grid ===
        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        grid.setBackground(Color.WHITE);

        String[] dayNames = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
        for (String d : dayNames) {
            JLabel lbl = new JLabel(d, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(TEXT_GRAY);
            lbl.setPreferredSize(new Dimension(32, 22));
            grid.add(lbl);
        }

        Calendar cal = (Calendar) viewDate.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstDay = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun
        int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        Calendar today = Calendar.getInstance();
        boolean sameMonthAsSelected = (viewDate.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH)
            && viewDate.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR));
        boolean sameMonthAsToday = (viewDate.get(Calendar.MONTH) == today.get(Calendar.MONTH)
            && viewDate.get(Calendar.YEAR) == today.get(Calendar.YEAR));

        // Empty cells before first day
        for (int i = 0; i < firstDay; i++) {
            grid.add(new JLabel(""));
        }

        for (int day = 1; day <= maxDay; day++) {
            final int d = day;
            boolean isSelected = sameMonthAsSelected && (day == selectedDate.get(Calendar.DAY_OF_MONTH));
            boolean isToday = sameMonthAsToday && (day == today.get(Calendar.DAY_OF_MONTH));

            JButton btn = new JButton(String.valueOf(day)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (isSelected) {
                        g2.setColor(ACCENT);
                        g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                        g2.setColor(Color.WHITE);
                    } else if (isToday) {
                        g2.setColor(new Color(219, 234, 254));
                        g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                        g2.setColor(ACCENT);
                    } else {
                        g2.setColor(TEXT_DARK);
                    }
                    g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            };
            btn.setPreferredSize(new Dimension(32, 28));
            btn.setOpaque(false);
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                selectedDate = (Calendar) viewDate.clone();
                selectedDate.set(Calendar.DAY_OF_MONTH, d);
                txtDate.setText(sdf.format(selectedDate.getTime()));
                popup.setVisible(false);
            });
            grid.add(btn);
        }

        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    public String getDateText() {
        return txtDate.getText();
    }

    public void setDate(Calendar cal) {
        selectedDate = (Calendar) cal.clone();
        viewDate = (Calendar) cal.clone();
        txtDate.setText(sdf.format(selectedDate.getTime()));
    }

    public Calendar getSelectedDate() {
        return (Calendar) selectedDate.clone();
    }
}
