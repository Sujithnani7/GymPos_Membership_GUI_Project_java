package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import database.DBConnection;

/**
 * Member Registration - Minimal Professional Design
 */
public class MemberRegistration extends JPanel {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color SUCCESS = new Color(16, 185, 129);
    private static final Color ERROR = new Color(239, 68, 68);
    
    private JTextField nameField, ageField, contactField, emailField, addressField;
    private JComboBox<String> genderCombo, planCombo, trainerCombo;
    private JLabel photoLabel, expiryLabel;
    private JButton uploadPhotoBtn, saveBtn, clearBtn;
    private String selectedPhotoPath = null;
    private Map<String, Integer> planMap = new HashMap<>();
    private Map<String, Integer> trainerMap = new HashMap<>();
    private Map<Integer, Integer> planDurationMap = new HashMap<>();
    
    public MemberRegistration() {
        initializeUI();
        loadPlans();
        loadTrainers();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BG_PRIMARY);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        
        add(createHeader(), BorderLayout.NORTH);
        
        JScrollPane scrollPane = new JScrollPane(createFormPanel());
        scrollPane.setBackground(BG_PRIMARY);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
        
        add(createButtonPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JLabel title = new JLabel("New Member Registration");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        
        JLabel subtitle = new JLabel("Add new member to the system");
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
        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        JPanel card = createCard();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 10, 20);
        
        // Photo section
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 8;
        gbc.weightx = 0.3;
        card.add(createPhotoPanel(), gbc);
        
        // Form fields
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 1;
        gbc.weightx = 0.7;
        
        card.add(createFieldLabel("Full Name"), gbc);
        gbc.gridy++;
        nameField = createStyledTextField();
        card.add(nameField, gbc);
        
        gbc.gridy++;
        JPanel genderAgePanel = new JPanel(new GridLayout(1, 2, 20, 0));
        genderAgePanel.setOpaque(false);
        
        JPanel genderPanel = new JPanel();
        genderPanel.setOpaque(false);
        genderPanel.setLayout(new BoxLayout(genderPanel, BoxLayout.Y_AXIS));
        genderPanel.add(createFieldLabel("Gender"));
        genderCombo = createStyledComboBox(new String[]{"Male", "Female", "Other"});
        genderPanel.add(genderCombo);
        
        JPanel agePanel = new JPanel();
        agePanel.setOpaque(false);
        agePanel.setLayout(new BoxLayout(agePanel, BoxLayout.Y_AXIS));
        agePanel.add(createFieldLabel("Age"));
        ageField = createStyledTextField();
        agePanel.add(ageField);
        
        genderAgePanel.add(genderPanel);
        genderAgePanel.add(agePanel);
        card.add(genderAgePanel, gbc);
        
        gbc.gridy++;
        card.add(createFieldLabel("Contact Number"), gbc);
        gbc.gridy++;
        contactField = createStyledTextField();
        card.add(contactField, gbc);
        
        gbc.gridy++;
        card.add(createFieldLabel("Email Address"), gbc);
        gbc.gridy++;
        emailField = createStyledTextField();
        card.add(emailField, gbc);
        
        gbc.gridy++;
        card.add(createFieldLabel("Address"), gbc);
        gbc.gridy++;
        addressField = createStyledTextField();
        card.add(addressField, gbc);
        
        gbc.gridy++;
        card.add(createFieldLabel("Membership Plan"), gbc);
        gbc.gridy++;
        planCombo = createStyledComboBox(new String[]{"Loading..."});
        planCombo.addActionListener(e -> calculateExpiryDate());
        card.add(planCombo, gbc);
        
        gbc.gridy++;
        expiryLabel = new JLabel("Expiry Date: Not calculated");
        expiryLabel.setFont(new Font("Arial", Font.BOLD, 13));
        expiryLabel.setForeground(SUCCESS);
        card.add(expiryLabel, gbc);
        
        gbc.gridy++;
        card.add(createFieldLabel("Assign Trainer (Optional)"), gbc);
        gbc.gridy++;
        trainerCombo = createStyledComboBox(new String[]{"No Trainer"});
        card.add(trainerCombo, gbc);
        
