/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.unri.pbo.model;
import com.unri.pbo.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/**
 *
 * @author Strgirlezz
 */
public class Restock {
    public Map<String, Double> getDaftarProdukHarga() throws SQLException {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT id_produk, nama_produk, harga_beli FROM produk ORDER BY id_produk ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String item = rs.getString("id_produk") + " - " + rs.getString("nama_produk");
                map.put(item, rs.getDouble("harga_beli"));
            }
        }
        return map;
    }

    // Ambil daftar supplier untuk combo box
    public List<String> getDaftarSupplier() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT id_supplier, nama_perusahaan FROM supplier ORDER BY id_supplier ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(rs.getString("id_supplier") + " - " + rs.getString("nama_perusahaan"));
            }
        }
        return list;
    }

    private String generateIdPembelian(Connection conn) {
        String sql = "SELECT id_pembelian FROM pembelian ORDER BY id_pembelian DESC LIMIT 1";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next() && rs.getString("id_pembelian") != null) {
                String lastId = rs.getString("id_pembelian");
                int num = Integer.parseInt(lastId.replaceAll("[^0-9]", "")) + 1;
                return String.format("PB%03d", num);
            }
        } catch (Exception ignored) {
        }
        return "PB001";
    }

    // Simpan transaksi restock/pembelian: tambah stok produk + catat pembelian
    public void simpanRestock(String idProduk, String idSupplier, int jumlah, double harga) throws SQLException {
        double total = harga * jumlah;
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            String sqlStok = "UPDATE produk SET stok = stok + ?, harga_beli = ? WHERE id_produk = ?";
            try (PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                psStok.setInt(1, jumlah);
                psStok.setDouble(2, harga);
                psStok.setString(3, idProduk);
                psStok.executeUpdate();
            }
String idPembelian = generateIdPembelian(conn);
            String sqlBeli = "INSERT INTO pembelian (id_pembelian, tanggal, id_supplier, total, status) VALUES (?, CURDATE(), ?, ?, 'Selesai')";
            try (PreparedStatement psBeli = conn.prepareStatement(sqlBeli)) {
                psBeli.setString(1, idPembelian);
                psBeli.setString(2, idSupplier);
                psBeli.setDouble(3, total);
                psBeli.executeUpdate();
            }

            String sqlDetail = "INSERT INTO detail_pembelian (id_pembelian, id_produk, harga_beli, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                psDetail.setString(1, idPembelian);
                psDetail.setString(2, idProduk);
                psDetail.setDouble(3, harga);
                psDetail.setInt(4, jumlah);
                psDetail.setDouble(5, total);
                psDetail.executeUpdate();
            }
            conn.commit();
        
        }
    }
    // Batalkan item restock dan kembalikan stok produk
    public void batalkanRestock(String idProduk, int jumlah) throws SQLException {
        String sql = "UPDATE produk SET stok = GREATEST(0, stok - ?) WHERE id_produk = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jumlah);
            ps.setString(2, idProduk);
            ps.executeUpdate();
        }
    }
}

