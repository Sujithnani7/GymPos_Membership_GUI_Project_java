package ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DBConnection;

/**
 * Trainer Management - Minimal Professional Design
 * Add, Edit, Delete, View trainers
 */
public class TrainerManagement extends JPanel {
    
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
    private JTable trainersTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, specializationField, contactField, emailField, salaryField;
    private JComboBox<String> statusCombo;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn, viewMembersBtn;
    
    private int selectedTrainerId = 0;
    
    public TrainerManagement() {
        initializeUI();
        loadTrainers();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        add(createHeader(), BorderLayout.NORTH);
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainPanel.setOpaque(false);
        
        mainPanel.add(createFormPanel());
        mainPanel.add(createTablePanel());
        
        add(mainPanel, BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel title = new JLabel("Trainer Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Manage gym trainers and staff");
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
    
    private JPanel createFormPanel() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        
        JLabel sectionTitle = new JLabel("Trainer Details");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Name
        card.add(createFieldLabel("Full Name *"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        nameField = createStyledTextField();
        card.add(nameField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Specialization
        card.add(createFieldLabel("Specialization *"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        specializationField = createStyledTextField();
        card.add(specializationField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Contact
        card.add(createFieldLabel("Contact Number *"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        contactField = createStyledTextField();
        card.add(contactField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Email
        card.add(createFieldLabel("Email Address"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        emailField = createStyledTextField();
        card.add(emailField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Salary
        card.add(createFieldLabel("Salary (₹) *"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        salaryField = createStyledTextField();
        card.add(salaryField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Status
        card.add(createFieldLabel("Status"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        statusCombo = createStyledComboBox(new String[]{"Active", "Inactive"});
        card.add(statusCombo);
        
        card.add(Box.createVerticalGlue());
        
        return card;
    }
    
    private JPanel createTablePanel() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        
        JLabel sectionTitle = new JLabel("All Trainers");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);
        
        // Table
        String[] columns = {"ID", "Name", "Specialization", "Contact", "Salary", "Members", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        trainersTable = new JTable(tableModel);
        trainersTable.setFont(new Font("Arial", Font.PLAIN, 13));
        trainersTable.setForeground(TEXT_PRIMARY);
        trainersTable.setBackground(BG_SECONDARY);
        trainersTable.setGridColor(BORDER);
        trainersTable.setRowHeight(40);
        trainersTable.setSelectionBackground(new Color(219, 234, 254));
        trainersTable.setSelectionForeground(TEXT_PRIMARY);
        trainersTable.setShowVerticalLines(true);
        trainersTable.setShowHorizontalLines(true);
        trainersTable.setIntercellSpacing(new Dimension(1, 1));
        
        // Table Header
        JTableHeader header = trainersTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setForeground(TEXT_SECONDARY);
        header.setBackground(BG_PRIMARY);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        
        // Status column renderer
        trainersTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    String status = (String) value;
                    if ("Active".equals(status)) {
                        c.setForeground(SUCCESS);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setBackground(getForeground());
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                    c.setBackground(BG_SECONDARY);
                }
                
                setHorizontalAlignment(CENTER);
                return c;
            }
        });
        
        trainersTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = trainersTable.getSelectedRow();
                if (selectedRow != -1) {
                    loadTrainerToForm(selectedRow);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(trainersTable);
        scrollPane.setBackground(BG_SECONDARY);
        scrollPane.getViewport().setBackground(BG_SECONDARY);
        scrollPane.setBorder(null);
        
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setOpaque(false);
        
        addBtn = createStyledButton("ADD TRAINER", SUCCESS, new Dimension(160, 48));
        addBtn.addActionListener(e -> addTrainer());
        
        updateBtn = createStyledButton("UPDATE", WARNING, new Dimension(140, 48));
        updateBtn.setEnabled(false);
        updateBtn.addActionListener(e -> updateTrainer());
        
        deleteBtn = createStyledButton("DELETE", ERROR, new Dimension(130, 48));
        deleteBtn.setEnabled(false);
        deleteBtn.addActionListener(e -> deleteTrainer());
        
        viewMembersBtn = createStyledButton("View Members", ACCENT, new Dimension(160, 48));
        viewMembersBtn.setEnabled(false);
        viewMembersBtn.addActionListener(e -> viewTrainerMembers());
        
        clearBtn = createStyledButton("CLEAR", new Color(156, 163, 175), new Dimension(130, 48));
        clearBtn.addActionListener(e -> clearForm());
        
        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(viewMembersBtn);
        panel.add(clearBtn);
        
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
    
    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(BG_SECONDARY);
        combo.setMaximumSize(new Dimension(500, 42));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        return combo;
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
    
    private void loadTrainers() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        tableModel.setRowCount(0);
        
        try {
            String query = "SELECT t.trainer_id, t.name, t.specialization, t.contact, t.salary, t.status, " +
                          "COUNT(m.member_id) as member_count " +
                          "FROM trainers t LEFT JOIN members m ON t.trainer_id = m.trainer_id " +
                          "GROUP BY t.trainer_id, t.name, t.specialization, t.contact, t.salary, t.status " +
                          "ORDER BY t.trainer_id";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("trainer_id"),
                    rs.getString("name"),
                    rs.getString("specialization"),
                    rs.getString("contact"),
                    String.format("₹%.2f", rs.getDouble("salary")),
                    rs.getInt("member_count"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadTrainerToForm(int row) {
        selectedTrainerId = (int) trainersTable.getValueAt(row, 0);
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "SELECT name, specialization, contact, email, salary, status FROM trainers WHERE trainer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedTrainerId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                specializationField.setText(rs.getString("specialization"));
                contactField.setText(rs.getString("contact"));
                emailField.setText(rs.getString("email"));
                salaryField.setText(String.valueOf(rs.getDouble("salary")));
                statusCombo.setSelectedItem(rs.getString("status"));
                
                addBtn.setEnabled(false);
                updateBtn.setEnabled(true);
                deleteBtn.setEnabled(true);
                viewMembersBtn.setEnabled(true);
            }
            
            rs.close();
            pstmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addTrainer() {
        if (!validateForm()) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "INSERT INTO trainers (name, specialization, contact, email, salary, status) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setString(2, specializationField.getText().trim());
            pstmt.setString(3, contactField.getText().trim());
            pstmt.setString(4, emailField.getText().trim());
            pstmt.setDouble(5, Double.parseDouble(salaryField.getText().trim()));
            pstmt.setString(6, (String) statusCombo.getSelectedItem());
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Trainer added successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTrainers();
            }
            
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error adding trainer: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTrainer() {
        if (selectedTrainerId == 0 || !validateForm()) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "UPDATE trainers SET name = ?, specialization = ?, contact = ?, email = ?, salary = ?, status = ? WHERE trainer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setString(2, specializationField.getText().trim());
            pstmt.setString(3, contactField.getText().trim());
            pstmt.setString(4, emailField.getText().trim());
            pstmt.setDouble(5, Double.parseDouble(salaryField.getText().trim()));
            pstmt.setString(6, (String) statusCombo.getSelectedItem());
            pstmt.setInt(7, selectedTrainerId);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Trainer updated successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTrainers();
            }
            
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error updating trainer: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteTrainer() {
        if (selectedTrainerId == 0) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this trainer?\nMembers assigned will have their trainer set to NULL.", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "DELETE FROM trainers WHERE trainer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedTrainerId);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Trainer deleted successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTrainers();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error deleting trainer: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewTrainerMembers() {
        if (selectedTrainerId == 0) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "SELECT name, contact FROM members WHERE trainer_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedTrainerId);
            
            ResultSet rs = pstmt.executeQuery();
            
            StringBuilder members = new StringBuilder("Assigned Members:\n\n");
            boolean hasMembers = false;
            
            while (rs.next()) {
                hasMembers = true;
                members.append(String.format("• %s (%s)\n", rs.getString("name"), rs.getString("contact")));
            }
            
            if (!hasMembers) {
                members.append("No members assigned to this trainer.");
            }
            
            rs.close();
            pstmt.close();
            
            JOptionPane.showMessageDialog(this, members.toString(), 
                "Trainer Members", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter trainer name!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        if (contactField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter contact number!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            double salary = Double.parseDouble(salaryField.getText().trim());
            if (salary < 0) {
                JOptionPane.showMessageDialog(this, "Salary cannot be negative!", 
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid salary!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        selectedTrainerId = 0;
        nameField.setText("");
        specializationField.setText("");
        contactField.setText("");
        emailField.setText("");
        salaryField.setText("");
        statusCombo.setSelectedIndex(0);
        addBtn.setEnabled(true);
        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        viewMembersBtn.setEnabled(false);
        trainersTable.clearSelection();
    }
}