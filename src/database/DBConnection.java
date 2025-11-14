package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Oracle Database Connection Manager for Gym POS System
 * Singleton pattern for efficient connection management
 */
public class DBConnection {
    
    // Oracle Database credentials - UPDATE THESE BASED ON YOUR SETUP
    private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:xe"; // XE = Express Edition
    private static final String DB_USER = "GYM_Workspace"; // or your Oracle username
    private static final String DB_PASSWORD = "12345"; // Change to your Oracle password
    
    private static Connection connection = null;
    
    // Private constructor to prevent instantiation
    private DBConnection() {}
    
    /**
     * Get database connection (Singleton)
     * @return Connection object
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load Oracle JDBC Driver
                Class.forName("oracle.jdbc.driver.OracleDriver");
                
                // Establish connection
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                
                // Disable auto-commit for better transaction control
                connection.setAutoCommit(false);
                
                System.out.println("✅ Oracle Database connected successfully!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println(" Oracle JDBC Driver not found!");
            System.err.println(" Download ojdbc8.jar from Oracle website and add to classpath");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println(" Oracle Database connection failed!");
            System.err.println(" Check: URL format, username, password, and Oracle service status");
            e.printStackTrace();
        }
        return connection;
    }
    
    /**
     * Commit current transaction
     */
    public static void commit() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.commit();
                System.out.println(" Transaction committed successfully");
            }
        } catch (SQLException e) {
            System.err.println(" Error committing transaction!");
            e.printStackTrace();
        }
    }
    
    /**
     * Rollback current transaction
     */
    public static void rollback() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.rollback();
                System.out.println(" Transaction rolled back");
            }
        } catch (SQLException e) {
            System.err.println(" Error rolling back transaction!");
            e.printStackTrace();
        }
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println(" Oracle Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println(" Error closing connection!");
            e.printStackTrace();
        }
    }
    
    /**
     * Test database connection
     */
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println(" Oracle Connection test successful!");
            System.out.println(" Database: " + DB_URL);
            System.out.println(" User: " + DB_USER);
            DBConnection.closeConnection();
        } else {
            System.out.println(" Oracle Connection test failed!");
        }
    }
}