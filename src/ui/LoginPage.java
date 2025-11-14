package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import database.DBConnection;

/**
 * Minimal Modern Login Page - Clean Professional Design
 */
public class LoginPage extends JFrame {
    
    // Minimal Color Palette
    private static final Color BG_PRIMARY = new Color(250, 251, 252);
    private static final Color BG_SECONDARY = new Color(255, 255, 255);
    private static final Color ACCENT = new Color(37, 99, 235);
    private static final Color ACCENT_HOVER = new Color(29, 78, 216);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color ERROR = new Color(239, 68, 68);
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel errorLabel;
    
    public LoginPage() {
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Gym Management System - Login");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));
        
        // Left Panel - Branding
        JPanel leftPanel = createBrandingPanel();
        add(leftPanel);
        
        // Right Panel - Login Form
        JPanel rightPanel = createLoginPanel();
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
                    0, 0, ACCENT,
                    getWidth(), getHeight(), new Color(79, 70, 229)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        
        JLabel logo = new JLabel("GYM");
        logo.setFont(new Font("Arial", Font.BOLD, 72));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 20));
        subtitle.setForeground(new Color(255, 255, 255, 200));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel tagline = new JLabel("Professional Fitness Management");
        tagline.setFont(new Font("Arial", Font.PLAIN, 16));
        tagline.setForeground(new Color(255, 255, 255, 150));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        content.add(logo);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(subtitle);
        content.add(Box.createRigidArea(new Dimension(0, 30)));
        content.add(tagline);
        
        panel.add(content, gbc);
        
        return panel;
    }
    
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_PRIMARY);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 0);
        
        JPanel formContainer = new JPanel();
        formContainer.setBackground(BG_SECONDARY);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBorder(BorderFactory.createEmptyBorder(60, 60, 60, 60));
        formContainer.setMaximumSize(new Dimension(400, 600));
        
        // Header
        JLabel title = new JLabel("Sign In");
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Welcome back to your dashboard");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        formContainer.add(title);
        formContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        formContainer.add(subtitle);
        formContainer.add(Box.createRigidArea(new Dimension(0, 40)));
        
        // Username Field
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        userLabel.setForeground(TEXT_PRIMARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        usernameField = createStyledTextField();
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        formContainer.add(userLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        formContainer.add(usernameField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Password Field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passLabel.setForeground(TEXT_PRIMARY);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        passwordField = createStyledPasswordField();
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        formContainer.add(passLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        formContainer.add(passwordField);
        formContainer.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Error Label
        errorLabel = new JLabel("");
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        errorLabel.setForeground(ERROR);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setVisible(false);
        formContainer.add(errorLabel);
        formContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Login Button
        loginButton = createStyledButton("Sign In", ACCENT);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());
        formContainer.add(loginButton);
        
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Divider
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(BORDER);
        formContainer.add(separator);
        
        formContainer.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Register Link
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        registerPanel.setOpaque(false);
        registerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel registerText = new JLabel("Don't have an account? ");
        registerText.setFont(new Font("Arial", Font.PLAIN, 14));
        registerText.setForeground(TEXT_SECONDARY);
        
        JLabel registerLink = new JLabel("Create Account");
        registerLink.setFont(new Font("Arial", Font.BOLD, 14));
        registerLink.setForeground(ACCENT);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                openRegistrationPage();
            }
            public void mouseEntered(MouseEvent e) {
                registerLink.setForeground(ACCENT_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                registerLink.setForeground(ACCENT);
            }
        });
        
        registerPanel.add(registerText);
        registerPanel.add(registerLink);
        formContainer.add(registerPanel);
        
        // Enter key support
        KeyAdapter enterListener = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        usernameField.addKeyListener(enterListener);
        passwordField.addKeyListener(enterListener);
        
        panel.add(formContainer, gbc);
        
        return panel;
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
                button.setBackground(ACCENT_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }
        
        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return authenticateUser(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        dispose();
                        new Dashboard();
                    } else {
                        showError("Invalid username or password");
                        loginButton.setEnabled(true);
                        loginButton.setText("Sign In");
                    }
                } catch (Exception e) {
                    showError("Authentication error occurred");
                    loginButton.setEnabled(true);
                    loginButton.setText("Sign In");
                }
            }
        };
        worker.execute();
    }
    
    private boolean authenticateUser(String username, String password) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        
        try {
            String query = "SELECT * FROM admin WHERE username = ? AND password = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            ResultSet rs = pstmt.executeQuery();
            boolean authenticated = rs.next();
            
            rs.close();
            pstmt.close();
            
            return authenticated;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
    
    private void openRegistrationPage() {
        dispose();
        new RegistrationPage();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new LoginPage());
    }
}