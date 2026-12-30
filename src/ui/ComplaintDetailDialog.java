package src.ui;

import src.model.Complaint;
import src.util.ExcelUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

/**
 * Displays complete details of a complaint including date/validation tracking and uploaded image preview.
 */
public class ComplaintDetailDialog extends JDialog {
    public ComplaintDetailDialog(Window owner, Complaint c) {
        super(owner, "Complaint #" + c.getId() + " Details", ModalityType.APPLICATION_MODAL);
        setSize(700, 520);
        setLocationRelativeTo(owner);
        initUI(c);
        setVisible(true);
    }

    private void initUI(Complaint c) {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.MINT_BG);

        String subtitle = c.isEmergency() ? "EMERGENCY PRIORITY REPORT" : "Standard Maintenance Request";
        root.add(Theme.createHeaderBar("Complaint #" + c.getId() + " - " + c.getParkName(), subtitle, null),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 14, 0));
        body.setBackground(Theme.MINT_BG);
        body.setBorder(new EmptyBorder(14, 16, 10, 16));

        // Left: Metadata & text
        JPanel details = new JPanel(new GridBagLayout());
        details.setBackground(Color.WHITE);
        details.setBorder(Theme.cardBorder());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        r = addField(details, gbc, r, "Reported By:", c.getCitizenUsername());
        r = addField(details, gbc, r, "Park Name:", c.getParkName());
        r = addField(details, gbc, r, "Location:", c.getLocation());
        r = addField(details, gbc, r, "Category:", c.getCategory());
        r = addField(details, gbc, r, "Emergency:", c.isEmergency() ? "YES (Urgent)" : "No");
        r = addField(details, gbc, r, "Status:", c.getStatus().name());
        r = addField(details, gbc, r, "Validation:", c.getValidationStatus().name());
        r = addField(details, gbc, r, "Date Reported:", c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT));
        r = addField(details, gbc, r, "Last Updated:", c.getLastUpdated().format(ExcelUtil.DISPLAY_FORMAT));
        r = addField(details, gbc, r, "Assigned Staff:", c.getAssignedStaff().isEmpty() ? "Unassigned" : c.getAssignedStaff());
        r = addField(details, gbc, r, "Staff Remarks:", c.getStaffRemarks().isEmpty() ? "-" : c.getStaffRemarks());
        r = addField(details, gbc, r, "Citizen Rating:", c.getRating() > 0 ? c.getRating() + " / 5" : "Not rated");
        r = addField(details, gbc, r, "Feedback:", c.getFeedback().isEmpty() ? "-" : c.getFeedback());

        gbc.gridx = 0; gbc.gridy = r; gbc.gridwidth = 2; gbc.weightx = 1; gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea taDesc = new JTextArea("Description:\n" + c.getDescription());
        taDesc.setEditable(false);
        taDesc.setBackground(Theme.MINT_BG);
        taDesc.setForeground(Theme.TEXT_DARK);
        taDesc.setFont(Theme.FONT_BODY);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);
        taDesc.setBorder(new EmptyBorder(8, 8, 8, 8));
        details.add(new JScrollPane(taDesc), gbc);

        // Right: Image preview
        JPanel imagePanel = new JPanel(new BorderLayout(8, 8));
        imagePanel.setBackground(Color.WHITE);
        imagePanel.setBorder(Theme.cardBorder());
        JLabel imgTitle = new JLabel("Uploaded Photo Evidence");
        imgTitle.setFont(Theme.FONT_SUBTITLE);
        imgTitle.setForeground(Theme.PRIMARY_DARK);
        imagePanel.add(imgTitle, BorderLayout.NORTH);

        JLabel imgView = new JLabel("No photo attached", SwingConstants.CENTER);
        imgView.setForeground(Theme.TEXT_MUTED);
        if (!c.getImagePath().isEmpty()) {
            File f = new File(c.getImagePath());
            if (f.exists()) {
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                Image scaled = icon.getImage().getScaledInstance(300, 300, Image.SCALE_SMOOTH);
                imgView.setText("");
                imgView.setIcon(new ImageIcon(scaled));
            } else {
                imgView.setText("Image file not found: " + c.getImagePath());
            }
        }
        imagePanel.add(new JScrollPane(imgView), BorderLayout.CENTER);

        body.add(details);
        body.add(imagePanel);
        root.add(body, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Theme.MINT_BG);
        bottom.setBorder(new EmptyBorder(0, 16, 12, 16));
        JButton btnClose = Theme.primaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        bottom.add(btnClose);
        root.add(bottom, BorderLayout.SOUTH);

        add(root);
    }

    private int addField(JPanel panel, GridBagConstraints gbc, int row, String key, String val) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        JLabel k = new JLabel(key);
        k.setFont(Theme.FONT_BOLD);
        k.setForeground(Theme.PRIMARY_DARK);
        panel.add(k, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JLabel v = new JLabel(val);
        v.setForeground(Theme.TEXT_DARK);
        panel.add(v, gbc);
        return row + 1;
    }
}
