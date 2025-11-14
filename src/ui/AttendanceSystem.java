package ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import database.DBConnection;

/**
 * Attendance System - Minimal Professional Design
 * Member check-in/check-out tracking
 */
public class AttendanceSystem extends JPanel {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color ERROR = new Color(239, 68, 68);
    
    // Components
    private JTextField searchField, memberNameField, memberIdField, planField;
    private JLabel statusLabel, checkInTimeLabel;
    private JButton searchBtn, checkInBtn, checkOutBtn, clearBtn;
    private JTable todayAttendanceTable, historyTable;
    private DefaultTableModel todayModel, historyModel;
    private JLabel todayCountLabel, monthCountLabel;
    
    private int selectedMemberId = 0;
    private int activeAttendanceId = 0;
    
    public AttendanceSystem() {
        initializeUI();
        loadTodayAttendance();
        updateStats();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        add(createHeader(), BorderLayout.NORTH);
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainPanel.setOpaque(false);
        
        mainPanel.add(createCheckInPanel());
        mainPanel.add(createAttendancePanel());
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel title = new JLabel("Attendance System");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Track member check-ins and check-outs");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(subtitle);
        
        // Stats
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        statsPanel.setOpaque(false);
        
        todayCountLabel = createStatLabel("Today: 0", SUCCESS);
        monthCountLabel = createStatLabel("This Month: 0", ACCENT);
        
        statsPanel.add(todayCountLabel);
        statsPanel.add(monthCountLabel);
        
        panel.add(textPanel, BorderLayout.WEST);
        panel.add(statsPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JLabel createStatLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(Color.WHITE);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return label;
    }
    
    private JPanel createCheckInPanel() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        
        JLabel sectionTitle = new JLabel("Member Check-In/Out");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Search
        card.add(createFieldLabel("Member ID or Contact"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchPanel.setMaximumSize(new Dimension(500, 42));
        
        searchField = createStyledTextField();
        searchBtn = createStyledButton("Search", ACCENT, new Dimension(100, 42));
        searchBtn.addActionListener(e -> searchMember());
        
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);
        card.add(searchPanel);
        
        card.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Member Info
        card.add(createFieldLabel("Member ID"));
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        memberIdField = createStyledTextField();
        memberIdField.setEditable(false);
        memberIdField.setBackground(BG_PRIMARY);
        card.add(memberIdField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        card.add(createFieldLabel("Name"));
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        memberNameField = createStyledTextField();
        memberNameField.setEditable(false);
        memberNameField.setBackground(BG_PRIMARY);
        card.add(memberNameField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        card.add(createFieldLabel("Plan"));
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        planField = createStyledTextField();
        planField.setEditable(false);
        planField.setBackground(BG_PRIMARY);
        card.add(planField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Status
        statusLabel = new JLabel("Status: Not checked in");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(TEXT_SECONDARY);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(statusLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        
        checkInTimeLabel = new JLabel("Check-in time: --");
        checkInTimeLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        checkInTimeLabel.setForeground(TEXT_SECONDARY);
        checkInTimeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(checkInTimeLabel);
        
        card.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(500, 48));
        
        checkInBtn = createStyledButton("CHECK IN", SUCCESS, new Dimension(140, 45));
        checkInBtn.setEnabled(false);
        checkInBtn.addActionListener(e -> checkIn());
        
        checkOutBtn = createStyledButton("CHECK OUT", ERROR, new Dimension(140, 45));
        checkOutBtn.setEnabled(false);
        checkOutBtn.addActionListener(e -> checkOut());
        
        clearBtn = createStyledButton("Clear", new Color(156, 163, 175), new Dimension(90, 45));
        clearBtn.addActionListener(e -> clearForm());
        
        buttonPanel.add(checkInBtn);
        buttonPanel.add(checkOutBtn);
        buttonPanel.add(clearBtn);
        card.add(buttonPanel);
        
        card.add(Box.createVerticalGlue());
        
        return card;
    }
    
    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        // Today's attendance
        JPanel todayCard = createCard();
        todayCard.setLayout(new BorderLayout(10, 10));
        todayCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));
        
        JLabel todayTitle = new JLabel("Today's Attendance");
        todayTitle.setFont(new Font("Arial", Font.BOLD, 18));
        todayTitle.setForeground(TEXT_PRIMARY);
        todayCard.add(todayTitle, BorderLayout.NORTH);
        
        String[] todayColumns = {"Member", "Check-In", "Check-Out", "Duration"};
        todayModel = new DefaultTableModel(todayColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        todayAttendanceTable = createStyledTable(todayModel);
        JScrollPane todayScroll = new JScrollPane(todayAttendanceTable);
        todayScroll.setBackground(BG_SECONDARY);
        todayScroll.getViewport().setBackground(BG_SECONDARY);
        todayScroll.setBorder(null);
        
        todayCard.add(todayScroll, BorderLayout.CENTER);
        
        panel.add(todayCard);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // History
        JPanel historyCard = createCard();
        historyCard.setLayout(new BorderLayout(10, 10));
        
        JPanel historyHeader = new JPanel(new BorderLayout());
        historyHeader.setOpaque(false);
        
        JLabel historyTitle = new JLabel("Attendance History");
        historyTitle.setFont(new Font("Arial", Font.BOLD, 18));
        historyTitle.setForeground(TEXT_PRIMARY);
        
        JButton refreshBtn = createStyledButton("Refresh", ACCENT, new Dimension(110, 38));
        refreshBtn.addActionListener(e -> {
            loadTodayAttendance();
            updateStats();
        });
        
        historyHeader.add(historyTitle, BorderLayout.WEST);
        historyHeader.add(refreshBtn, BorderLayout.EAST);
        
        historyCard.add(historyHeader, BorderLayout.NORTH);
        
        String[] historyColumns = {"Date", "Member", "Check-In", "Check-Out"};
        historyModel = new DefaultTableModel(historyColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        historyTable = createStyledTable(historyModel);
        historyTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = historyTable.getSelectedRow();
                    if (row != -1) {
                        String memberName = (String) historyTable.getValueAt(row, 1);
                        JOptionPane.showMessageDialog(AttendanceSystem.this,
                            "Member: " + memberName + "\n" +
                            "Date: " + historyTable.getValueAt(row, 0) + "\n" +
                            "Check-In: " + historyTable.getValueAt(row, 2) + "\n" +
                            "Check-Out: " + historyTable.getValueAt(row, 3),
                            "Attendance Details",
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });
        
        JScrollPane historyScroll = new JScrollPane(historyTable);
        historyScroll.setBackground(BG_SECONDARY);
        historyScroll.getViewport().setBackground(BG_SECONDARY);
        historyScroll.setBorder(null);
        
        historyCard.add(historyScroll, BorderLayout.CENTER);
        
        panel.add(historyCard);
        
        return panel;
    }
    
    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        return card;
    }
    
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_SECONDARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.setMaximumSize(new Dimension(500, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 2),
                    BorderFactory.createEmptyBorder(9, 13, 9, 13)
                ));
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
        
        return field;
    }
    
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
                if (button.isEnabled()) button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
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
    
