package com.toko.tokoroti;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class TestConnection {
    
    private static final String DB_URL = "jdbc:mysql://localhost:3307/tokoroti";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root123";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("TEST KONEKSI DATABASE MYSQL");
        System.out.println("============================================================");
        System.out.println();
        
        testConnection();
    }
    
    public static void testConnection() {
        Connection conn = null;
        
        try {
            System.out.println("1. Loading MySQL JDBC Driver...");
            Class.forName(DB_DRIVER);
            System.out.println("   ✅ Driver loaded successfully!");
            System.out.println();
            
            System.out.println("2. Connecting to database...");
            System.out.println("   URL: " + DB_URL);
            System.out.println("   User: " + DB_USER);
            
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("   ✅ Connection established!");
            System.out.println();
            
            System.out.println("3. Executing test query...");
            String query = "SELECT * FROM tb_produksi";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            
            System.out.println("   ✅ Query executed successfully!");
            System.out.println();
            
            System.out.println("4. Data from tb_produksi:");
            System.out.println("   " + "------------------------------------------------------------");
            System.out.printf("   %-4s | %-10s | %-20s | %-8s | %s%n", 
                              "ID", "KODE", "NAMA", "JUMLAH", "TANGGAL");
            System.out.println("   " + "------------------------------------------------------------");
            
            int rowCount = 0;
            while (rs.next()) {
                int id = rs.getInt("id");
                String kode = rs.getString("kode");
                String nama = rs.getString("nama");
                int jumlah = rs.getInt("jumlah");
                String tanggal = rs.getString("tanggal");
                
                System.out.printf("   %-4d | %-10s | %-20s | %-8d | %s%n", 
                                  id, kode, nama, jumlah, tanggal);
                rowCount++;
            }
            System.out.println("   " + "------------------------------------------------------------");
            System.out.println("   Total rows: " + rowCount);
            System.out.println();
            
            System.out.println("============================================================");
            System.out.println("✅ KONEKSI BERHASIL!");
            System.out.println("============================================================");
            System.out.println();
            System.out.println("Database Information:");
            System.out.println("  • Database Name: tokoroti");
            System.out.println("  • Host: localhost:3307");
            System.out.println("  • Table: tb_produksi");
            System.out.println("  • Row Count: " + rowCount);
            System.out.println();
            System.out.println("✅ Siap untuk membuat aplikasi Java Swing CRUD!");
            System.out.println();
            
            rs.close();
            stmt.close();
            
        } catch (ClassNotFoundException e) {
            System.out.println();
            System.out.println("❌ ERROR: MySQL JDBC Driver tidak ditemukan!");
            System.out.println("Solusi: Pastikan mysql-connector-java sudah di-add ke Libraries");
            System.out.println();
            e.printStackTrace();
            
        } catch (SQLException e) {
            System.out.println();
            System.out.println("❌ ERROR: Koneksi database gagal!");
            System.out.println("Kemungkinan: MySQL tidak running, password salah, atau port salah");
            System.out.println();
            e.printStackTrace();
            
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                    System.out.println("Connection closed.");
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}