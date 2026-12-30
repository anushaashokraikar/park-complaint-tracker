package src.ui;

import src.model.Complaint;
import src.model.Complaint.Status;
import src.model.Complaint.ValidationStatus;
import src.model.LostFoundItem;
import src.model.Suggestion;
import src.model.User;
import src.model.User.Role;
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
 * Park Administrator & Municipal Authority dashboard for managing complaints,
 * validating reports, assigning staff, reviewing suggestions, and lost & found.
 */
public class AdminDashboard extends JFrame {
    private final User adminUser;

    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblPending = new JLabel("0");
    private final JLabel lblInProgress = new JLabel("0");
    private final JLabel lblResolved = new JLabel("0");
    private final JLabel lblEmergency = new JLabel("0");

    private DefaultTableModel complaintModel;
    private JTable complaintTable;
    private JComboBox<String> cbFilterStatus;
    private JCheckBox chkEmergencyOnly;
    private JTextField tfSearch;
    private List<Complaint> displayedComplaints = new ArrayList<>();

    private DefaultTableModel userModel;
    private DefaultTableModel suggestionModel;
    private JTable suggestionTable;
    private DefaultTableModel lostFoundModel;
    private JTable lostFoundTable;

    public AdminDashboard(User adminUser) {
        this.adminUser = adminUser;
        setTitle("Admin Dashboard - " + adminUser.getFullName());
        setSize(1160, 700);
        setMinimumSize(new Dimension(960, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        refreshAll();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MINT_BG);

        JButton btnLogout = Theme.secondaryButton("Logout");
        btnLogout.addActionListener(e -> {
            new WelcomeFrame();
            dispose();
        });
        root.add(Theme.createHeaderBar(
                "Municipal & Park Admin Console — " + adminUser.getFullName(),
                "Validate complaints, assign maintenance staff, resolve issues, and oversee park operations",
                btnLogout), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.MINT_BG);
        content.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setOpaque(false);
        stats.add(Theme.createStatCard("Total Complaints", lblTotal, Theme.PRIMARY));
        stats.add(Theme.createStatCard("Pending", lblPending, Theme.WARNING));
        stats.add(Theme.createStatCard("Assigned / In Progress", lblInProgress, Theme.INFO));
        stats.add(Theme.createStatCard("Resolved", lblResolved, Theme.PRIMARY_LIGHT));
        stats.add(Theme.createStatCard("Active Emergencies", lblEmergency, Theme.DANGER));
        content.add(stats, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Complaints & Assignment", buildComplaintsTab());
        tabs.addTab("Staff & Users", buildUsersTab());
        tabs.addTab("Suggestions Review", buildSuggestionsTab());
        tabs.addTab("Lost & Found Desk", buildLostFoundTab());
        content.add(tabs, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        add(root);
    }

    private JPanel buildComplaintsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton btnAssign = Theme.primaryButton("Assign Staff");
        btnAssign.addActionListener(e -> assignComplaint());
        JButton btnValidate = Theme.secondaryButton("Validate / Flag");
        btnValidate.addActionListener(e -> validateComplaint());
        JButton btnStatus = Theme.accentButton("Mark Resolved / Status");
        btnStatus.addActionListener(e -> updateStatus());
        JButton btnDetails = Theme.secondaryButton("View Details & Photo");
        btnDetails.addActionListener(e -> viewDetails());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());
        actions.add(btnAssign);
        actions.add(btnValidate);
        actions.add(btnStatus);
        actions.add(btnDetails);
        actions.add(btnRefresh);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        tfSearch = new JTextField(14);
        tfSearch.setToolTipText("Search by park, citizen, or description");
        tfSearch.addActionListener(e -> loadComplaints());
        cbFilterStatus = new JComboBox<>(new String[]{"ALL", "PENDING", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "REJECTED"});
        cbFilterStatus.addActionListener(e -> loadComplaints());
        chkEmergencyOnly = new JCheckBox("Emergencies Only");
        chkEmergencyOnly.setOpaque(false);
        chkEmergencyOnly.addActionListener(e -> loadComplaints());
        JButton btnFilter = Theme.secondaryButton("Search");
        btnFilter.addActionListener(e -> loadComplaints());
        filters.add(new JLabel("Search:"));
        filters.add(tfSearch);
        filters.add(cbFilterStatus);
        filters.add(chkEmergencyOnly);
        filters.add(btnFilter);

        top.add(actions, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Date Reported", "Citizen", "Park", "Location", "Category", "Emergency", "Status", "Validation", "Assigned Staff", "Rating"};
        complaintModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        complaintTable = new JTable(complaintModel);
        Theme.styleTable(complaintTable);
        TableCellRenderer renderer = Theme.createStatusRenderer(6);
        for (int i = 0; i < cols.length; i++) {
            complaintTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        panel.add(new JScrollPane(complaintTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton btnAdd = Theme.primaryButton("+ Add User / Staff Account");
        btnAdd.addActionListener(e -> {
            new RegisterFrame(this);
            loadUsers();
        });
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadUsers());
        top.add(btnAdd);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"Username", "Full Name", "Contact", "Role"};
        userModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable userTable = new JTable(userModel);
        Theme.styleTable(userTable);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSuggestionsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton btnUpdate = Theme.primaryButton("Update Suggestion Status");
        btnUpdate.addActionListener(e -> updateSuggestionStatus());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadSuggestions());
        top.add(btnUpdate);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Date", "Park", "Title", "Description", "Citizen", "Status"};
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
        JButton btnUpdate = Theme.primaryButton("Update Item Status");
        btnUpdate.addActionListener(e -> updateLostFoundStatus());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadLostFound());
        top.add(btnUpdate);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Date", "Type", "Item Name", "Park", "Location", "Reported By", "Contact", "Status", "Claimed By"};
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

    private void refreshAll() {
        loadComplaints();
        loadUsers();
        loadSuggestions();
        loadLostFound();
    }

    private void loadComplaints() {
        complaintModel.setRowCount(0);
        displayedComplaints.clear();
        String filter = String.valueOf(cbFilterStatus.getSelectedItem());
        String query = tfSearch.getText().trim().toLowerCase();
        boolean emergOnly = chkEmergencyOnly.isSelected();

        try {
            List<Complaint> all = ExcelUtil.loadComplaints();
            int pending = 0, progress = 0, resolved = 0, emerg = 0;
            for (Complaint c : all) {
                if (c.getStatus() == Status.PENDING) pending++;
                else if (c.getStatus() == Status.ASSIGNED || c.getStatus() == Status.IN_PROGRESS) progress++;
                else if (c.getStatus() == Status.RESOLVED) resolved++;
                if (c.isEmergency() && c.getStatus() != Status.RESOLVED && c.getStatus() != Status.REJECTED) emerg++;

                if (!"ALL".equals(filter) && !c.getStatus().name().equals(filter)) continue;
                if (emergOnly && !c.isEmergency()) continue;
                if (!query.isEmpty()) {
                    String hay = (c.getParkName() + " " + c.getLocation() + " " + c.getCitizenUsername()
                            + " " + c.getCategory() + " " + c.getDescription()).toLowerCase();
                    if (!hay.contains(query)) continue;
                }
                displayedComplaints.add(c);
                complaintModel.addRow(new Object[]{
                        c.getId(),
                        c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT),
                        c.getCitizenUsername(),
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
            lblTotal.setText(String.valueOf(all.size()));
            lblPending.setText(String.valueOf(pending));
            lblInProgress.setText(String.valueOf(progress));
            lblResolved.setText(String.valueOf(resolved));
            lblEmergency.setText(String.valueOf(emerg));
        } catch (IOException ex) {
            Theme.showError(this, "Error loading complaints: " + ex.getMessage());
        }
    }

    private void loadUsers() {
        userModel.setRowCount(0);
        try {
            for (User u : ExcelUtil.loadUsers()) {
                userModel.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getContact(), u.getRole().name()});
            }
        } catch (IOException ex) {
            Theme.showError(this, "Error loading users: " + ex.getMessage());
        }
    }

    private void loadSuggestions() {
        suggestionModel.setRowCount(0);
        try {
            for (Suggestion s : ExcelUtil.loadSuggestions()) {
                suggestionModel.addRow(new Object[]{
                        s.getId(), s.getDateSubmitted().format(ExcelUtil.DISPLAY_FORMAT),
                        s.getParkName(), s.getTitle(), s.getDescription(),
                        s.getCitizenUsername(), s.getStatus().name()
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
                        item.getId(), item.getDateReported().format(ExcelUtil.DISPLAY_FORMAT),
                        item.getType().name(), item.getItemName(), item.getParkName(), item.getLocation(),
                        item.getReportedBy(), item.getContactInfo(), item.getStatus().name(),
                        item.getClaimedBy().isEmpty() ? "-" : item.getClaimedBy()
                });
            }
        } catch (IOException ex) {
            Theme.showError(this, "Error loading lost & found: " + ex.getMessage());
        }
    }

    private Complaint getSelectedComplaint() {
        int row = complaintTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a complaint row first.");
            return null;
        }
        return displayedComplaints.get(row);
    }

    private void viewDetails() {
        Complaint c = getSelectedComplaint();
        if (c != null) new ComplaintDetailDialog(this, c);
    }

    private void assignComplaint() {
        Complaint selected = getSelectedComplaint();
        if (selected == null) return;
        try {
            List<User> staffList = new ArrayList<>();
            for (User u : ExcelUtil.loadUsers()) {
                if (u.getRole() == Role.STAFF) staffList.add(u);
            }
            if (staffList.isEmpty()) {
                Theme.showError(this, "No Maintenance Staff accounts found. Add a STAFF user first.");
                return;
            }
            String[] staffOptions = staffList.stream().map(User::getUsername).toArray(String[]::new);
            String chosen = (String) JOptionPane.showInputDialog(this,
                    "Assign Complaint #" + selected.getId() + " (" + selected.getParkName() + ") to staff:",
                    "Assign Maintenance Staff", JOptionPane.PLAIN_MESSAGE, null, staffOptions, staffOptions[0]);
            if (chosen == null) return;

            List<Complaint> all = ExcelUtil.loadComplaints();
            for (Complaint c : all) {
                if (c.getId() == selected.getId()) {
                    c.setAssignedStaff(chosen);
                    c.setValidationStatus(ValidationStatus.VALIDATED);
                    if (c.getStatus() == Status.PENDING) {
                        c.setStatus(Status.ASSIGNED);
                    }
                    break;
                }
            }
            ExcelUtil.saveComplaints(all);
            Theme.showSuccess(this, "Complaint #" + selected.getId() + " assigned to " + chosen + ".");
            loadComplaints();
        } catch (IOException ex) {
            Theme.showError(this, "Error assigning complaint: " + ex.getMessage());
        }
    }

    private void validateComplaint() {
        Complaint selected = getSelectedComplaint();
        if (selected == null) return;
        ValidationStatus choice = (ValidationStatus) JOptionPane.showInputDialog(this,
                "Reported on: " + selected.getDateReported().format(ExcelUtil.DISPLAY_FORMAT)
                        + "\nSet validation status for Complaint #" + selected.getId() + ":",
                "Complaint Date & Validation Tracker", JOptionPane.PLAIN_MESSAGE, null,
                ValidationStatus.values(), selected.getValidationStatus());
        if (choice == null) return;
        try {
            List<Complaint> all = ExcelUtil.loadComplaints();
            for (Complaint c : all) {
                if (c.getId() == selected.getId()) {
                    c.setValidationStatus(choice);
                    if (choice == ValidationStatus.INVALID) {
                        c.setStatus(Status.REJECTED);
                    }
                    break;
                }
            }
            ExcelUtil.saveComplaints(all);
            Theme.showSuccess(this, "Validation status updated to " + choice + ".");
            loadComplaints();
        } catch (IOException ex) {
            Theme.showError(this, "Error updating validation: " + ex.getMessage());
        }
    }

    private void updateStatus() {
        Complaint selected = getSelectedComplaint();
        if (selected == null) return;
        Status choice = (Status) JOptionPane.showInputDialog(this,
                "Select new status for Complaint #" + selected.getId() + ":",
                "Update Complaint Status", JOptionPane.PLAIN_MESSAGE, null,
                Status.values(), Status.RESOLVED);
        if (choice == null) return;
        try {
            List<Complaint> all = ExcelUtil.loadComplaints();
            for (Complaint c : all) {
                if (c.getId() == selected.getId()) {
                    c.setStatus(choice);
                    break;
                }
            }
            ExcelUtil.saveComplaints(all);
            Theme.showSuccess(this, "Complaint #" + selected.getId() + " marked as " + choice + ".");
            loadComplaints();
        } catch (IOException ex) {
            Theme.showError(this, "Error updating status: " + ex.getMessage());
        }
    }

    private void updateSuggestionStatus() {
        int row = suggestionTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a suggestion first.");
            return;
        }
        int id = (int) suggestionModel.getValueAt(row, 0);
        Suggestion.Status choice = (Suggestion.Status) JOptionPane.showInputDialog(this,
                "Update status for Suggestion #" + id + ":",
                "Review Suggestion", JOptionPane.PLAIN_MESSAGE, null,
                Suggestion.Status.values(), Suggestion.Status.UNDER_REVIEW);
        if (choice == null) return;
        try {
            List<Suggestion> list = ExcelUtil.loadSuggestions();
            for (Suggestion s : list) {
                if (s.getId() == id) {
                    s.setStatus(choice);
                    break;
                }
            }
            ExcelUtil.saveSuggestions(list);
            Theme.showSuccess(this, "Suggestion #" + id + " updated to " + choice + ".");
            loadSuggestions();
        } catch (IOException ex) {
            Theme.showError(this, "Error updating suggestion: " + ex.getMessage());
        }
    }

