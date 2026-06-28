package com.toko.tokoroti;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class untuk mengelola koneksi database MySQL
 * Menggunakan Singleton pattern untuk single instance
 */
public class DatabaseConnection {
    
    // Database configuration
    private static final String DB_URL = "jdbc:mysql://localhost:3307/tokoroti";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root123";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;
    
    /**
     * Private constructor (Singleton pattern)
     */
    private DatabaseConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName(DB_DRIVER);
            System.out.println("✅ MySQL Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL Driver not found!");
            e.printStackTrace();
        }
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Get database connection
     */
    public Connection getConnection() {
        try {
            // Jika connection null atau closed, buat connection baru
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✅ Database connected successfully");
            }
            return connection;
        } catch (SQLException e) {
            System.err.println("❌ Failed to connect to database!");
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Close database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing connection!");
            e.printStackTrace();
        }
    }
    
    /**
     * Test connection
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Connection test successful");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Connection test failed!");
            e.printStackTrace();
        }
        return false;
    }

public String getUrl() {
    return DB_URL;
}

public String getUsername() {
    return DB_USER;
}

public boolean testConnectionWith(String url, String user, String pass) {
    try {
        Class.forName(DB_DRIVER);
        Connection conn = DriverManager.getConnection(url, user, pass);
        conn.close();
        return true;
    } catch (Exception e) {
        return false;
    }
}

public void updateConfig(String url, String user, String pass) {
    try {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
        Class.forName(DB_DRIVER);
        connection = DriverManager.getConnection(url, user, pass);
    } catch (Exception e) {
        System.err.println("Error update config: " + e.getMessage());
    }
}
}