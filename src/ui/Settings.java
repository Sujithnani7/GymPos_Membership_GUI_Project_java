package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DBConnection;

/**
 * Settings - Minimal Professional Design
 * System configuration and preferences
 */
public class Settings extends JPanel {
    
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
    private JTextField currentUserField, newUsernameField, gymNameField, gymAddressField, gymContactField;
    private JPasswordField currentPasswordField, newPasswordField, confirmPasswordField;
    private JButton changePasswordBtn, updateGymInfoBtn, backupBtn, exportBtn, clearDataBtn;
    
    public Settings() {
        initializeUI();
        loadCurrentUser();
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
        
        JLabel title = new JLabel("Settings & Configuration");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Manage system preferences and security");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(subtitle);
        
        panel.add(textPanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createMainContent() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_PRIMARY);
        
        // Account Settings
        panel.add(createAccountSection());
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Gym Information
        panel.add(createGymInfoSection());
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Database Management
        panel.add(createDatabaseSection());
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // System Info
        panel.add(createSystemInfoSection());
        
        return panel;
    }
    
    private JPanel createAccountSection() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 480));
        
        JLabel sectionTitle = new JLabel("Account Settings");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Current User
        card.add(createFieldLabel("Current Username"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        currentUserField = createStyledTextField();
        currentUserField.setEditable(false);
        currentUserField.setBackground(BG_PRIMARY);
        card.add(currentUserField);
        card.add(Box.createRigidArea(new Dimension(0, 25)));
        
        JLabel changePassLabel = new JLabel("Change Password");
        changePassLabel.setFont(new Font("Arial", Font.BOLD, 16));
        changePassLabel.setForeground(TEXT_SECONDARY);
        changePassLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(changePassLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Current Password
        card.add(createFieldLabel("Current Password"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        currentPasswordField = createStyledPasswordField();
        card.add(currentPasswordField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // New Password
        card.add(createFieldLabel("New Password"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        newPasswordField = createStyledPasswordField();
        card.add(newPasswordField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Confirm Password
        card.add(createFieldLabel("Confirm New Password"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        confirmPasswordField = createStyledPasswordField();
        card.add(confirmPasswordField);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        changePasswordBtn = createStyledButton("Change Password", SUCCESS, new Dimension(180, 45));
        changePasswordBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        changePasswordBtn.addActionListener(e -> changePassword());
        card.add(changePasswordBtn);
        
        return card;
    }
    
    private JPanel createGymInfoSection() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        
        JLabel sectionTitle = new JLabel("Gym Information");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Gym Name
        card.add(createFieldLabel("Gym Name"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        gymNameField = createStyledTextField();
        gymNameField.setText("GYM MASTER");
        card.add(gymNameField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Gym Address
        card.add(createFieldLabel("Address"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        gymAddressField = createStyledTextField();
        gymAddressField.setText("Hyderabad, Telangana, India");
        card.add(gymAddressField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Gym Contact
        card.add(createFieldLabel("Contact Number"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        gymContactField = createStyledTextField();
        gymContactField.setText("+91-9876543210");
        card.add(gymContactField);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        updateGymInfoBtn = createStyledButton("Update Information", ACCENT, new Dimension(180, 45));
        updateGymInfoBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateGymInfoBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, 
                "Gym information updated!\n(This is a demo - actual DB update coming soon)", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        });
        card.add(updateGymInfoBtn);
        
        return card;
    }
    
    private JPanel createDatabaseSection() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        
        JLabel sectionTitle = new JLabel("Database Management");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        backupBtn = createStyledButton("Backup Database", SUCCESS, new Dimension(170, 45));
        backupBtn.addActionListener(e -> backupDatabase());
        
        exportBtn = createStyledButton("Export Data", ACCENT, new Dimension(150, 45));
        exportBtn.addActionListener(e -> exportData());
        
        clearDataBtn = createStyledButton("Clear All Data", ERROR, new Dimension(160, 45));
        clearDataBtn.addActionListener(e -> clearAllData());
        
        buttonPanel.add(backupBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(clearDataBtn);
        
        card.add(buttonPanel);
        
        // Warning label
        JLabel warningLabel = new JLabel("⚠ Clear All Data will permanently delete all records!");
        warningLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        warningLabel.setForeground(WARNING);
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(warningLabel);
        
        return card;
    }
    
    private JPanel createSystemInfoSection() {
        JPanel card = createCard();
        card.setLayout(new GridLayout(5, 2, 15, 15));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        
        JLabel sectionTitle = new JLabel("System Information");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        
        card.add(sectionTitle);
        card.add(new JLabel()); // Empty cell
        
        card.add(createInfoLabel("Version:"));
        card.add(createInfoValue("1.0.0"));
        
        card.add(createInfoLabel("Database:"));
        card.add(createInfoValue("Oracle 11g/19c"));
        
        card.add(createInfoLabel("Java Version:"));
        card.add(createInfoValue(System.getProperty("java.version")));
        
        card.add(createInfoLabel("OS:"));
        card.add(createInfoValue(System.getProperty("os.name")));
        
        return card;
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
    
    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(TEXT_SECONDARY);
        return label;
    }
    
    private JLabel createInfoValue(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(TEXT_PRIMARY);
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
        field.setMaximumSize(new Dimension(600, 42));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.isEditable()) {
                    field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 2),
                        BorderFactory.createEmptyBorder(9, 13, 9, 13)
                    ));
                }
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
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_SECONDARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.setMaximumSize(new Dimension(600, 42));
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
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void loadCurrentUser() {
        // In a real application, load from session/preferences
        currentUserField.setText("admin");
    }
    
    private void changePassword() {
        String currentPass = new String(currentPasswordField.getPassword());
        String newPass = new String(newPasswordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());
        
        if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all password fields!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            // Verify current password
            String checkQuery = "SELECT COUNT(*) FROM admin WHERE username = ? AND password = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, currentUserField.getText());
            checkStmt.setString(2, currentPass);
            
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            checkStmt.close();
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "Current password is incorrect!", 
                    "Authentication Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Update password
            String updateQuery = "UPDATE admin SET password = ? WHERE username = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setString(1, newPass);
            updateStmt.setString(2, currentUserField.getText());
            
            int result = updateStmt.executeUpdate();
            updateStmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Password changed successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                currentPasswordField.setText("");
                newPasswordField.setText("");
                confirmPasswordField.setText("");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error changing password: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void backupDatabase() {
        JOptionPane.showMessageDialog(this, 
            "Database Backup\n\n" +
            "Oracle backup can be done using:\n" +
            "• Oracle Data Pump (expdp/impdp)\n" +
            "• RMAN (Recovery Manager)\n" +
            "• SQL Developer Export\n\n" +
            "This is a placeholder for backup functionality.", 
            "Backup Information", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void exportData() {
        JOptionPane.showMessageDialog(this, 
            "Export Data\n\n" +
            "Data can be exported to:\n" +
            "• CSV files\n" +
            "• Excel files (XLSX)\n" +
            "• PDF reports\n\n" +
            "This feature will be implemented in next version.", 
            "Export Information", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearAllData() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "⚠ WARNING ⚠\n\n" +
            "This will permanently delete ALL DATA:\n" +
            "• All members\n" +
            "• All payments\n" +
            "• All attendance records\n" +
            "• All trainers\n\n" +
            "This action CANNOT be undone!\n\n" +
            "Are you absolutely sure?", 
            "CONFIRM DATA DELETION", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        // Second confirmation
        String typed = JOptionPane.showInputDialog(this, 
            "Type 'DELETE ALL' to confirm:", 
            "Final Confirmation", 
            JOptionPane.WARNING_MESSAGE);
        
        if (!"DELETE ALL".equals(typed)) {
            JOptionPane.showMessageDialog(this, "Deletion cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("DELETE FROM attendance");
            stmt.executeUpdate("DELETE FROM payments");
            stmt.executeUpdate("DELETE FROM members");
            stmt.executeUpdate("DELETE FROM trainers");
            stmt.executeUpdate("DELETE FROM plans");
            stmt.close();
            
            DBConnection.commit();
            
            JOptionPane.showMessageDialog(this, 
                "All data has been deleted!\n\n" +
                "Database is now empty.\n" +
                "You may want to add sample data or start fresh.", 
                "Data Cleared", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error clearing data: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}