    private void updateLostFoundStatus() {
        int row = lostFoundTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a Lost & Found item first.");
            return;
        }
        int id = (int) lostFoundModel.getValueAt(row, 0);
        LostFoundItem.Status choice = (LostFoundItem.Status) JOptionPane.showInputDialog(this,
                "Update status for Lost & Found #" + id + ":",
                "Manage Lost & Found", JOptionPane.PLAIN_MESSAGE, null,
                LostFoundItem.Status.values(), LostFoundItem.Status.CLAIMED);
        if (choice == null) return;
        String claimer = "";
        if (choice == LostFoundItem.Status.CLAIMED) {
            String input = JOptionPane.showInputDialog(this, "Claimed by (name/username):", "");
            if (input != null) claimer = input.trim();
        }
        try {
            List<LostFoundItem> items = ExcelUtil.loadLostFoundItems();
            for (LostFoundItem item : items) {
                if (item.getId() == id) {
                    item.setStatus(choice);
                    if (!claimer.isEmpty()) item.setClaimedBy(claimer);
                    break;
                }
            }
            ExcelUtil.saveLostFoundItems(items);
            Theme.showSuccess(this, "Lost & Found item #" + id + " updated.");
            loadLostFound();
        } catch (IOException ex) {
            Theme.showError(this, "Error updating item: " + ex.getMessage());
        }
    }
}
