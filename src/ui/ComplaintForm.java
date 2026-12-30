package src.ui;

import src.model.Complaint;
import src.model.User;
import src.util.ExcelUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Dialog for citizens to submit standard or emergency park maintenance complaints with optional image upload.
 */
public class ComplaintForm extends JDialog {
    private static final String[] SAMPLE_PARKS = {
        "Central Botanical Garden",
        "Greenwood Children's Park",
        "Lakeside Walk Park",
        "Sunrise Heritage Garden",
        "City Rose Garden"
    };

    private JComboBox<String> cbPark;
    private JTextField tfLocation;
    private JComboBox<String> cbCategory;
    private JTextArea taDescription;
    private JCheckBox cbEmergency;
    private JLabel lblImageName;
    private JLabel lblPreview;
    private File selectedImageFile;

    private final User citizen;
    private final Runnable onSaved;

    public ComplaintForm(Window owner, User citizen, boolean defaultEmergency, Runnable onSaved) {
        super(owner, defaultEmergency ? "Report Emergency Hazard" : "Submit Maintenance Complaint", ModalityType.APPLICATION_MODAL);
        this.citizen = citizen;
        this.onSaved = onSaved;
        setSize(560, 580);
        setLocationRelativeTo(owner);
        initUI(defaultEmergency);
        setVisible(true);
    }

    private void initUI(boolean defaultEmergency) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MINT_BG);

        root.add(Theme.createHeaderBar(
                defaultEmergency ? "Emergency Park Hazard Report" : "New Park Maintenance Complaint",
                "Provide exact park details and attach a photo if available", null), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbPark = new JComboBox<>(SAMPLE_PARKS);
        cbPark.setEditable(true);
        tfLocation = new JTextField(22);
        cbCategory = new JComboBox<>(Complaint.CATEGORIES);
        if (defaultEmergency) {
            cbCategory.setSelectedItem("Safety / Emergency Hazard");
        }
        taDescription = new JTextArea(4, 22);
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        cbEmergency = new JCheckBox("Mark as EMERGENCY (fallen tree, exposed wire, severe hazard)", defaultEmergency);
        cbEmergency.setOpaque(false);
        cbEmergency.setForeground(Theme.DANGER);
        cbEmergency.setFont(Theme.FONT_BOLD);

        addRow(form, gbc, 0, "Park / Garden Name:", cbPark);
        addRow(form, gbc, 1, "Specific Location:", tfLocation);
        addRow(form, gbc, 2, "Issue Category:", cbCategory);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(new JScrollPane(taDescription), gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.WEST;
        form.add(cbEmergency, gbc);

        // Image upload + preview
        gbc.gridy = 5; gbc.gridwidth = 1; gbc.weightx = 0;
        form.add(new JLabel("Photo Evidence:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JPanel imgBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        imgBar.setOpaque(false);
        JButton btnChoose = Theme.secondaryButton("Upload Image");
        btnChoose.addActionListener(this::chooseImage);
        lblImageName = new JLabel("No file chosen");
        lblImageName.setForeground(Theme.TEXT_MUTED);
        imgBar.add(btnChoose);
        imgBar.add(lblImageName);
        form.add(imgBar, gbc);

        gbc.gridx = 1; gbc.gridy = 6;
        lblPreview = new JLabel("Image preview will appear here", SwingConstants.CENTER);
        lblPreview.setPreferredSize(new Dimension(260, 120));
        lblPreview.setBorder(BorderFactory.createLineBorder(Theme.BORDER_GREEN));
        lblPreview.setForeground(Theme.TEXT_MUTED);
        form.add(lblPreview, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btns.setOpaque(false);
        JButton btnCancel = Theme.secondaryButton("Cancel");
        btnCancel.addActionListener(e -> dispose());
        JButton btnSubmit = defaultEmergency ? Theme.dangerButton("Submit Emergency") : Theme.primaryButton("Submit Complaint");
        btnSubmit.addActionListener(this::handleSubmit);
        btns.add(btnCancel);
        btns.add(btnSubmit);
        form.add(btns, gbc);

        root.add(new JScrollPane(form), BorderLayout.CENTER);
        add(root);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void chooseImage(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = chooser.getSelectedFile();
            lblImageName.setText(selectedImageFile.getName());
            ImageIcon icon = new ImageIcon(selectedImageFile.getAbsolutePath());
            Image scaled = icon.getImage().getScaledInstance(220, 110, Image.SCALE_SMOOTH);
            lblPreview.setText("");
            lblPreview.setIcon(new ImageIcon(scaled));
        }
    }

    private void handleSubmit(ActionEvent e) {
        Object parkObj = cbPark.getEditor().getItem();
        String park = parkObj == null ? "" : parkObj.toString().trim();
        String location = tfLocation.getText().trim();
        String category = String.valueOf(cbCategory.getSelectedItem());
        String desc = taDescription.getText().trim();
        boolean emergency = cbEmergency.isSelected();

        if (park.isEmpty() || location.isEmpty() || desc.isEmpty()) {
            Theme.showError(this, "Park Name, Specific Location, and Description are required.");
            return;
        }
        try {
            String storedImgPath = selectedImageFile != null ? ExcelUtil.storeComplaintImage(selectedImageFile) : "";
            List<Complaint> list = ExcelUtil.loadComplaints();
            int newId = list.stream().mapToInt(Complaint::getId).max().orElse(0) + 1;
            Complaint c = new Complaint(newId, citizen.getUsername(), park, location, category, desc, storedImgPath, emergency);
            list.add(c);
            ExcelUtil.saveComplaints(list);
            Theme.showSuccess(this, "Complaint #" + newId + " submitted successfully!");
            if (onSaved != null) onSaved.run();
            dispose();
        } catch (IOException ex) {
            Theme.showError(this, "Error saving complaint to Excel: " + ex.getMessage());
        }
    }
}
