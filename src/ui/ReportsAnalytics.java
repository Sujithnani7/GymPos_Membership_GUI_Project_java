package ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import database.DBConnection;

/**
 * Reports & Analytics - Minimal Professional Design
 * Visual reports, charts, and data analysis
 */
public class ReportsAnalytics extends JPanel {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color ERROR = new Color(239, 68, 68);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color INFO = new Color(168, 85, 247);
    
    // Components
    private JTable revenueTable, topPlansTable, expiringTable;
    private DefaultTableModel revenueModel, topPlansModel, expiringModel;
    private JLabel totalRevenueLabel, monthRevenueLabel, todayRevenueLabel;
    private JLabel totalMembersLabel, activeMembersLabel, expiringSoonLabel;
    private JComboBox<String> periodCombo;
    private JPanel chartPanel;
    
    public ReportsAnalytics() {
        initializeUI();
        loadData();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        add(createHeader(), BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(createMainContent());
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(BG_PRIMARY);
        scrollPane.getViewport().setBackground(BG_PRIMARY);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Business insights and performance metrics");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(subtitle);
        
        // Period filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.setOpaque(false);
        
        JLabel filterLabel = new JLabel("Period: ");
        filterLabel.setForeground(TEXT_SECONDARY);
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        
        periodCombo = new JComboBox<>(new String[]{"Today", "This Week", "This Month", "This Year", "All Time"});
        periodCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        periodCombo.setBackground(BG_SECONDARY);
        periodCombo.setForeground(TEXT_PRIMARY);
        periodCombo.setPreferredSize(new Dimension(140, 38));
        periodCombo.addActionListener(e -> loadData());
        
        JButton refreshBtn = createStyledButton("Refresh", ACCENT);
        refreshBtn.addActionListener(e -> loadData());
        
        filterPanel.add(filterLabel);
        filterPanel.add(periodCombo);
        filterPanel.add(refreshBtn);
        
        panel.add(textPanel, BorderLayout.WEST);
        panel.add(filterPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createMainContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PRIMARY);
        
        // Summary Cards
        panel.add(createSummaryCards());
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Revenue Table
        panel.add(createRevenueSection());
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Two column layout
        JPanel twoColPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        twoColPanel.setOpaque(false);
        twoColPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        
        twoColPanel.add(createTopPlansSection());
        twoColPanel.add(createExpiringMembersSection());
        
        panel.add(twoColPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Charts section
        panel.add(createChartsSection());
        
        return panel;
    }
    
    private JPanel createSummaryCards() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 20, 20));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        
        // Revenue cards
        totalRevenueLabel = new JLabel("₹0.00");
        panel.add(createStatCard("Total Revenue", totalRevenueLabel, "All time", WARNING));
        
        monthRevenueLabel = new JLabel("₹0.00");
        panel.add(createStatCard("This Month", monthRevenueLabel, "Current month", SUCCESS));
        
        todayRevenueLabel = new JLabel("₹0.00");
        panel.add(createStatCard("Today", todayRevenueLabel, "Today's revenue", ACCENT));
        
        // Member cards
        totalMembersLabel = new JLabel("0");
        panel.add(createStatCard("Total Members", totalMembersLabel, "All members", INFO));
        
        activeMembersLabel = new JLabel("0");
        panel.add(createStatCard("Active", activeMembersLabel, "Active memberships", SUCCESS));
        
        expiringSoonLabel = new JLabel("0");
        panel.add(createStatCard("Expiring Soon", expiringSoonLabel, "Next 7 days", ERROR));
        
