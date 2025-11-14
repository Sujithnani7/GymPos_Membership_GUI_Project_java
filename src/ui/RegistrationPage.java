package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import database.DBConnection;

/**
 * Minimal Registration Page - Clean Professional Design
 */
public class RegistrationPage extends JFrame {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color ACCENT_HOVER = new Color(29, 78, 216);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color ERROR = new Color(239, 68, 68);
    private static final Color SUCCESS = new Color(16, 185, 129);
    
    private JTextField usernameField, emailField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton registerButton;
    private JLabel errorLabel;
    private JProgressBar strengthBar;
    private JLabel strengthLabel;
    
    public RegistrationPage() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Gym Management System - Create Account");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        
        JPanel leftPanel = createBrandingPanel();
        add(leftPanel);
        
        JPanel rightPanel = createRegistrationPanel();
        add(rightPanel);
        
        setVisible(true);
    }
    
    private JPanel createBrandingPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(16, 185, 129),
                    getWidth(), getHeight(), new Color(5, 150, 105)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        panel.setLayout(new GridBagLayout());
        
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        
        JLabel title = new JLabel("Join Us");
        title.setFont(new Font("Arial", Font.BOLD, 72));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Create your admin account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 20));
        subtitle.setForeground(new Color(255, 255, 255, 200));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        content.add(title);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(subtitle);
        
        panel.add(content);
        
        return panel;
    }
    
    private JPanel createRegistrationPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PRIMARY);
        
        JPanel formContainer = new JPanel();
        formContainer.setBackground(BG_SECONDARY);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBorder(BorderFactory.createEmptyBorder(60, 60, 60, 60));
        formContainer.setMaximumSize(new Dimension(400, 700));
        
        // Header
        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Start managing your gym today");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        formContainer.add(title);
        formContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        formContainer.add(subtitle);
        formContainer.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Username
        addFormField(formContainer, "Username", usernameField = createStyledTextField());
        
        // Email
        addFormField(formContainer, "Email Address", emailField = createStyledTextField());
        
        // Password
        addFormField(formContainer, "Password", passwordField = createStyledPasswordField());
        
        // Strength indicator
        JPanel strengthPanel = new JPanel(new BorderLayout(8, 0));
        strengthPanel.setOpaque(false);
        strengthPanel.setMaximumSize(new Dimension(350, 20));
        strengthPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        strengthBar = new JProgressBar(0, 100);
        strengthBar.setValue(0);
        strengthBar.setStringPainted(false);
        strengthBar.setPreferredSize(new Dimension(280, 6));
        strengthBar.setBackground(BORDER);
        strengthBar.setForeground(ERROR);
        strengthBar.setBorderPainted(false);
        
        strengthLabel = new JLabel("Weak");
        strengthLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        strengthLabel.setForeground(TEXT_SECONDARY);
        
        strengthPanel.add(strengthBar, BorderLayout.CENTER);
        strengthPanel.add(strengthLabel, BorderLayout.EAST);
        
        formContainer.add(strengthPanel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Confirm Password
        addFormField(formContainer, "Confirm Password", confirmPasswordField = createStyledPasswordField());
        
        // Error Label
        errorLabel = new JLabel("");
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        errorLabel.setForeground(ERROR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setVisible(false);
        formContainer.add(errorLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Register Button
        registerButton = createStyledButton("Create Account", SUCCESS);
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.addActionListener(e -> handleRegistration());
        formContainer.add(registerButton);
        
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Back to Login
        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        loginPanel.setOpaque(false);
        loginPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel loginText = new JLabel("Already have an account? ");
        loginText.setFont(new Font("Arial", Font.PLAIN, 14));
        loginText.setForeground(TEXT_SECONDARY);
        
        JLabel loginLink = new JLabel("Sign In");
        loginLink.setFont(new Font("Arial", Font.BOLD, 14));
        loginLink.setForeground(ACCENT);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openLoginPage();
            }
        });
        
        loginPanel.add(loginText);
        loginPanel.add(loginLink);
        formContainer.add(loginPanel);
        
        // Password strength listener
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                updatePasswordStrength();
            }
        });
        
        panel.add(formContainer);
        
        return panel;
    }
    
    private void addFormField(JPanel container, String label, JComponent field) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        fieldLabel.setForeground(TEXT_PRIMARY);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        container.add(fieldLabel);
        container.add(Box.createRigidArea(new Dimension(0, 8)));
        container.add(field);
        container.add(Box.createRigidArea(new Dimension(0, 20)));
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        field.setPreferredSize(new Dimension(350, 48));
        field.setMaximumSize(new Dimension(350, 48));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 2),
                    BorderFactory.createEmptyBorder(11, 15, 11, 15)
                ));
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(12, 16, 12, 16)
                ));
            }
        });
        
        return field;
    }
    
    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        field.setPreferredSize(new Dimension(350, 48));
        field.setMaximumSize(new Dimension(350, 48));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 2),
                    BorderFactory.createEmptyBorder(11, 15, 11, 15)
                ));
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(12, 16, 12, 16)
                ));
            }
        });
        
        return field;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setPreferredSize(new Dimension(350, 48));
        button.setMaximumSize(new Dimension(350, 48));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(5, 150, 105));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void updatePasswordStrength() {
        String password = new String(passwordField.getPassword());
        int strength = calculateStrength(password);
        
        strengthBar.setValue(strength);
        
        if (strength < 30) {
            strengthBar.setForeground(ERROR);
            strengthLabel.setText("Weak");
        } else if (strength < 70) {
            strengthBar.setForeground(new Color(251, 191, 36));
            strengthLabel.setText("Medium");
        } else {
            strengthBar.setForeground(SUCCESS);
            strengthLabel.setText("Strong");
        }
    }
    
    private int calculateStrength(String password) {
        if (password.isEmpty()) return 0;
        
        int strength = 0;
        if (password.length() >= 8) strength += 25;
        if (password.length() >= 12) strength += 15;
        if (password.matches(".*[A-Z].*")) strength += 15;
        if (password.matches(".*[a-z].*")) strength += 15;
        if (password.matches(".*[0-9].*")) strength += 15;
        if (password.matches(".*[!@#$%^&*].*")) strength += 15;
        
        return Math.min(100, strength);
    }
    
    private void handleRegistration() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirm = new String(confirmPasswordField.getPassword()).trim();
        
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showError("Please fill in all fields");
            return;
        }
        
        if (username.length() < 4) {
            showError("Username must be at least 4 characters");
            return;
        }
        
        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return;
        }
        
        if (!password.equals(confirm)) {
            showError("Passwords do not match");
            return;
        }
        
        registerButton.setEnabled(false);
        registerButton.setText("Creating account...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return registerUser(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(RegistrationPage.this,
                            "Account created successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        openLoginPage();
                    } else {
                        showError("Username already exists");
                        registerButton.setEnabled(true);
                        registerButton.setText("Create Account");
                    }
                } catch (Exception e) {
                    showError("Registration error occurred");
                    registerButton.setEnabled(true);
                    registerButton.setText("Create Account");
                }
            }
        };
        worker.execute();
    }
    
    private boolean registerUser(String username, String password) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        
        try {
            String checkQuery = "SELECT COUNT(*) FROM admin WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                rs.close();
                checkStmt.close();
                return false;
            }
            rs.close();
            checkStmt.close();
            
            String insertQuery = "INSERT INTO admin (username, password) VALUES (?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            
            int result = insertStmt.executeUpdate();
            insertStmt.close();
            
            DBConnection.commit();
            
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.rollback();
            return false;
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
    
    private void openLoginPage() {
        dispose();
        new LoginPage();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new RegistrationPage());
    }
}