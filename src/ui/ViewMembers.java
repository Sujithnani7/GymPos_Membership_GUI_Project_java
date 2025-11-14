package ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import database.DBConnection;

/**
 * View Members - Minimal Professional Design
 * Display all members in table with search & filter
 */
public class ViewMembers extends JPanel {
    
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
    
    // Components
    private JTable membersTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JLabel totalMembersLabel, activeMembersLabel, expiredMembersLabel;
    
    public ViewMembers() {
        initializeUI();
        loadMembers();
        updateStats();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        // Header with search
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Table
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);
        
        // Action buttons
        JPanel actionPanel = createActionPanel();
        add(actionPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Create Header with Search & Stats
     */
    private JPanel createHeader() {
        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        // Title Section
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        
        JLabel title = new JLabel("Members List");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("View and manage all gym members");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        
        textPanel.add(title);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(subtitle);
        
        titlePanel.add(textPanel, BorderLayout.WEST);
        
        // Stats Cards
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        statsPanel.setOpaque(false);
        
        totalMembersLabel = createStatLabel("Total: 0", ACCENT);
        activeMembersLabel = createStatLabel("Active: 0", SUCCESS);
        expiredMembersLabel = createStatLabel("Expired: 0", ERROR);
        
        statsPanel.add(totalMembersLabel);
        statsPanel.add(activeMembersLabel);
        statsPanel.add(expiredMembersLabel);
        
        titlePanel.add(statsPanel, BorderLayout.EAST);
        
        mainPanel.add(titlePanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Search & Filter Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchPanel.setOpaque(false);
        
        searchField = new JTextField(25);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setForeground(TEXT_PRIMARY);
        searchField.setBackground(BG_SECONDARY);
        searchField.setCaretColor(TEXT_PRIMARY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                searchMembers();
            }
        });
        
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 2),
                    BorderFactory.createEmptyBorder(9, 13, 9, 13)
                ));
            }
            public void focusLost(FocusEvent e) {
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
        
        JLabel filterLabel = new JLabel("Status:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        filterLabel.setForeground(TEXT_SECONDARY);
        
        statusFilter = new JComboBox<>(new String[]{"All", "Active", "Expired", "Inactive"});
        statusFilter.setFont(new Font("Arial", Font.PLAIN, 14));
        statusFilter.setBackground(BG_SECONDARY);
        statusFilter.setForeground(TEXT_PRIMARY);
        statusFilter.setPreferredSize(new Dimension(140, 42));
        statusFilter.addActionListener(e -> searchMembers());
        
        JButton refreshBtn = createStyledButton("Refresh", ACCENT, new Dimension(120, 42));
        refreshBtn.addActionListener(e -> {
            loadMembers();
            updateStats();
        });
        
        searchPanel.add(searchField);
        searchPanel.add(filterLabel);
        searchPanel.add(statusFilter);
        searchPanel.add(refreshBtn);
        
        mainPanel.add(searchPanel);
        
        return mainPanel;
    }
    
    /**
     * Create Stat Label
     */
    private JLabel createStatLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return label;
    }
    
    /**
     * Create Table Panel
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_SECONDARY);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Table Model
        String[] columns = {"ID", "Name", "Gender", "Age", "Contact", "Plan", "Join Date", "Expiry Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Table
        membersTable = new JTable(tableModel);
        membersTable.setFont(new Font("Arial", Font.PLAIN, 13));
        membersTable.setForeground(TEXT_PRIMARY);
        membersTable.setBackground(BG_SECONDARY);
        membersTable.setGridColor(BORDER);
        membersTable.setRowHeight(40);
        membersTable.setSelectionBackground(new Color(219, 234, 254));
        membersTable.setSelectionForeground(TEXT_PRIMARY);
        membersTable.setShowVerticalLines(true);
        membersTable.setShowHorizontalLines(true);
        membersTable.setIntercellSpacing(new Dimension(1, 1));
        
        // Table Header
        JTableHeader header = membersTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        
        // Column widths
        membersTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        membersTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        membersTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        membersTable.getColumnModel().getColumn(3).setPreferredWidth(50);
        membersTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        membersTable.getColumnModel().getColumn(5).setPreferredWidth(150);
        membersTable.getColumnModel().getColumn(6).setPreferredWidth(100);
        membersTable.getColumnModel().getColumn(7).setPreferredWidth(100);
        membersTable.getColumnModel().getColumn(8).setPreferredWidth(80);
        
        // Custom renderer for status column
        membersTable.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    String status = (String) value;
                    if ("Active".equals(status)) {
                        c.setForeground(SUCCESS);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if ("Expired".equals(status)) {
                        c.setForeground(getForeground());
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(TEXT_SECONDARY);
                    }
                    c.setBackground(BG_SECONDARY);
                }
                
                setHorizontalAlignment(CENTER);
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(membersTable);
        scrollPane.setBackground(BG_SECONDARY);
        scrollPane.getViewport().setBackground(BG_SECONDARY);
        scrollPane.setBorder(null);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create Action Panel
     */
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setOpaque(false);
        
        JButton viewBtn = createStyledButton("View Details", ACCENT, new Dimension(160, 44));
        viewBtn.addActionListener(e -> viewMemberDetails());
        
        JButton editBtn = createStyledButton("Edit Member", WARNING, new Dimension(160, 44));
        editBtn.addActionListener(e -> editMember());
        
        JButton deleteBtn = createStyledButton("Delete Member", ERROR, new Dimension(160, 44));
        deleteBtn.addActionListener(e -> deleteMember());
        
        JButton renewBtn = createStyledButton("Renew Membership", SUCCESS, new Dimension(180, 44));
        renewBtn.addActionListener(e -> renewMembership());
        
        panel.add(viewBtn);
        panel.add(editBtn);
        panel.add(renewBtn);
        panel.add(deleteBtn);
        
        return panel;
    }
    
    /**
     * Create Styled Button
     */
    private JButton createStyledButton(String text, Color bgColor, Dimension size) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setPreferredSize(size);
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
    
    /**
     * Load Members from Database
     */
    private void loadMembers() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        tableModel.setRowCount(0);
        
        try {
            String query = "SELECT m.member_id, m.name, m.gender, m.age, m.contact, " +
                          "p.plan_name, m.join_date, m.expiry_date, " +
                          "CASE WHEN m.expiry_date < SYSDATE THEN 'Expired' " +
                          "WHEN m.status = 'Active' THEN 'Active' ELSE 'Inactive' END as status " +
                          "FROM members m " +
                          "LEFT JOIN plans p ON m.plan_id = p.plan_id " +
                          "ORDER BY m.member_id DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("member_id"),
                    rs.getString("name"),
                    rs.getString("gender"),
                    rs.getInt("age"),
                    rs.getString("contact"),
                    rs.getString("plan_name"),
                    sdf.format(rs.getDate("join_date")),
                    sdf.format(rs.getDate("expiry_date")),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading members: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Search Members
     */
    private void searchMembers() {
        String searchText = searchField.getText().trim().toLowerCase();
        String statusFilterText = (String) statusFilter.getSelectedItem();
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        tableModel.setRowCount(0);
        
        try {
            String query = "SELECT m.member_id, m.name, m.gender, m.age, m.contact, " +
                          "p.plan_name, m.join_date, m.expiry_date, " +
                          "CASE WHEN m.expiry_date < SYSDATE THEN 'Expired' " +
                          "WHEN m.status = 'Active' THEN 'Active' ELSE 'Inactive' END as status " +
                          "FROM members m " +
                          "LEFT JOIN plans p ON m.plan_id = p.plan_id " +
                          "WHERE (LOWER(m.name) LIKE ? OR LOWER(m.contact) LIKE ?) ";
            
            if (!"All".equals(statusFilterText)) {
                if ("Expired".equals(statusFilterText)) {
                    query += "AND m.expiry_date < SYSDATE ";
                } else {
                    query += "AND m.status = ? ";
                }
            }
            
            query += "ORDER BY m.member_id DESC";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, "%" + searchText + "%");
            pstmt.setString(2, "%" + searchText + "%");
            
            if (!"All".equals(statusFilterText) && !"Expired".equals(statusFilterText)) {
                pstmt.setString(3, statusFilterText);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("member_id"),
                    rs.getString("name"),
                    rs.getString("gender"),
                    rs.getInt("age"),
                    rs.getString("contact"),
                    rs.getString("plan_name"),
                    sdf.format(rs.getDate("join_date")),
                    sdf.format(rs.getDate("expiry_date")),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        updateStats();
    }
    
    /**
     * Update Statistics
     */
    private void updateStats() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            Statement stmt = conn.createStatement();
            
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM members");
            int total = rs1.next() ? rs1.getInt(1) : 0;
            rs1.close();
            
            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM members WHERE status = 'Active' AND expiry_date >= SYSDATE");
            int active = rs2.next() ? rs2.getInt(1) : 0;
            rs2.close();
            
            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM members WHERE expiry_date < SYSDATE");
            int expired = rs3.next() ? rs3.getInt(1) : 0;
            rs3.close();
            
            stmt.close();
            
            totalMembersLabel.setText("Total: " + total);
            activeMembersLabel.setText("Active: " + active);
            expiredMembersLabel.setText("Expired: " + expired);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * View Member Details
     */
    private void viewMemberDetails() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int memberId = (int) membersTable.getValueAt(selectedRow, 0);
        String name = (String) membersTable.getValueAt(selectedRow, 1);
        String contact = (String) membersTable.getValueAt(selectedRow, 4);
        String plan = (String) membersTable.getValueAt(selectedRow, 5);
        String expiry = (String) membersTable.getValueAt(selectedRow, 7);
        String status = (String) membersTable.getValueAt(selectedRow, 8);
        
        String details = String.format(
            "Member ID: %d\nName: %s\nContact: %s\nPlan: %s\nExpiry: %s\nStatus: %s",
            memberId, name, contact, plan, expiry, status
        );
        
        JOptionPane.showMessageDialog(this, details, "Member Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Edit Member
     */
    private void editMember() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to edit!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JOptionPane.showMessageDialog(this, "Edit feature coming soon!", "Feature", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Delete Member
     */
    private void deleteMember() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int memberId = (int) membersTable.getValueAt(selectedRow, 0);
        String name = (String) membersTable.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete member: " + name + "?", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Connection conn = DBConnection.getConnection();
            if (conn == null) return;
            
            try {
                String query = "DELETE FROM members WHERE member_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(query);
                pstmt.setInt(1, memberId);
                
                int result = pstmt.executeUpdate();
                pstmt.close();
                
                DBConnection.commit();
                
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Member deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadMembers();
                    updateStats();
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                DBConnection.rollback();
                JOptionPane.showMessageDialog(this, "Error deleting member: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Renew Membership
     */
    private void renewMembership() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to renew!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JOptionPane.showMessageDialog(this, "Renewal feature - use Payment page to record new payment!", "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}