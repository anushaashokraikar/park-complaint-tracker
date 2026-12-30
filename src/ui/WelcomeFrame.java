package src.ui;

import src.model.Complaint;
import src.model.LostFoundItem;
import src.model.Suggestion;
import src.util.ExcelUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Nature-inspired Welcome / Home screen with live Excel summary cards and role portals.
 */
public class WelcomeFrame extends JFrame {
    private JLabel lblTotalComplaints = new JLabel("0");
    private JLabel lblResolvedComplaints = new JLabel("0");
    private JLabel lblSuggestions = new JLabel("0");
    private JLabel lblLostFound = new JLabel("0");

    public WelcomeFrame() {
        setTitle("Public Park & Garden Maintenance Complaint Tracker");
        setSize(960, 640);
        setMinimumSize(new Dimension(860, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadStats();
        setVisible(true);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.MINT_BG);

        // Top Navigation Bar
        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnLogin = Theme.secondaryButton("Sign In");
        JButton btnRegister = Theme.primaryButton("Citizen Register");
        btnLogin.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        btnRegister.addActionListener(e -> new RegisterFrame(this));
        navButtons.add(btnLogin);
        navButtons.add(btnRegister);

        root.add(Theme.createHeaderBar(
                "GreenSpace Park Care",
                "Public Park & Garden Maintenance Complaint Tracker  |  Powered by Java & MS Excel",
                navButtons), BorderLayout.NORTH);

        // Center Content
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(Theme.MINT_BG);
        center.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Hero Banner Card
        JPanel hero = new JPanel(new BorderLayout(16, 12));
        hero.setBackground(Color.WHITE);
        hero.setBorder(Theme.cardBorder());
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JPanel heroText = new JPanel(new GridLayout(3, 1, 0, 6));
        heroText.setOpaque(false);
        JLabel heroHeading = new JLabel("Keep Our Parks Clean, Safe & Green");
        heroHeading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heroHeading.setForeground(Theme.PRIMARY_DARK);

        JLabel heroSub = new JLabel("<html><body style='width:580px;color:#122016;'>Report damaged benches, broken streetlights, garbage overflow, water leaks, or park emergencies. Track resolution progress and collaborate with municipal staff.</body></html>");
        heroSub.setFont(Theme.FONT_BODY);
        heroSub.setForeground(Theme.TEXT_DARK);

        JPanel heroActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        heroActions.setOpaque(false);
        JButton btnGetStarted = Theme.primaryButton("Login to Dashboard");
        JButton btnNewCitizen = Theme.secondaryButton("Create Citizen Account");
        btnGetStarted.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        btnNewCitizen.addActionListener(e -> new RegisterFrame(this));
        heroActions.add(btnGetStarted);
        heroActions.add(btnNewCitizen);

        heroText.add(heroHeading);
        heroText.add(heroSub);
        heroText.add(heroActions);
        hero.add(heroText, BorderLayout.CENTER);

        center.add(hero);
        center.add(Box.createVerticalStrut(16));

        // Live Stats Row
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statsGrid.add(Theme.createStatCard("Total Complaints Logged", lblTotalComplaints, Theme.PRIMARY));
        statsGrid.add(Theme.createStatCard("Issues Resolved", lblResolvedComplaints, Theme.PRIMARY_LIGHT));
        statsGrid.add(Theme.createStatCard("Citizen Suggestions", lblSuggestions, Theme.INFO));
        statsGrid.add(Theme.createStatCard("Lost & Found Items", lblLostFound, Theme.WARNING));
        center.add(statsGrid);
        center.add(Box.createVerticalStrut(16));

        // Feature Cards
        JPanel features = new JPanel(new GridLayout(1, 3, 14, 0));
        features.setOpaque(false);
        features.add(featureCard("Citizens & Visitors",
                "• Submit maintenance & emergency reports\n• Attach photo evidence of issues\n• Track validation & status updates\n• Rate resolved work & share suggestions"));
        features.add(featureCard("Park Administrators",
                "• Monitor all park complaints & emergencies\n• Validate dates & authenticity\n• Assign tasks to maintenance staff\n• Manage suggestions & lost/found desk"));
        features.add(featureCard("Maintenance Staff",
                "• View assigned park repair tasks\n• Prioritize emergency hazards first\n• Inspect uploaded site photos\n• Update progress, remarks & completion"));
        center.add(features);

        root.add(center, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_GREEN),
                new EmptyBorder(8, 20, 8, 20)));
        JLabel lblFoot = new JLabel("Excel Database: data/park_tracker.xlsx   |   Demo Accounts: citizen1 / staff1 / admin");
        lblFoot.setFont(Theme.FONT_SMALL);
        lblFoot.setForeground(Theme.TEXT_MUTED);
        footer.add(lblFoot, BorderLayout.WEST);
        root.add(footer, BorderLayout.SOUTH);

        add(root);
    }

    private JPanel featureCard(String title, String bullets) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(Theme.cardBorder());

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.FONT_SUBTITLE);
        lblTitle.setForeground(Theme.PRIMARY_DARK);

        JTextArea area = new JTextArea(bullets);
        area.setFont(Theme.FONT_BODY);
        area.setForeground(Theme.TEXT_DARK);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private void loadStats() {
        try {
            List<Complaint> complaints = ExcelUtil.loadComplaints();
            List<Suggestion> suggestions = ExcelUtil.loadSuggestions();
            List<LostFoundItem> items = ExcelUtil.loadLostFoundItems();

            long resolved = complaints.stream()
                    .filter(c -> c.getStatus() == Complaint.Status.RESOLVED)
                    .count();
            lblTotalComplaints.setText(String.valueOf(complaints.size()));
            lblResolvedComplaints.setText(String.valueOf(resolved));
            lblSuggestions.setText(String.valueOf(suggestions.size()));
            lblLostFound.setText(String.valueOf(items.size()));
        } catch (Exception ignored) {
        }
    }
}
