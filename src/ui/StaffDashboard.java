package src.ui;

import src.model.Complaint;
import src.model.Complaint.Status;
import src.model.LostFoundItem;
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
 * Maintenance Staff portal for inspecting assigned park tasks, updating progress, and assisting with Lost & Found.
 */
public class StaffDashboard extends JFrame {
    private final User staffUser;

    private final JLabel lblAssigned = new JLabel("0");
    private final JLabel lblInProgress = new JLabel("0");
    private final JLabel lblResolved = new JLabel("0");
    private final JLabel lblEmergency = new JLabel("0");

    private DefaultTableModel taskModel;
    private JTable taskTable;
    private List<Complaint> assignedComplaints = new ArrayList<>();

    private DefaultTableModel lostFoundModel;
    private JTable lostFoundTable;

    public StaffDashboard(User staffUser) {
        this.staffUser = staffUser;
        setTitle("Maintenance Staff Dashboard - " + staffUser.getFullName());
        setSize(1080, 660);
        setMinimumSize(new Dimension(900, 560));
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
                "Maintenance Staff Portal — " + staffUser.getFullName(),
                "View assigned park tasks, prioritize emergencies, and update repair progress",
                btnLogout), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.MINT_BG);
        content.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(Theme.createStatCard("Assigned Tasks", lblAssigned, Theme.PRIMARY));
        stats.add(Theme.createStatCard("In Progress", lblInProgress, Theme.INFO));
        stats.add(Theme.createStatCard("Completed", lblResolved, Theme.PRIMARY_LIGHT));
        stats.add(Theme.createStatCard("Urgent Emergencies", lblEmergency, Theme.DANGER));
        content.add(stats, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Assigned Maintenance Tasks", buildTasksTab());
        tabs.addTab("Lost & Found Desk", buildLostFoundTab());
        content.add(tabs, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        add(root);
    }

    private JPanel buildTasksTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton btnUpdate = Theme.primaryButton("Update Progress / Remarks");
        btnUpdate.addActionListener(e -> updateProgress());
        JButton btnDetails = Theme.secondaryButton("View Details & Photo");
        btnDetails.addActionListener(e -> viewDetails());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAll());
        top.add(btnUpdate);
        top.add(btnDetails);
        top.add(btnRefresh);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Date Reported", "Park", "Location", "Category", "Emergency", "Status", "Remarks", "Citizen Rating"};
        taskModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        taskTable = new JTable(taskModel);
        Theme.styleTable(taskTable);
        TableCellRenderer renderer = Theme.createStatusRenderer(5);
        for (int i = 0; i < cols.length; i++) {
            taskTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        panel.add(new JScrollPane(taskTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLostFoundTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton btnMarkClaimed = Theme.primaryButton("Mark Item Claimed");
        btnMarkClaimed.addActionListener(e -> markLostFoundClaimed());
        JButton btnRefresh = Theme.secondaryButton("Refresh");
        btnRefresh.addActionListener(e -> loadLostFound());
        top.add(btnMarkClaimed);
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

    private void refreshAll() {
        loadTasks();
        loadLostFound();
    }

    private void loadTasks() {
        taskModel.setRowCount(0);
        assignedComplaints.clear();
        try {
            int total = 0, inProg = 0, resolved = 0, emerg = 0;
            for (Complaint c : ExcelUtil.loadComplaints()) {
                if (!staffUser.getUsername().equalsIgnoreCase(c.getAssignedStaff())) continue;
                total++;
                if (c.getStatus() == Status.IN_PROGRESS) inProg++;
                else if (c.getStatus() == Status.RESOLVED) resolved++;
                if (c.isEmergency() && c.getStatus() != Status.RESOLVED && c.getStatus() != Status.REJECTED) emerg++;

                assignedComplaints.add(c);
                taskModel.addRow(new Object[]{
                        c.getId(),
                        c.getDateReported().format(ExcelUtil.DISPLAY_FORMAT),
                        c.getParkName(),
                        c.getLocation(),
                        c.getCategory(),
                        c.isEmergency() ? "YES" : "No",
                        c.getStatus().name(),
                        c.getStaffRemarks().isEmpty() ? "-" : c.getStaffRemarks(),
                        c.getRating() > 0 ? c.getRating() + " / 5" : "-"
                });
            }
            lblAssigned.setText(String.valueOf(total));
            lblInProgress.setText(String.valueOf(inProg));
            lblResolved.setText(String.valueOf(resolved));
            lblEmergency.setText(String.valueOf(emerg));
        } catch (IOException ex) {
            Theme.showError(this, "Error loading tasks: " + ex.getMessage());
        }
    }

    private void loadLostFound() {
        lostFoundModel.setRowCount(0);
        try {
            for (LostFoundItem item : ExcelUtil.loadLostFoundItems()) {
                lostFoundModel.addRow(new Object[]{
                        item.getId(), item.getDateReported().format(ExcelUtil.DISPLAY_FORMAT),
                        item.getType().name(), item.getItemName(), item.getParkName(), item.getLocation(),
                        item.getDescription(), item.getContactInfo(), item.getStatus().name(),
                        item.getClaimedBy().isEmpty() ? "-" : item.getClaimedBy()
                });
            }
        } catch (IOException ex) {
            Theme.showError(this, "Error loading lost & found: " + ex.getMessage());
        }
    }

    private void viewDetails() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a task row first.");
            return;
        }
        new ComplaintDetailDialog(this, assignedComplaints.get(row));
    }

    private void updateProgress() {
        int row = taskTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select a task to update.");
            return;
        }
        Complaint selected = assignedComplaints.get(row);
        JComboBox<Status> cbStatus = new JComboBox<>(new Status[]{Status.IN_PROGRESS, Status.RESOLVED, Status.REJECTED});
        cbStatus.setSelectedItem(selected.getStatus() == Status.ASSIGNED ? Status.IN_PROGRESS : selected.getStatus());
        JTextArea taRemarks = new JTextArea(selected.getStaffRemarks(), 4, 24);
        taRemarks.setLineWrap(true);
        taRemarks.setWrapStyleWord(true);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("Progress Status:"), gbc);
        gbc.gridx = 1; p.add(cbStatus, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; p.add(new JLabel("Work Remarks:"), gbc);
        gbc.gridy = 2; p.add(new JScrollPane(taRemarks), gbc);

        if (JOptionPane.showConfirmDialog(this, p, "Update Task #" + selected.getId(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                List<Complaint> all = ExcelUtil.loadComplaints();
                for (Complaint c : all) {
                    if (c.getId() == selected.getId()) {
                        c.setStatus((Status) cbStatus.getSelectedItem());
                        c.setStaffRemarks(taRemarks.getText().trim());
                        break;
                    }
                }
                ExcelUtil.saveComplaints(all);
                Theme.showSuccess(this, "Task #" + selected.getId() + " updated.");
                loadTasks();
            } catch (IOException ex) {
                Theme.showError(this, "Error updating task: " + ex.getMessage());
            }
        }
    }

    private void markLostFoundClaimed() {
        int row = lostFoundTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "Select an item first.");
            return;
        }
        int id = (int) lostFoundModel.getValueAt(row, 0);
        String claimer = JOptionPane.showInputDialog(this, "Enter name of person claiming item #" + id + ":");
        if (claimer == null || claimer.trim().isEmpty()) return;
        try {
            List<LostFoundItem> items = ExcelUtil.loadLostFoundItems();
            for (LostFoundItem item : items) {
                if (item.getId() == id) {
                    item.setStatus(LostFoundItem.Status.CLAIMED);
                    item.setClaimedBy(claimer.trim());
                    break;
                }
            }
            ExcelUtil.saveLostFoundItems(items);
            Theme.showSuccess(this, "Item #" + id + " marked as CLAIMED.");
            loadLostFound();
        } catch (IOException ex) {
            Theme.showError(this, "Error updating item: " + ex.getMessage());
        }
    }
}
