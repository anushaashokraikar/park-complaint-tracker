package src.ui;

import src.model.User;
import src.model.User.Role;
import src.util.ExcelUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.List;

/**
 * Registration dialog for creating new Citizen, Staff, or Admin accounts in Excel.
 */
public class RegisterFrame extends JDialog {
    private JTextField tfFullName;
    private JTextField tfUsername;
    private JTextField tfContact;
    private JPasswordField pfPassword;
    private JPasswordField pfConfirm;
    private JComboBox<Role> cbRole;

    public RegisterFrame(JFrame parent) {
        super(parent, "Create New Account", true);
        setSize(430, 400);
        setResizable(false);
        setLocationRelativeTo(parent);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MINT_BG);
        root.add(Theme.createHeaderBar("User Registration", "Register to report & track park maintenance", null),
                BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfFullName = new JTextField(18);
        tfUsername = new JTextField(18);
        tfContact = new JTextField(18);
        pfPassword = new JPasswordField(18);
        pfConfirm = new JPasswordField(18);
        cbRole = new JComboBox<>(Role.values());

        addRow(form, gbc, 0, "Full Name:", tfFullName);
        addRow(form, gbc, 1, "Username:", tfUsername);
        addRow(form, gbc, 2, "Phone / Email:", tfContact);
        addRow(form, gbc, 3, "Password:", pfPassword);
        addRow(form, gbc, 4, "Confirm Password:", pfConfirm);
        addRow(form, gbc, 5, "Account Role:", cbRole);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btns.setOpaque(false);
        JButton btnCancel = Theme.secondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());
        JButton btnSubmit = Theme.primaryButton("Register");
        btnSubmit.addActionListener(this::handleRegister);
        btns.add(btnCancel);
        btns.add(btnSubmit);
        form.add(btns, gbc);

        root.add(form, BorderLayout.CENTER);
        add(root);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void handleRegister(ActionEvent e) {
        String fullName = tfFullName.getText().trim();
        String username = tfUsername.getText().trim();
        String contact = tfContact.getText().trim();
        String password = new String(pfPassword.getPassword());
        String confirm = new String(pfConfirm.getPassword());
        Role role = (Role) cbRole.getSelectedItem();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Theme.showError(this, "Full Name, Username, and Password are required.");
            return;
        }
        if (!password.equals(confirm)) {
            Theme.showError(this, "Passwords do not match.");
            return;
        }
        try {
            List<User> users = ExcelUtil.loadUsers();
            for (User u : users) {
                if (u.getUsername().equalsIgnoreCase(username)) {
                    Theme.showError(this, "Username already exists. Choose another one.");
                    return;
                }
            }
            users.add(new User(username, password, fullName, contact, role));
            ExcelUtil.saveUsers(users);
            Theme.showSuccess(this, "Registration successful! You can now sign in as " + username + ".");
            dispose();
        } catch (IOException ex) {
            Theme.showError(this, "Error saving user to Excel: " + ex.getMessage());
        }
    }
}
