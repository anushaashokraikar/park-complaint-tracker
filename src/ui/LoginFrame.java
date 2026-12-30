package src.ui;

import src.model.User;
import src.util.ExcelUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.List;

/**
 * Role-based login frame supporting Citizens, Admins, and Maintenance Staff.
 */
public class LoginFrame extends JFrame {
    private JTextField tfUsername;
    private JPasswordField pfPassword;

    public LoginFrame() {
        setTitle("GreenSpace Park Care - Sign In");
        setSize(470, 400);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MINT_BG);

        JButton btnHome = Theme.secondaryButton("Home");
        btnHome.addActionListener(e -> {
            new WelcomeFrame();
            dispose();
        });
        root.add(Theme.createHeaderBar("Account Sign In", "Citizens, Park Administrators & Maintenance Staff", btnHome),
                BorderLayout.NORTH);

        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setBackground(Theme.MINT_BG);
        cardWrapper.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(Theme.cardBorder());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        card.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        tfUsername = new JTextField(18);
        card.add(tfUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        card.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        pfPassword = new JPasswordField(18);
        pfPassword.addActionListener(this::handleLogin);
        card.add(pfPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        JButton btnLogin = Theme.primaryButton("Login");
        btnLogin.addActionListener(this::handleLogin);
        JButton btnRegister = Theme.secondaryButton("Register");
        btnRegister.addActionListener(e -> new RegisterFrame(this));
        btnRow.add(btnLogin);
        btnRow.add(btnRegister);
        card.add(btnRow, gbc);

        gbc.gridy = 3;
        JLabel hint = new JLabel("<html><div style='color:#122016;font-size:12px;'>"
                + "<b style='color:#144A1C;'>Demo Accounts:</b><br>"
                + "Citizen: <code>citizen1</code> / <code>citizen123</code><br>"
                + "Admin: <code>admin</code> / <code>admin123</code><br>"
                + "Staff: <code>staff1</code> / <code>staff123</code>"
                + "</div></html>");
        card.add(hint, gbc);

        cardWrapper.add(card);
        root.add(cardWrapper, BorderLayout.CENTER);
        add(root);
    }

    private void handleLogin(ActionEvent e) {
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            Theme.showError(this, "Please enter both username and password.");
            return;
        }
        try {
            List<User> users = ExcelUtil.loadUsers();
            for (User u : users) {
                if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password)) {
                    SwingUtilities.invokeLater(() -> {
                        switch (u.getRole()) {
                            case CITIZEN -> new CitizenDashboard(u);
                            case ADMIN -> new AdminDashboard(u);
                            case STAFF -> new StaffDashboard(u);
                        }
                    });
                    dispose();
                    return;
                }
            }
            Theme.showError(this, "Invalid username or password.");
        } catch (IOException ex) {
            Theme.showError(this, "Error reading Excel database: " + ex.getMessage());
        }
    }
}
