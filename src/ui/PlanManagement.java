package ui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DBConnection;

/**
 * Plan Management - Minimal Professional Design
 */
public class PlanManagement extends JPanel {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color WARNING = new Color(245, 158, 11);
    private static final Color ERROR = new Color(239, 68, 68);
    
    private JTable plansTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, durationField, priceField;
    private JTextArea descriptionArea;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;
    
    private int selectedPlanId = 0;
    
    public PlanManagement() {
        initializeUI();
        loadPlans();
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
        
        JLabel title = new JLabel("Plan Management");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Create and manage membership plans");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(subtitle);
        
        panel.add(textPanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createFormPanel() {
        JPanel card = createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        
        JLabel sectionTitle = new JLabel("Plan Details");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        card.add(createFieldLabel("Plan Name"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        nameField = createStyledTextField();
        card.add(nameField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        card.add(createFieldLabel("Duration (Months)"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        durationField = createStyledTextField();
        card.add(durationField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        card.add(createFieldLabel("Price (Rs.)"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        priceField = createStyledTextField();
        card.add(priceField);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        
        card.add(createFieldLabel("Description"));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        descriptionArea.setForeground(TEXT_PRIMARY);
        descriptionArea.setBackground(BG_PRIMARY);
        descriptionArea.setCaretColor(TEXT_PRIMARY);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setMaximumSize(new Dimension(500, 100));
        scrollPane.setBorder(null);
        card.add(scrollPane);
        
        card.add(Box.createVerticalGlue());
        
        return card;
    }
    
    private JPanel createTablePanel() {
        JPanel card = createCard();
        card.setLayout(new BorderLayout(10, 10));
        
        JLabel sectionTitle = new JLabel("Available Plans");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(TEXT_PRIMARY);
        card.add(sectionTitle, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Plan Name", "Duration (M)", "Price (Rs.)", "Members"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        plansTable = new JTable(tableModel);
        plansTable.setFont(new Font("Arial", Font.PLAIN, 14));
        plansTable.setForeground(TEXT_PRIMARY);
        plansTable.setBackground(BG_SECONDARY);
        plansTable.setGridColor(BORDER);
        plansTable.setRowHeight(44);
        plansTable.setSelectionBackground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 50));
        plansTable.setSelectionForeground(TEXT_PRIMARY);
        plansTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        plansTable.getTableHeader().setForeground(TEXT_PRIMARY);
        plansTable.getTableHeader().setBackground(BG_PRIMARY);
        plansTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER));
        
        plansTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int selectedRow = plansTable.getSelectedRow();
                if (selectedRow != -1) {
                    loadPlanToForm(selectedRow);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(plansTable);
        scrollPane.setBackground(BG_PRIMARY);
        scrollPane.getViewport().setBackground(BG_SECONDARY);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        
        card.add(scrollPane, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        panel.setOpaque(false);
        
        addBtn = createStyledButton("Add Plan", SUCCESS, new Dimension(150, 44));
        addBtn.addActionListener(e -> addPlan());
        
        updateBtn = createStyledButton("Update", WARNING, new Dimension(150, 44));
        updateBtn.setEnabled(false);
        updateBtn.addActionListener(e -> updatePlan());
        
        deleteBtn = createStyledButton("Delete", ERROR, new Dimension(150, 44));
        deleteBtn.setEnabled(false);
        deleteBtn.addActionListener(e -> deletePlan());
        
        clearBtn = createStyledButton("Clear", new Color(156, 163, 175), new Dimension(150, 44));
        clearBtn.addActionListener(e -> clearForm());
        
        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(clearBtn);
        
        return panel;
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
        field.setBackground(BG_PRIMARY);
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
        button.setFont(new Font("Arial", Font.BOLD, 14));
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
    
    private JPanel createCard() {
        JPanel card = new JPanel();
        card.setBackground(BG_SECONDARY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        return card;
    }
    
    private void loadPlans() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        tableModel.setRowCount(0);
        
        try {
            String query = "SELECT p.plan_id, p.plan_name, p.duration_months, p.price, " +
                          "COUNT(m.member_id) as member_count " +
                          "FROM plans p LEFT JOIN members m ON p.plan_id = m.plan_id " +
                          "GROUP BY p.plan_id, p.plan_name, p.duration_months, p.price " +
                          "ORDER BY p.plan_id";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("plan_id"),
                    rs.getString("plan_name"),
                    rs.getInt("duration_months"),
                    String.format("%.2f", rs.getDouble("price")),
                    rs.getInt("member_count")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading plans: " + e.getMessage(), 
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadPlanToForm(int row) {
        selectedPlanId = (int) plansTable.getValueAt(row, 0);
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "SELECT plan_name, duration_months, price, description FROM plans WHERE plan_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedPlanId);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("plan_name"));
                durationField.setText(String.valueOf(rs.getInt("duration_months")));
                priceField.setText(String.valueOf(rs.getDouble("price")));
                descriptionArea.setText(rs.getString("description"));
                
                addBtn.setEnabled(false);
                updateBtn.setEnabled(true);
                deleteBtn.setEnabled(true);
            }
            
            rs.close();
            pstmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addPlan() {
        if (!validateForm()) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "INSERT INTO plans (plan_name, duration_months, price, description) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setInt(2, Integer.parseInt(durationField.getText().trim()));
            pstmt.setDouble(3, Double.parseDouble(priceField.getText().trim()));
            pstmt.setString(4, descriptionArea.getText().trim());
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Plan added successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadPlans();
            }
            
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error adding plan: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updatePlan() {
        if (selectedPlanId == 0 || !validateForm()) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "UPDATE plans SET plan_name = ?, duration_months = ?, price = ?, description = ? WHERE plan_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setInt(2, Integer.parseInt(durationField.getText().trim()));
            pstmt.setDouble(3, Double.parseDouble(priceField.getText().trim()));
            pstmt.setString(4, descriptionArea.getText().trim());
            pstmt.setInt(5, selectedPlanId);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Plan updated successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadPlans();
            }
            
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error updating plan: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deletePlan() {
        if (selectedPlanId == 0) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this plan?\nMembers with this plan will have their plan set to NULL.", 
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            String query = "DELETE FROM plans WHERE plan_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, selectedPlanId);
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Plan deleted successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadPlans();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            JOptionPane.showMessageDialog(this, "Error deleting plan: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateForm() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter plan name!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            int duration = Integer.parseInt(durationField.getText().trim());
            if (duration <= 0) {
                JOptionPane.showMessageDialog(this, "Duration must be greater than 0!", 
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid duration (number)!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than 0!", 
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid price (number)!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    private void clearForm() {
        selectedPlanId = 0;
        nameField.setText("");
        durationField.setText("");
        priceField.setText("");
        descriptionArea.setText("");
        addBtn.setEnabled(true);
        updateBtn.setEnabled(false);
        deleteBtn.setEnabled(false);
        plansTable.clearSelection();
    }
}