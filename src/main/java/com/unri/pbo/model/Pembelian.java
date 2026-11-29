package com.unri.pbo.model;

import com.unri.pbo.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Pembelian {
    private String idPembelian;
    private String tanggal;
    private String namaSupplier;
    private double total;
    private String status;

    public Pembelian() {}

    public Pembelian(String idPembelian, String tanggal, String namaSupplier, double total, String status) {
        this.idPembelian = idPembelian;
        this.tanggal = tanggal;
        this.namaSupplier = namaSupplier;
        this.total = total;
        this.status = status;
    }

    public String getIdPembelian() { return idPembelian; }
    public String getTanggal() { return tanggal; }
    public String getNamaSupplier() { return namaSupplier; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }

    public List<Pembelian> getAllPembelian() throws SQLException {
        List<Pembelian> list = new ArrayList<>();
        String sql = "SELECT p.id_pembelian, p.tanggal, COALESCE(s.nama_perusahaan, p.id_supplier) AS supplier, " +
                     "p.total, p.status FROM pembelian p " +
                     "LEFT JOIN supplier s ON p.id_supplier = s.id_supplier " +
                     "ORDER BY p.id_pembelian DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Pembelian(
                    rs.getString("id_pembelian"),
                    rs.getString("tanggal"),
                    rs.getString("supplier"),
                    rs.getDouble("total"),
                    rs.getString("status")
                ));
            }
        }
        return list;
    }

    public List<Object[]> getDetailPembelian(String idPembelian) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT d.id_detail, d.id_produk, COALESCE(pr.nama_produk, d.id_produk) AS nama_produk, " +
                     "d.harga_beli, d.jumlah, d.subtotal " +
                     "FROM detail_pembelian d " +
                     "LEFT JOIN produk pr ON d.id_produk = pr.id_produk " +
                     "WHERE d.id_pembelian = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPembelian);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("id_produk"),
                        rs.getString("nama_produk"),
                        String.format("%.0f", rs.getDouble("harga_beli")),
                        rs.getInt("jumlah"),
                        String.format("%.0f", rs.getDouble("subtotal"))
                    });
                }
            }
        }
        return list;
    }

        public String generateIdPembelian() {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_pembelian, 3) AS UNSIGNED)) AS max_id FROM pembelian WHERE id_pembelian LIKE 'PB%'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int nextNum = rs.getInt("max_id") + 1;
                return String.format("PB%03d", nextNum);
            }
        } catch (Exception ignored) {
        }
        return "PB001";
    }
    public String simpanTransaksiPembelian(String idSupplier, double totalKeseluruhan, List<Object[]> items) throws SQLException {
       String idPembelian = generateIdPembelian();
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            String sqlHeader = "INSERT INTO pembelian (id_pembelian, tanggal, id_supplier, total, status) VALUES (?, CURDATE(), ?, ?, 'Selesai')";
            try (PreparedStatement psHeader = conn.prepareStatement(sqlHeader)) {
                psHeader.setString(1, idPembelian);
                psHeader.setString(2, idSupplier);
                psHeader.setDouble(3, totalKeseluruhan);
                psHeader.executeUpdate();
                String sqlDetail = "INSERT INTO detail_pembelian (id_pembelian, id_produk, harga_beli, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlStok = "UPDATE produk SET stok = stok + ?, harga_beli = ? WHERE id_produk = ?";

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlStok)) {

                for (Object[] item : items) {
                    String idProduk = item[0].toString();
                    double hargaBeli = Double.parseDouble(item[1].toString());
                    int jumlah = Integer.parseInt(item[2].toString());
                    double subtotal = Double.parseDouble(item[3].toString());

                    psDetail.setString(1, idPembelian);
                    psDetail.setString(2, idProduk);
                    psDetail.setDouble(3, hargaBeli);
                    psDetail.setInt(4, jumlah);
                    psDetail.setDouble(5, subtotal);
                    psDetail.addBatch();

                    psStok.setInt(1, jumlah);
                    psStok.setDouble(2, hargaBeli);
                    psStok.setString(3, idProduk);
                    psStok.addBatch();
                }
                psDetail.executeBatch();
                psStok.executeBatch();
            }

            conn.commit();
            return idPembelian;
   
            }
        }
    }
        }
    
  