    private void searchMember() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Member ID or Contact!",
                "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "SELECT m.member_id, m.name, p.plan_name, " +
                          "(SELECT attendance_id FROM attendance WHERE member_id = m.member_id " +
                          "AND TRUNC(check_in_time) = TRUNC(SYSDATE) AND check_out_time IS NULL) as active_attendance, " +
                          "(SELECT check_in_time FROM attendance WHERE member_id = m.member_id " +
                          "AND TRUNC(check_in_time) = TRUNC(SYSDATE) AND check_out_time IS NULL) as check_in_time " +
                          "FROM members m LEFT JOIN plans p ON m.plan_id = p.plan_id " +
                          "WHERE m.member_id = ? OR m.contact = ?";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            
            try {
                int memberId = Integer.parseInt(searchText);
                pstmt.setInt(1, memberId);
                pstmt.setString(2, searchText);
            } catch (NumberFormatException e) {
                pstmt.setInt(1, 0);
                pstmt.setString(2, searchText);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                selectedMemberId = rs.getInt("member_id");
                memberIdField.setText(String.valueOf(selectedMemberId));
                memberNameField.setText(rs.getString("name"));
                planField.setText(rs.getString("plan_name") != null ? rs.getString("plan_name") : "No Plan");
                
                // Check if already checked in
                activeAttendanceId = rs.getInt("active_attendance");
                if (activeAttendanceId > 0) {
                    Timestamp checkInTime = rs.getTimestamp("check_in_time");
                    statusLabel.setText("Status: Checked In");
                    statusLabel.setForeground(SUCCESS);
                    checkInTimeLabel.setText("Check-in time: " + new SimpleDateFormat("HH:mm:ss").format(checkInTime));
                    checkInBtn.setEnabled(false);
                    checkOutBtn.setEnabled(true);
                } else {
                    statusLabel.setText("Status: Not checked in");
                    statusLabel.setForeground(TEXT_SECONDARY);
                    checkInTimeLabel.setText("Check-in time: --");
                    checkInBtn.setEnabled(true);
                    checkOutBtn.setEnabled(false);
                }
                
                JOptionPane.showMessageDialog(this, "Member found!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Member not found!", "Not Found", JOptionPane.ERROR_MESSAGE);
                clearForm();
            }
            
