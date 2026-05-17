package com.Resturant.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Configuration Class
 * Manages database connection settings and connection pooling
 */
public class DbConfig {
    
    // Database connection constants
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";  // Change this to your MySQL password if set
    
    private static DbConfig instance;
    private Connection connection;
    
    /**
     * Private constructor for Singleton pattern
     * Loads JDBC driver
     */
    private DbConfig() {
        try {
            Class.forName(DRIVER);
            System.out.println("Database driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Database Driver not found! Please add MySQL Connector JAR file.");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get singleton instance of DbConfig
     * @return DbConfig instance
     */
    public static synchronized DbConfig getInstance() {
        if (instance == null) {
            instance = new DbConfig();
        }
        return instance;
    }
    
    /**
     * Get database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("Database connection established successfully");
            }
            return connection;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Close database connection
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful
     */
    public boolean testConnection() {
        try {
            getConnection();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Get database URL (for debugging)
     * @return database URL
     */
    public String getDatabaseUrl() {
        return URL;
    }
    
    /**
     * Get database username
     * @return database username
     */
    public String getUsername() {
        return USERNAME;
    }
}