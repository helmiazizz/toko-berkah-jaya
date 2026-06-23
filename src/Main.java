import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Clean White Modern Theme
        Color bgPrimary = new Color(245, 247, 250);
        Color bgWhite = Color.WHITE;
        Color textDark = new Color(31, 41, 55);
        Color textSecondary = new Color(107, 114, 128);
        Color accent = new Color(59, 130, 246);
        Color border = new Color(229, 231, 235);

        UIManager.put("Panel.background", bgPrimary);
        UIManager.put("OptionPane.background", bgWhite);
        UIManager.put("OptionPane.messageForeground", textDark);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Button.background", accent);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Label.foreground", textDark);
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("TextField.background", bgWhite);
        UIManager.put("TextField.foreground", textDark);
        UIManager.put("TextField.caretForeground", textDark);
        UIManager.put("ComboBox.background", bgWhite);
        UIManager.put("ComboBox.foreground", textDark);

        // Table styling
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.background", bgWhite);
        UIManager.put("Table.foreground", textDark);
        UIManager.put("Table.gridColor", border);
        UIManager.put("Table.showGrid", true);
        UIManager.put("Table.intercellSpacing", new Dimension(1, 1));
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", textDark);
        UIManager.put("Table.rowHeight", 36);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TableHeader.background", new Color(249, 250, 251));
        UIManager.put("TableHeader.foreground", textSecondary);
        UIManager.put("ScrollPane.background", bgWhite);
        UIManager.put("Viewport.background", bgWhite);

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}
