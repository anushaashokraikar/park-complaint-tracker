package src.ui;

import src.model.Complaint;
import src.model.Complaint.Status;
import src.model.LostFoundItem;
import src.model.Suggestion;
import src.model.User;
import src.util.ExcelUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Citizen portal: submit/track complaints, report emergencies, rate resolved work,
 * share park suggestions, and manage lost & found items.
 */
public class CitizenDashboard extends JFrame {
    private final User user;

    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblActive = new JLabel("0");
    private final JLabel lblResolved = new JLabel("0");
    private final JLabel lblEmergency = new JLabel("0");

    private DefaultTableModel complaintModel;
    private JTable complaintTable;
    private JComboBox<String> cbStatusFilter;
    private List<Complaint> myComplaints = new ArrayList<>();

    private DefaultTableModel suggestionModel;
    private JTable suggestionTable;

    private DefaultTableModel lostFoundModel;
    private JTable lostFoundTable;

    public CitizenDashboard(User user) {
        this.user = user;
        setTitle("Citizen Dashboard - " + user.getFullName());
        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        refreshAll();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MINT_BG);

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnEmergency = Theme.dangerButton("! Report Emergency");
        btnEmergency.addActionListener(e -> new ComplaintForm(this, user, true, this::refreshAll));
        JButton btnLogout = Theme.secondaryButton("Logout");
        btnLogout.addActionListener(e -> {
            new WelcomeFrame();
            dispose();
        });
        rightNav.add(btnEmergency);
        rightNav.add(btnLogout);

