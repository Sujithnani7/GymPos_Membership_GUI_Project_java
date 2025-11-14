package ui;

import javax.swing.*;

/**
 * Main Application Entry Point
 * Gym POS & Membership Management System
 * 
 * @author Your Name
 * @version 1.0
 */
public class Main {
    
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Launch Login Page
        SwingUtilities.invokeLater(() -> {
            new LoginPage();
        });
    }
}