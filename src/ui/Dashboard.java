package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DBConnection;

/**
 * Minimal Dashboard - Clean Professional Design
 */
public class Dashboard extends JFrame {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color ACCENT_HOVER = new Color(29, 78, 216);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color ERROR = new Color(239, 68, 68);
    
    private JPanel sidebarPanel;
    private JPanel contentPanel;
    private JButton selectedButton = null;
    
    private int totalMembers = 0;
    private int activeMembers = 0;
    private int expiringSoon = 0;
    private double monthlyRevenue = 0.0;
    
    public Dashboard() {
        initializeUI();
        loadDashboardData();
    }
    
    private void initializeUI() {
        setTitle("Gym Management System");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        getContentPane().setBackground(BG_PRIMARY);
        
        createSidebar();
        createContentArea();
        
        setVisible(true);
    }
    
    private void createSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(BG_SECONDARY);
        sidebarPanel.setPreferredSize(new Dimension(260, getHeight()));
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        
        // Logo
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        
        JLabel logoLabel = new JLabel("GYM SYSTEM");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 20));
        logoLabel.setForeground(TEXT_PRIMARY);
        logoPanel.add(logoLabel);
        
        sidebarPanel.add(logoPanel);
        
        // Divider
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(260, 1));
        sep.setForeground(BORDER);
        sidebarPanel.add(sep);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Menu items
        String[] menuItems = {
            "Dashboard",
            "Member Registration",
            "View Members",
            "Payment & Billing",
            "Plans Management",
            "Trainer Management",
            "Attendance System",
            "Reports & Analytics",
            "Settings",
            "Logout"
        };
        
        for (int i = 0; i < menuItems.length; i++) {
            JButton btn = createSidebarButton(menuItems[i]);
            sidebarPanel.add(btn);
            sidebarPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            
            if (i == 0) {
                setSelectedButton(btn);
            }
        }
        
        sidebarPanel.add(Box.createVerticalGlue());
        
        // Version
        JLabel versionLabel = new JLabel("v1.0.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        versionLabel.setForeground(TEXT_SECONDARY);
        versionLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        sidebarPanel.add(versionLabel);
        
        add(sidebarPanel, BorderLayout.WEST);
    }
    
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(BG_SECONDARY);
        btn.setMinimumSize(new Dimension(240, 44));
        btn.setMaximumSize(new Dimension(240, 44));
        btn.setPreferredSize(new Dimension(240, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setVerticalAlignment(SwingConstants.CENTER);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != selectedButton) {
                    btn.setBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 20));
                }
            }
            public void mouseExited(MouseEvent e) {
                if (btn != selectedButton) {
                    btn.setBackground(BG_SECONDARY);
                }
            }
        });
        
        btn.addActionListener(e -> {
            setSelectedButton(btn);
            handleMenuClick(text);
        });
        
        return btn;
    }
    
    private void setSelectedButton(JButton button) {
        if (selectedButton != null) {
            selectedButton.setForeground(TEXT_PRIMARY);
            selectedButton.setBackground(BG_SECONDARY);
            selectedButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        }
        
        selectedButton = button;
        selectedButton.setForeground(ACCENT);
        selectedButton.setBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 20));
        selectedButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT),
            BorderFactory.createEmptyBorder(10, 17, 10, 20)
        ));
    }
    
    private void handleMenuClick(String menu) {
        if (menu.equals("Dashboard")) {
            loadDashboardData();
            refreshDashboard();
        } else if (menu.equals("Member Registration")) {
            switchToPanel(new MemberRegistration());
        } else if (menu.equals("View Members")) {
            switchToPanel(new ViewMembers());
        } else if (menu.equals("Payment & Billing")) {
            switchToPanel(new PaymentSystem());
        } else if (menu.equals("Plans Management")) {
            switchToPanel(new PlanManagement());
        } else if (menu.equals("Trainer Management")) {
            switchToPanel(new TrainerManagement());
        } else if (menu.equals("Attendance System")) {
            switchToPanel(new AttendanceSystem());
        } else if (menu.equals("Reports & Analytics")) {
            switchToPanel(new ReportsAnalytics());
        } else if (menu.equals("Settings")) {
            switchToPanel(new Settings());
        } else if (menu.equals("Logout")) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Logout Confirmation",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginPage();
            }
        }
    }
    
    private void switchToPanel(JPanel newPanel) {
        contentPanel.removeAll();
        contentPanel.add(newPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void createContentArea() {
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_PRIMARY);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Welcome back, here's your overview");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(TEXT_SECONDARY);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(subtitle);
        
        header.add(titlePanel, BorderLayout.WEST);
        
        contentPanel.add(header, BorderLayout.NORTH);
        
        // Stats
        JPanel statsPanel = createStatsPanel();
        contentPanel.add(statsPanel, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        
        panel.add(createStatCard("Total Members", String.valueOf(totalMembers), "All registered", ACCENT));
        panel.add(createStatCard("Active Members", String.valueOf(activeMembers), "Currently active", SUCCESS));
        panel.add(createStatCard("Monthly Revenue", "Rs. " + String.format("%.0f", monthlyRevenue), "This month", WARNING));
        panel.add(createStatCard("Expiring Soon", String.valueOf(expiringSoon), "Next 7 days", ERROR));
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, String subtitle, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBackground(BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_SECONDARY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private void loadDashboardData() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery("SELECT COUNT(*) FROM members");
            if (rs1.next()) totalMembers = rs1.getInt(1);
            rs1.close();
            stmt1.close();
            
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery("SELECT COUNT(*) FROM members WHERE status = 'Active'");
            if (rs2.next()) activeMembers = rs2.getInt(1);
            rs2.close();
            stmt2.close();
            
            Statement stmt3 = conn.createStatement();
            ResultSet rs3 = stmt3.executeQuery("SELECT COUNT(*) FROM members WHERE expiry_date BETWEEN SYSDATE AND SYSDATE + 7");
            if (rs3.next()) expiringSoon = rs3.getInt(1);
            rs3.close();
            stmt3.close();
            
            Statement stmt4 = conn.createStatement();
            ResultSet rs4 = stmt4.executeQuery(
                "SELECT NVL(SUM(amount), 0) FROM payments " +
                "WHERE EXTRACT(MONTH FROM payment_date) = EXTRACT(MONTH FROM SYSDATE) " +
                "AND EXTRACT(YEAR FROM payment_date) = EXTRACT(YEAR FROM SYSDATE)");
            if (rs4.next()) monthlyRevenue = rs4.getDouble(1);
            rs4.close();
            stmt4.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void refreshDashboard() {
        contentPanel.removeAll();
        createContentArea();
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new Dashboard());
    }
}