            rs.close();
            pstmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void checkIn() {
        if (selectedMemberId == 0) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "INSERT INTO attendance (member_id, check_in_time) VALUES (?, SYSTIMESTAMP)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedMemberId);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Check-in successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                searchMember(); // Refresh status
                loadTodayAttendance();
                updateStats();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Check-in failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void checkOut() {
        if (activeAttendanceId == 0) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "UPDATE attendance SET check_out_time = SYSTIMESTAMP WHERE attendance_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, activeAttendanceId);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Check-out successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTodayAttendance();
                updateStats();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Check-out failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadTodayAttendance() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        todayModel.setRowCount(0);
        historyModel.setRowCount(0);
        
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy");
        
        try {
            // Today's attendance
            String todayQuery = "SELECT m.name, a.check_in_time, a.check_out_time " +
                               "FROM attendance a JOIN members m ON a.member_id = m.member_id " +
                               "WHERE TRUNC(a.check_in_time) = TRUNC(SYSDATE) " +
                               "ORDER BY a.check_in_time DESC";
            
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery(todayQuery);
            
            while (rs1.next()) {
                Timestamp checkIn = rs1.getTimestamp("check_in_time");
                Timestamp checkOut = rs1.getTimestamp("check_out_time");
                
                String duration = "--";
                if (checkOut != null) {
                    long diff = checkOut.getTime() - checkIn.getTime();
                    long hours = diff / (60 * 60 * 1000);
                    long mins = (diff % (60 * 60 * 1000)) / (60 * 1000);
                    duration = String.format("%dh %dm", hours, mins);
                }
                
                Object[] row = {
                    rs1.getString("name"),
                    timeFormat.format(checkIn),
                    checkOut != null ? timeFormat.format(checkOut) : "Still here",
                    duration
                };
                todayModel.addRow(row);
            }
            rs1.close();
            stmt1.close();
            
            // History (last 30 days)
            String historyQuery = "SELECT m.name, a.check_in_time, a.check_out_time " +
                                 "FROM attendance a JOIN members m ON a.member_id = m.member_id " +
                                 "WHERE a.check_in_time >= SYSDATE - 30 AND TRUNC(a.check_in_time) < TRUNC(SYSDATE) " +
                                 "ORDER BY a.check_in_time DESC " +
                                 "FETCH FIRST 50 ROWS ONLY";
            
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(historyQuery);
            
            while (rs2.next()) {
                Timestamp checkIn = rs2.getTimestamp("check_in_time");
                Timestamp checkOut = rs2.getTimestamp("check_out_time");
                
                Object[] row = {
                    dateFormat.format(checkIn),
                    rs2.getString("name"),
                    timeFormat.format(checkIn),
                    checkOut != null ? timeFormat.format(checkOut) : "N/A"
                };
                historyModel.addRow(row);
            }
            rs2.close();
            stmt2.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void updateStats() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            // Today count
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery(
                "SELECT COUNT(*) FROM attendance WHERE TRUNC(check_in_time) = TRUNC(SYSDATE)");
            if (rs1.next()) {
                todayCountLabel.setText("Today: " + rs1.getInt(1));
            }
            rs1.close();
            stmt1.close();
            
            // Month count
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(
                "SELECT COUNT(*) FROM attendance " +
                "WHERE EXTRACT(MONTH FROM check_in_time) = EXTRACT(MONTH FROM SYSDATE) " +
                "AND EXTRACT(YEAR FROM check_in_time) = EXTRACT(YEAR FROM SYSDATE)");
            if (rs2.next()) {
                monthCountLabel.setText("This Month: " + rs2.getInt(1));
            }
            rs2.close();
            stmt2.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void clearForm() {
        selectedMemberId = 0;
        activeAttendanceId = 0;
        searchField.setText("");
        memberIdField.setText("");
        memberNameField.setText("");
        planField.setText("");
        statusLabel.setText("Status: Not checked in");
        statusLabel.setForeground(TEXT_SECONDARY);
        checkInTimeLabel.setText("Check-in time: --");
        checkInBtn.setEnabled(false);
        checkOutBtn.setEnabled(false);
    }
}