        mainPanel.add(card);
        return mainPanel;
    }
    
    private JPanel createPhotoPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        photoLabel = new JLabel("No Photo");
        photoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        photoLabel.setForeground(TEXT_SECONDARY);
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setVerticalAlignment(SwingConstants.CENTER);
        photoLabel.setPreferredSize(new Dimension(200, 200));
        photoLabel.setBorder(BorderFactory.createLineBorder(BORDER, 2));
        photoLabel.setOpaque(true);
        photoLabel.setBackground(BG_PRIMARY);
        photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        panel.add(photoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        uploadPhotoBtn = createStyledButton("Upload Photo", ACCENT, new Dimension(180, 40));
        uploadPhotoBtn.addActionListener(e -> uploadPhoto());
        uploadPhotoBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(uploadPhotoBtn);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panel.setOpaque(false);
        
        saveBtn = createStyledButton("Save Member", SUCCESS, new Dimension(200, 48));
        saveBtn.addActionListener(e -> saveMember());
        
        clearBtn = createStyledButton("Clear Form", new Color(156, 163, 175), new Dimension(200, 48));
        clearBtn.addActionListener(e -> clearForm());
        
        panel.add(saveBtn);
        panel.add(clearBtn);
        
        return panel;
    }
    
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(TEXT_SECONDARY);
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
        field.setPreferredSize(new Dimension(400, 42));
        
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
        combo.setBackground(BG_PRIMARY);
        combo.setPreferredSize(new Dimension(400, 42));
        return combo;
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
                button.setBackground(bgColor.darker());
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
    
    private void uploadPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "gif"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedPhotoPath = selectedFile.getAbsolutePath();
            
            ImageIcon icon = new ImageIcon(selectedPhotoPath);
            Image image = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            photoLabel.setIcon(new ImageIcon(image));
            photoLabel.setText("");
        }
    }
    
    private void loadPlans() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT plan_id, plan_name, duration_months FROM plans");
            
            planCombo.removeAllItems();
            planCombo.addItem("-- Select Plan --");
            
            while (rs.next()) {
                int planId = rs.getInt("plan_id");
                String planName = rs.getString("plan_name");
                int duration = rs.getInt("duration_months");
                
                planMap.put(planName, planId);
                planDurationMap.put(planId, duration);
                planCombo.addItem(planName);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadTrainers() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return;
        
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT trainer_id, name FROM trainers WHERE status = 'Active'");
            
            trainerCombo.removeAllItems();
            trainerCombo.addItem("-- No Trainer --");
            trainerMap.put("-- No Trainer --", 0);
            
            while (rs.next()) {
                int trainerId = rs.getInt("trainer_id");
                String trainerName = rs.getString("name");
                
                trainerMap.put(trainerName, trainerId);
                trainerCombo.addItem(trainerName);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void calculateExpiryDate() {
        String selectedPlan = (String) planCombo.getSelectedItem();
        if (selectedPlan == null || selectedPlan.equals("-- Select Plan --")) {
            expiryLabel.setText("Expiry Date: Not calculated");
            return;
        }
        
        Integer planId = planMap.get(selectedPlan);
        if (planId == null) return;
        
        Integer duration = planDurationMap.get(planId);
        if (duration == null) return;
        
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, duration);
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
        expiryLabel.setText("Expiry Date: " + sdf.format(cal.getTime()));
    }
    
    private void saveMember() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter member name!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (contactField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter contact number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String selectedPlan = (String) planCombo.getSelectedItem();
        if (selectedPlan == null || selectedPlan.equals("-- Select Plan --")) {
            JOptionPane.showMessageDialog(this, "Please select a membership plan!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        saveBtn.setEnabled(false);
        saveBtn.setText("Saving...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return insertMember();
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(MemberRegistration.this, 
                            "Member registered successfully!", 
                            "Success", 
                            JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(MemberRegistration.this, 
                            "Failed to register member!", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MemberRegistration.this, 
                        "Error: " + e.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                } finally {
                    saveBtn.setEnabled(true);
                    saveBtn.setText("Save Member");
                }
            }
        };
        worker.execute();
    }
    
    private boolean insertMember() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        
        try {
            String query = "INSERT INTO members (name, gender, age, contact, email, address, photo_path, " +
                          "plan_id, trainer_id, join_date, expiry_date, status) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, SYSDATE, ?, 'Active')";
            
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, nameField.getText().trim());
            pstmt.setString(2, (String) genderCombo.getSelectedItem());
            pstmt.setInt(3, ageField.getText().isEmpty() ? 0 : Integer.parseInt(ageField.getText()));
            pstmt.setString(4, contactField.getText().trim());
            pstmt.setString(5, emailField.getText().trim());
            pstmt.setString(6, addressField.getText().trim());
            pstmt.setString(7, selectedPhotoPath);
            
            Integer planId = planMap.get((String) planCombo.getSelectedItem());
            pstmt.setInt(8, planId);
            
            String selectedTrainer = (String) trainerCombo.getSelectedItem();
            Integer trainerId = trainerMap.get(selectedTrainer);
            if (trainerId == 0) {
                pstmt.setNull(9, Types.INTEGER);
            } else {
                pstmt.setInt(9, trainerId);
            }
            
            Integer duration = planDurationMap.get(planId);
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, duration);
            pstmt.setDate(10, new java.sql.Date(cal.getTimeInMillis()));
            
            int result = pstmt.executeUpdate();
            pstmt.close();
            
            DBConnection.commit();
            
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            return false;
        }
    }
    
    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        contactField.setText("");
        emailField.setText("");
        addressField.setText("");
        genderCombo.setSelectedIndex(0);
        planCombo.setSelectedIndex(0);
        trainerCombo.setSelectedIndex(0);
        photoLabel.setIcon(null);
        photoLabel.setText("No Photo");
        selectedPhotoPath = null;
        expiryLabel.setText("Expiry Date: Not calculated");
    }
}