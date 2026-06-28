package com.toko.tokoroti;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) untuk operasi CRUD pada tabel tb_produksi
 */
public class ProduksiDAO {
    
    private Connection connection;
    
    /**
     * Constructor - inisialisasi koneksi database
     */
    public ProduksiDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * CREATE - Insert data produksi baru
     */
    public boolean create(Produksi produksi) {
        String sql = "INSERT INTO tb_produksi (kode, nama, jumlah, tanggal) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, produksi.getKode());
            stmt.setString(2, produksi.getNama());
            stmt.setInt(3, produksi.getJumlah());
            stmt.setDate(4, Date.valueOf(produksi.getTanggal()));
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Data produksi berhasil ditambahkan");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saat menambah data: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * READ - Get semua data produksi
     */
    public List<Produksi> readAll() {
        List<Produksi> produksiList = new ArrayList<>();
        String sql = "SELECT * FROM tb_produksi ORDER BY id DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String kode = rs.getString("kode");
                String nama = rs.getString("nama");
                int jumlah = rs.getInt("jumlah");
                LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
                
                Produksi produksi = new Produksi(id, kode, nama, jumlah, tanggal);
                produksiList.add(produksi);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saat membaca data: " + e.getMessage());
            e.printStackTrace();
        }
        return produksiList;
    }
    
    /**
     * READ - Get data produksi by ID
     */
    public Produksi readById(int id) {
        String sql = "SELECT * FROM tb_produksi WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String kode = rs.getString("kode");
                String nama = rs.getString("nama");
                int jumlah = rs.getInt("jumlah");
                LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
                
                return new Produksi(id, kode, nama, jumlah, tanggal);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saat membaca data by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * UPDATE - Update data produksi
     */
    public boolean update(Produksi produksi) {
        String sql = "UPDATE tb_produksi SET kode = ?, nama = ?, jumlah = ?, tanggal = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, produksi.getKode());
            stmt.setString(2, produksi.getNama());
            stmt.setInt(3, produksi.getJumlah());
            stmt.setDate(4, Date.valueOf(produksi.getTanggal()));
            stmt.setInt(5, produksi.getId());
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Data produksi berhasil diupdate");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saat update data: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * DELETE - Hapus data produksi by ID
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM tb_produksi WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Data produksi berhasil dihapus");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saat delete data: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * SEARCH - Cari data berdasarkan kode atau nama
     */
    public List<Produksi> search(String keyword) {
        List<Produksi> produksiList = new ArrayList<>();
        String sql = "SELECT * FROM tb_produksi WHERE kode LIKE ? OR nama LIKE ? ORDER BY id DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String searchKeyword = "%" + keyword + "%";
            stmt.setString(1, searchKeyword);
            stmt.setString(2, searchKeyword);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String kode = rs.getString("kode");
                String nama = rs.getString("nama");
                int jumlah = rs.getInt("jumlah");
                LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
                
                Produksi produksi = new Produksi(id, kode, nama, jumlah, tanggal);
                produksiList.add(produksi);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error saat search: " + e.getMessage());
            e.printStackTrace();
        }
        return produksiList;
    }
    
    /**
     * Check apakah kode produksi sudah ada (untuk validasi)
     */
    public boolean isKodeExists(String kode, int excludeId) {
        String sql = "SELECT COUNT(*) FROM tb_produksi WHERE kode = ? AND id != ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, kode);
            stmt.setInt(2, excludeId);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking kode: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}