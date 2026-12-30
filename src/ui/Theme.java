package src.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * High-contrast dark-and-light nature-inspired green and white visual theme.
 */
public final class Theme {
    public static final Color PRIMARY_DARK = new Color(20, 74, 28);     // #144A1C Deep Forest Green
    public static final Color PRIMARY = new Color(36, 108, 46);         // #246C2E Rich Leaf Green
    public static final Color PRIMARY_HOVER = new Color(27, 94, 32);    // #1B5E20 Hover Green
    public static final Color PRIMARY_LIGHT = new Color(56, 142, 60);   // #388E3C Accent Green
    public static final Color MINT_BG = new Color(238, 246, 239);       // #EEF6EF Soft Light Mint
    public static final Color TAB_IDLE_BG = new Color(216, 234, 219);   // #D8EADB Soft Tab Green
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_GREEN = new Color(165, 204, 171);  // #A5CCAB
    public static final Color TEXT_DARK = new Color(18, 32, 22);        // #122016 High-Contrast Dark Ink
    public static final Color TEXT_MUTED = new Color(62, 84, 68);       // #3E5444 Readable Slate Green

    public static final Color DANGER = new Color(183, 28, 28);          // #B71C1C Deep Red
    public static final Color WARNING = new Color(204, 78, 0);          // #CC4E00 Deep Amber
    public static final Color INFO = new Color(13, 71, 161);            // #0D47A1 Deep Blue
    public static final Color DANGER_BG = new Color(255, 232, 235);     // Soft Emergency Tint

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private Theme() {}

    public static void applyLookAndFeel() {
        try {
            // Cross-platform Metal LAF respects explicit dark/light foreground & background colors on Windows
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", MINT_BG);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Label.foreground", TEXT_DARK);
        UIManager.put("CheckBox.font", FONT_BODY);
        UIManager.put("CheckBox.foreground", TEXT_DARK);
        UIManager.put("CheckBox.background", Color.WHITE);

        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", TEXT_DARK);
        UIManager.put("TextField.caretForeground", TEXT_DARK);

        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", TEXT_DARK);
        UIManager.put("PasswordField.caretForeground", TEXT_DARK);

        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", TEXT_DARK);
        UIManager.put("TextArea.caretForeground", TEXT_DARK);

        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEXT_DARK);
        UIManager.put("ComboBox.selectionBackground", PRIMARY);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);

        UIManager.put("TabbedPane.font", FONT_BOLD);
        UIManager.put("TabbedPane.background", TAB_IDLE_BG);
        UIManager.put("TabbedPane.foreground", PRIMARY_DARK);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.focus", PRIMARY);

        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", TEXT_DARK);
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TableHeader.background", PRIMARY_DARK);
        UIManager.put("TableHeader.foreground", Color.WHITE);

        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("ScrollPane.background", Color.WHITE);
    }

    public static JButton primaryButton(String text) {
        return styledButton(text, PRIMARY, PRIMARY_HOVER, Color.WHITE, PRIMARY_DARK);
    }

    public static JButton secondaryButton(String text) {
        return styledButton(text, Color.WHITE, new Color(228, 242, 230), PRIMARY_DARK, PRIMARY);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER, new Color(145, 18, 18), Color.WHITE, new Color(120, 12, 12));
    }

    public static JButton accentButton(String text) {
        return styledButton(text, WARNING, new Color(170, 62, 0), Color.WHITE, new Color(140, 50, 0));
    }

    public static JButton styledButton(String text, Color bg, Color hoverBg, Color fg, Color borderColor) {
        JButton btn = new JButton(text);
        btn.setUI(new BasicButtonUI());
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new CompoundBorder(new LineBorder(borderColor, 1, true), new EmptyBorder(8, 16, 8, 16)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    public static Border cardBorder() {
        return new CompoundBorder(new LineBorder(BORDER_GREEN, 1, true), new EmptyBorder(14, 16, 14, 16));
    }

    public static JPanel createHeaderBar(String title, String subtitle, JComponent rightControls) {
        JPanel header = new JPanel(new BorderLayout(16, 4));
        header.setBackground(PRIMARY_DARK);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(new Color(220, 240, 222));
        left.add(lblTitle);
        left.add(lblSub);

        header.add(left, BorderLayout.WEST);
        if (rightControls != null) {
            rightControls.setOpaque(false);
            header.add(rightControls, BorderLayout.EAST);
        }
        return header;
    }

    public static JPanel createStatCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new CompoundBorder(new LineBorder(BORDER_GREEN, 1, true),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor)),
                new EmptyBorder(10, 14, 10, 14)));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(accentColor);
        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(FONT_BOLD);
        lblTitle.setForeground(TEXT_MUTED);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblTitle, BorderLayout.SOUTH);
        return card;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_DARK);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(218, 232, 220));
        table.setSelectionBackground(new Color(195, 228, 199));
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARY_DARK);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, PRIMARY),
                        new EmptyBorder(0, 8, 0, 8)));
                return lbl;
            }
        });
    }

    public static DefaultTableCellRenderer createStatusRenderer(int emergencyColIndex) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setOpaque(true);
                c.setBorder(new EmptyBorder(0, 8, 0, 8));
                if (isSelected) {
                    c.setBackground(new Color(185, 224, 190));
                    c.setForeground(TEXT_DARK);
                    c.setFont(FONT_BOLD);
                    return c;
                }
                boolean isEmerg = emergencyColIndex >= 0 && "YES".equals(String.valueOf(table.getValueAt(row, emergencyColIndex)));
                c.setBackground(isEmerg ? DANGER_BG : (row % 2 == 0 ? Color.WHITE : new Color(244, 250, 245)));
                c.setForeground(TEXT_DARK);
                c.setFont(FONT_BODY);

                String text = String.valueOf(value);
                if ("RESOLVED".equals(text) || "VALIDATED".equals(text) || "IMPLEMENTED".equals(text) || "CLAIMED".equals(text)) {
                    c.setForeground(PRIMARY_DARK);
                    c.setFont(FONT_BOLD);
                } else if ("REJECTED".equals(text) || "INVALID".equals(text) || "YES".equals(text)) {
                    c.setForeground(DANGER);
                    c.setFont(FONT_BOLD);
                } else if ("IN_PROGRESS".equals(text) || "ASSIGNED".equals(text) || "UNDER_REVIEW".equals(text)) {
                    c.setForeground(INFO);
                    c.setFont(FONT_BOLD);
                }
                return c;
            }
        };
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
