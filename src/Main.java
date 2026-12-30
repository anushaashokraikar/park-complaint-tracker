package src;

import src.ui.Theme;
import src.ui.WelcomeFrame;
import src.util.ExcelUtil;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Theme.applyLookAndFeel();
        try {
            ExcelUtil.initializeDatabase();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Failed to initialize Excel database: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        SwingUtilities.invokeLater(WelcomeFrame::new);
    }
}