        return panel;
    }
    
    private JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color color) {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(color);
        
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(TEXT_PRIMARY);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private JPanel createRevenueSection() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        
        JLabel sectionTitle = new JLabel("Revenue History");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);
        
        String[] columns = {"Date", "Member", "Plan", "Amount", "Mode"};
        revenueModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        revenueTable = createStyledTable(revenueModel);
        JScrollPane scrollPane = new JScrollPane(revenueTable);
        scrollPane.setBackground(BG_SECONDARY);
        scrollPane.getViewport().setBackground(BG_SECONDARY);
        scrollPane.setBorder(null);
        
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createTopPlansSection() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        
        JLabel sectionTitle = new JLabel("Top Plans");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);
        
        String[] columns = {"Plan", "Members", "Revenue"};
        topPlansModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        topPlansTable = createStyledTable(topPlansModel);
        JScrollPane scrollPane = new JScrollPane(topPlansTable);
        scrollPane.setBackground(BG_SECONDARY);
        scrollPane.getViewport().setBackground(BG_SECONDARY);
        scrollPane.setBorder(null);
        
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createExpiringMembersSection() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        
        JLabel sectionTitle = new JLabel("Expiring Soon");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);
        
        String[] columns = {"Member", "Expiry Date"};
        expiringModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        expiringTable = createStyledTable(expiringModel);
        JScrollPane scrollPane = new JScrollPane(expiringTable);
        scrollPane.setBackground(BG_SECONDARY);
        scrollPane.getViewport().setBackground(BG_SECONDARY);
        scrollPane.setBorder(null);
        
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createChartsSection() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        
        JLabel sectionTitle = new JLabel("Visual Analytics");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);
        
        chartPanel = new JPanel();
        chartPanel.setBackground(BG_SECONDARY);
        chartPanel.setLayout(new GridLayout(1, 2, 20, 0));
        
        // Simple bar chart representation
        chartPanel.add(createSimpleBarChart());
        chartPanel.add(createSimplePieChart());
        
        card.add(chartPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createSimpleBarChart() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Simple bar chart
                int width = getWidth();
                int height = getHeight();
                
                g2d.setColor(TEXT_PRIMARY);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                g2d.drawString("Monthly Revenue Trend", 20, 30);
                
                // Draw bars (sample data)
                int[] values = {60, 80, 70, 90, 85, 95};
                String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
                
                int barWidth = width / (months.length + 2);
                int maxHeight = height - 80;
                
                for (int i = 0; i < values.length; i++) {
                    int barHeight = (values[i] * maxHeight) / 100;
                    int x = (i + 1) * barWidth;
                    int y = height - barHeight - 40;
                    
                    // Solid color bars
                    g2d.setColor(ACCENT);
                    g2d.fillRect(x, y, barWidth - 10, barHeight);
                    
                    // Label
                    g2d.setColor(TEXT_SECONDARY);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 11));
                    g2d.drawString(months[i], x + 5, height - 20);
                }
            }
        };
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        panel.setPreferredSize(new Dimension(300, 250));
        return panel;
    }
    
    private JPanel createSimplePieChart() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(TEXT_PRIMARY);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                g2d.drawString("Plan Distribution", 20, 30);
                
                // Simple pie chart
                int centerX = getWidth() / 2;
                int centerY = (getHeight() / 2) + 20;
                int radius = 80;
                
                int[] values = {120, 90, 60, 30}; // Sample data
                Color[] colors = {ACCENT, SUCCESS, WARNING};
                String[] labels = {"Basic", "Standard", "Premium", "Elite"};
                
                int total = 0;
                for (int v : values) total += v;
                
                int startAngle = 0;
                for (int i = 0; i < values.length; i++) {
                    int arcAngle = (values[i] * 360) / total;
                    
                    g2d.setColor(colors[i]);
                    g2d.fillArc(centerX - radius, centerY - radius, 
                               radius * 2, radius * 2, startAngle, arcAngle);
                    
                    // Legend
                    g2d.fillRect(20, 60 + (i * 25), 15, 15);
                    g2d.setColor(TEXT_PRIMARY);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                    g2d.drawString(labels[i] + " (" + values[i] + ")", 40, 72 + (i * 25));
                    
                    startAngle += arcAngle;
                }
            }
        };
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        panel.setPreferredSize(new Dimension(300, 250));
        return panel;
    }
    
    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return card;
    }
    
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(BG_SECONDARY);
        table.setGridColor(BORDER);
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        
        return table;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(110, 38));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void loadData() {
        loadSummary();
        loadRevenueHistory();
        loadTopPlans();
        loadExpiringMembers();
        repaint();
    }
    
    private void loadSummary() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            // Total revenue
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery("SELECT NVL(SUM(amount), 0) FROM payments");
            if (rs1.next()) {
                totalRevenueLabel.setText("₹" + String.format("%.2f", rs1.getDouble(1)));
            }
            rs1.close();
            stmt1.close();
            
            // Month revenue
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(
                "SELECT NVL(SUM(amount), 0) FROM payments " +
                "WHERE EXTRACT(MONTH FROM payment_date) = EXTRACT(MONTH FROM SYSDATE) " +
                "AND EXTRACT(YEAR FROM payment_date) = EXTRACT(YEAR FROM SYSDATE)");
            if (rs2.next()) {
                monthRevenueLabel.setText("₹" + String.format("%.2f", rs2.getDouble(1)));
            }
            rs2.close();
            stmt2.close();
            
            // Today revenue
            Statement stmt3 = conn.createStatement();
            ResultSet rs3 = stmt3.executeQuery(
                "SELECT NVL(SUM(amount), 0) FROM payments WHERE TRUNC(payment_date) = TRUNC(SYSDATE)");
            if (rs3.next()) {
                todayRevenueLabel.setText("₹" + String.format("%.2f", rs3.getDouble(1)));
            }
            rs3.close();
            stmt3.close();
            
            // Total members
            Statement stmt4 = conn.createStatement();
            ResultSet rs4 = stmt4.executeQuery("SELECT COUNT(*) FROM members");
            if (rs4.next()) {
                totalMembersLabel.setText(String.valueOf(rs4.getInt(1)));
            }
            rs4.close();
            stmt4.close();
            
            // Active members
            Statement stmt5 = conn.createStatement();
            ResultSet rs5 = stmt5.executeQuery(
                "SELECT COUNT(*) FROM members WHERE status = 'Active' AND expiry_date >= SYSDATE");
            if (rs5.next()) {
                activeMembersLabel.setText(String.valueOf(rs5.getInt(1)));
            }
            rs5.close();
            stmt5.close();
            
            // Expiring soon
            Statement stmt6 = conn.createStatement();
            ResultSet rs6 = stmt6.executeQuery(
                "SELECT COUNT(*) FROM members WHERE expiry_date BETWEEN SYSDATE AND SYSDATE + 7");
            if (rs6.next()) {
                expiringSoonLabel.setText(String.valueOf(rs6.getInt(1)));
            }
            rs6.close();
            stmt6.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadRevenueHistory() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        revenueModel.setRowCount(0);
        
        try {
            String query = "SELECT p.payment_date, m.name, pl.plan_name, p.amount, p.payment_mode " +
                          "FROM payments p " +
                          "JOIN members m ON p.member_id = m.member_id " +
                          "LEFT JOIN plans pl ON p.plan_id = pl.plan_id " +
                          "ORDER BY p.payment_date DESC " +
                          "FETCH FIRST 10 ROWS ONLY";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
            
            while (rs.next()) {
                Object[] row = {
                    sdf.format(rs.getDate("payment_date")),
                    rs.getString("name"),
                    rs.getString("plan_name"),
                    "₹" + String.format("%.2f", rs.getDouble("amount")),
                    rs.getString("payment_mode")
                };
                revenueModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadTopPlans() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        topPlansModel.setRowCount(0);
        
        try {
            String query = "SELECT pl.plan_name, COUNT(m.member_id) as member_count, " +
                          "NVL(SUM(p.amount), 0) as total_revenue " +
                          "FROM plans pl " +
                          "LEFT JOIN members m ON pl.plan_id = m.plan_id " +
                          "LEFT JOIN payments p ON pl.plan_id = p.plan_id " +
                          "GROUP BY pl.plan_name " +
                          "ORDER BY total_revenue DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("plan_name"),
                    rs.getInt("member_count"),
                    "₹" + String.format("%.2f", rs.getDouble("total_revenue"))
                };
                topPlansModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadExpiringMembers() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        expiringModel.setRowCount(0);
        
        try {
            String query = "SELECT name, expiry_date FROM members " +
                          "WHERE expiry_date BETWEEN SYSDATE AND SYSDATE + 7 " +
                          "ORDER BY expiry_date";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("name"),
                    sdf.format(rs.getDate("expiry_date"))
                };
                expiringModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}