        root.add(Theme.createHeaderBar(
                "Citizen Portal — Welcome, " + user.getFullName(),
                "Submit park complaints, track validation & resolution, share suggestions, and check Lost & Found",
                rightNav), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.MINT_BG);
        content.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(Theme.createStatCard("My Complaints", lblTotal, Theme.PRIMARY));
        stats.add(Theme.createStatCard("Pending / In Progress", lblActive, Theme.INFO));
        stats.add(Theme.createStatCard("Resolved", lblResolved, Theme.PRIMARY_LIGHT));
        stats.add(Theme.createStatCard("Emergency Reports", lblEmergency, Theme.DANGER));
        content.add(stats, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Complaints & History", buildComplaintsTab());
        tabs.addTab("Suggestions Box", buildSuggestionsTab());
        tabs.addTab("Lost & Found Desk", buildLostFoundTab());
        content.add(tabs, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        add(root);
    }

    private JPanel buildComplaintsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);
        JButton btnNew = Theme.primaryButton("+ Submit Complaint");
        btnNew.addActionListener(e -> new ComplaintForm(this, user, false, this::refreshAll));
        JButton btnDetails = Theme.secondaryButton("View Details & Photo");
        btnDetails.addActionListener(e -> openSelectedDetails());
        JButton btnFeedback = Theme.accentButton("Rate & Feedback");
        btnFeedback.addActionListener(e -> giveFeedback());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());
        leftActions.add(btnNew);
        leftActions.add(btnDetails);
        leftActions.add(btnFeedback);
        leftActions.add(btnRefresh);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Filter Status:"));
        cbStatusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "REJECTED"});
        cbStatusFilter.addActionListener(e -> loadComplaints());
        filterPanel.add(cbStatusFilter);

        toolbar.add(leftActions, BorderLayout.WEST);
        toolbar.add(filterPanel, BorderLayout.EAST);
        panel.add(toolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Date Reported", "Park", "Location", "Category", "Emergency", "Status", "Validation", "Staff", "Rating"};
        complaintModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        complaintTable = new JTable(complaintModel);
        Theme.styleTable(complaintTable);
        TableCellRenderer renderer = Theme.createStatusRenderer(5);
        for (int i = 0; i < cols.length; i++) {
            complaintTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        panel.add(new JScrollPane(complaintTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSuggestionsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton btnAdd = Theme.primaryButton("+ Submit Park Suggestion");
        btnAdd.addActionListener(e -> submitSuggestionDialog());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadSuggestions());
        top.add(btnAdd);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Date", "Park", "Suggestion Title", "Details", "Submitted By", "Status"};
        suggestionModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        suggestionTable = new JTable(suggestionModel);
        Theme.styleTable(suggestionTable);
        TableCellRenderer renderer = Theme.createStatusRenderer(-1);
        for (int i = 0; i < cols.length; i++) {
            suggestionTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        panel.add(new JScrollPane(suggestionTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLostFoundTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton btnReport = Theme.primaryButton("+ Report Lost / Found Item");
        btnReport.addActionListener(e -> reportLostFoundDialog());
        JButton btnClaim = Theme.secondaryButton("Mark Selected as Claimed");
        btnClaim.addActionListener(e -> markItemClaimed());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadLostFound());
        top.add(btnReport);
        top.add(btnClaim);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Date", "Type", "Item Name", "Park", "Location", "Description", "Contact", "Status", "Claimed By"};
        lostFoundModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        lostFoundTable = new JTable(lostFoundModel);
        Theme.styleTable(lostFoundTable);
        TableCellRenderer renderer = Theme.createStatusRenderer(-1);
        for (int i = 0; i < cols.length; i++) {
            lostFoundTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        panel.add(new JScrollPane(lostFoundTable), BorderLayout.CENTER);
        return panel;
    }

    public void refreshAll() {
        loadComplaints();
        loadSuggestions();
        loadLostFound();
    }

    private void loadComplaints() {
        complaintModel.setRowCount(0);
        myComplaints.clear();
        String filter = cbStatusFilter != null ? String.valueOf(cbStatusFilter.getSelectedItem()) : "ALL";
        try {
            List<Complaint> all = ExcelUtil.loadComplaints();
            int total = 0, active = 0, resolved = 0, emerg = 0;
            for (Complaint c : all) {
                if (!c.getCitizenUsername().equalsIgnoreCase(user.getUsername())) continue;
                total++;
                if (c.getStatus() == Status.RESOLVED) resolved++;
                else if (c.getStatus() != Status.REJECTED) active++;
                if (c.isEmergency()) emerg++;

                if (!"ALL".equals(filter) && !c.getStatus().name().equals(filter)) continue;
                myComplaints.add(c);
                complaintModel.addRow(new Object[]{
                        c.getId(),
                        c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT),
                        c.getParkName(),
                        c.getLocation(),
                        c.getCategory(),
                        c.isEmergency() ? "YES" : "No",
                        c.getStatus().name(),
                        c.getValidationStatus().name(),
                        c.getAssignedStaff().isEmpty() ? "-" : c.getAssignedStaff(),
                        c.getRating() > 0 ? c.getRating() + " / 5" : "-"
                });
            }
            lblTotal.setText(String.valueOf(total));
            lblActive.setText(String.valueOf(active));
            lblResolved.setText(String.valueOf(resolved));
            lblEmergency.setText(String.valueOf(emerg));
        } catch (IOException ex) {
            Theme.showError(this, "Error loading complaints: " + ex.getMessage());
        }
    }

    private void loadSuggestions() {
        suggestionModel.setRowCount(0);
        try {
            for (Suggestion s : ExcelUtil.loadSuggestions()) {
                suggestionModel.addRow(new Object[]{
                        s.getId(),
                        s.getDateSubmitted().format(ExcelUtil.DISPLAY_FORMAT),
                        s.getParkName(),
                        s.getTitle(),
                        s.getDescription(),
                        s.getCitizenUsername(),
                        s.getStatus().name()
                });
            }
        } catch (IOException ex) {
            Theme.showError(this, "Error loading suggestions: " + ex.getMessage());
        }
    }

    private void loadLostFound() {
        lostFoundModel.setRowCount(0);
        try {
            for (LostFoundItem item : ExcelUtil.loadLostFoundItems()) {
                lostFoundModel.addRow(new Object[]{
                        item.getId(),
                        item.getDateReported().format(ExcelUtil.DISPLAY_FORMAT),
                        item.getType().name(),
                        item.getItemName(),
                        item.getParkName(),
                        item.getLocation(),
                        item.getDescription(),
                        item.getContactInfo(),
                        item.getStatus().name(),
                        item.getClaimedBy().isEmpty() ? "-" : item.getClaimedBy()
                });
            }
        } catch (IOException ex) {
            Theme.showError(this, "Error loading lost & found items: " + ex.getMessage());
        }
    }

    private void openSelectedDetails() {
        int row = complaintTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a complaint row first.");
            return;
        }
        new ComplaintDetailDialog(this, myComplaints.get(row));
    }

    private void giveFeedback() {
        int row = complaintTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a complaint to rate and review.");
            return;
        }
        Complaint selected = myComplaints.get(row);
        if (selected.getStatus() != Status.RESOLVED) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "This complaint is currently " + selected.getStatus() + ". Submit feedback anyway?",
                    "Confirm Feedback", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        JComboBox<Integer> cbRating = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        if (selected.getRating() >= 1 && selected.getRating() <= 5) {
            cbRating.setSelectedItem(selected.getRating());
        }
        JTextArea taFeedback = new JTextArea(selected.getFeedback(), 4, 24);
        taFeedback.setLineWrap(true);
        taFeedback.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Rating (1 = Poor, 5 = Excellent):"), gbc);
        gbc.gridx = 1;
        panel.add(cbRating, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        panel.add(new JLabel("Your Feedback:"), gbc);
        gbc.gridy = 2;
        panel.add(new JScrollPane(taFeedback), gbc);

        if (JOptionPane.showConfirmDialog(this, panel, "Rate Complaint #" + selected.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                List<Complaint> all = ExcelUtil.loadComplaints();
                for (Complaint c : all) {
                    if (c.getId() == selected.getId()) {
                        c.setRating((Integer) cbRating.getSelectedItem());
                        c.setFeedback(taFeedback.getText().trim());
                        break;
                    }
                }
                ExcelUtil.saveComplaints(all);
                Theme.showSuccess(this, "Thank you! Your rating and feedback were saved.");
                loadComplaints();
            } catch (IOException ex) {
                Theme.showError(this, "Error saving feedback: " + ex.getMessage());
            }
        }
    }

    private void submitSuggestionDialog() {
        JTextField tfPark = new JTextField("Central Botanical Garden", 20);
        JTextField tfTitle = new JTextField(20);
        JTextArea taDesc = new JTextArea(4, 20);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("Park Name:"), gbc);
        gbc.gridx = 1; p.add(tfPark, gbc);
        gbc.gridx = 0; gbc.gridy = 1; p.add(new JLabel("Suggestion Title:"), gbc);
        gbc.gridx = 1; p.add(tfTitle, gbc);
        gbc.gridx = 0; gbc.gridy = 2; p.add(new JLabel("Details:"), gbc);
        gbc.gridx = 1; p.add(new JScrollPane(taDesc), gbc);

        if (JOptionPane.showConfirmDialog(this, p, "Submit Park Improvement Suggestion",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String park = tfPark.getText().trim();
            String title = tfTitle.getText().trim();
            String desc = taDesc.getText().trim();
            if (park.isEmpty() || title.isEmpty() || desc.isEmpty()) {
                Theme.showError(this, "All suggestion fields are required.");
                return;
            }
            try {
                List<Suggestion> list = ExcelUtil.loadSuggestions();
                int nextId = list.stream().mapToInt(Suggestion::getId).max().orElse(0) + 1;
                list.add(new Suggestion(nextId, user.getUsername(), park, title, desc));
                ExcelUtil.saveSuggestions(list);
                Theme.showSuccess(this, "Suggestion submitted!");
                loadSuggestions();
            } catch (IOException ex) {
                Theme.showError(this, "Error saving suggestion: " + ex.getMessage());
            }
        }
    }

    private void reportLostFoundDialog() {
        JComboBox<LostFoundItem.Type> cbType = new JComboBox<>(LostFoundItem.Type.values());
        JTextField tfItem = new JTextField(20);
        JTextField tfPark = new JTextField("Central Botanical Garden", 20);
        JTextField tfLoc = new JTextField(20);
        JTextField tfContact = new JTextField(user.getContact(), 20);
        JTextArea taDesc = new JTextArea(3, 20);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int r = 0;
        gbc.gridx = 0; gbc.gridy = r; p.add(new JLabel("Report Type:"), gbc); gbc.gridx = 1; p.add(cbType, gbc); r++;
        gbc.gridx = 0; gbc.gridy = r; p.add(new JLabel("Item Name:"), gbc); gbc.gridx = 1; p.add(tfItem, gbc); r++;
        gbc.gridx = 0; gbc.gridy = r; p.add(new JLabel("Park Name:"), gbc); gbc.gridx = 1; p.add(tfPark, gbc); r++;
        gbc.gridx = 0; gbc.gridy = r; p.add(new JLabel("Location:"), gbc); gbc.gridx = 1; p.add(tfLoc, gbc); r++;
        gbc.gridx = 0; gbc.gridy = r; p.add(new JLabel("Contact Info:"), gbc); gbc.gridx = 1; p.add(tfContact, gbc); r++;
        gbc.gridx = 0; gbc.gridy = r; p.add(new JLabel("Description:"), gbc); gbc.gridx = 1; p.add(new JScrollPane(taDesc), gbc);

        if (JOptionPane.showConfirmDialog(this, p, "Report Lost or Found Item",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (tfItem.getText().trim().isEmpty() || tfPark.getText().trim().isEmpty()) {
                Theme.showError(this, "Item Name and Park Name are required.");
                return;
            }
            try {
                List<LostFoundItem> items = ExcelUtil.loadLostFoundItems();
                int nextId = items.stream().mapToInt(LostFoundItem::getId).max().orElse(0) + 1;
                items.add(new LostFoundItem(nextId, user.getUsername(),
                        (LostFoundItem.Type) cbType.getSelectedItem(),
                        tfItem.getText().trim(), tfPark.getText().trim(), tfLoc.getText().trim(),
                        taDesc.getText().trim(), tfContact.getText().trim()));
                ExcelUtil.saveLostFoundItems(items);
                Theme.showSuccess(this, "Lost & Found item recorded!");
                loadLostFound();
            } catch (IOException ex) {
                Theme.showError(this, "Error saving item: " + ex.getMessage());
            }
        }
    }

    private void markItemClaimed() {
        int row = lostFoundTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a Lost & Found item first.");
            return;
        }
        int itemId = (int) lostFoundModel.getValueAt(row, 0);
        try {
            List<LostFoundItem> items = ExcelUtil.loadLostFoundItems();
            for (LostFoundItem item : items) {
                if (item.getId() == itemId) {
                    item.setStatus(LostFoundItem.Status.CLAIMED);
                    item.setClaimedBy(user.getUsername());
                    break;
                }
            }
            ExcelUtil.saveLostFoundItems(items);
            Theme.showSuccess(this, "Item #" + itemId + " marked as CLAIMED.");
            loadLostFound();
        } catch (IOException ex) {
            Theme.showError(this, "Error updating item: " + ex.getMessage());
        }
    }
}
