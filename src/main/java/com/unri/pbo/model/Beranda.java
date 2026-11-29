/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.unri.pbo.model;
import com.unri.pbo.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
/**
 *
 * @author Strgirlezz
 */
public class Beranda {
    
    // Hitung total seluruh jenis produk
    public int getTotalProduk() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produk";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // Hitung total nominal penjualan (Rp)
    public double getTotalPenjualan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM penjualan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        }
        return 0;
    }

    // Hitung jumlah produk yang stoknya menipis (<= 5)
    public int getStokMenipis() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produk WHERE stok <= 5";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}

