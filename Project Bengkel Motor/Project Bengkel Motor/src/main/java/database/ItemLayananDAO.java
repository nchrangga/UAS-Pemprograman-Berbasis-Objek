package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import main.java.model.*;

public class ItemLayananDAO {

    public List<ItemLayanan> getAllItem() throws SQLException {
        List<ItemLayanan> list = new ArrayList<>();
        String sql = "SELECT i.kode, i.nama, i.harga, i.jenis_item, p.merk, p.stok, j.kategori, j.estimasi_waktu " +
                     "FROM item_layanan i " +
                     "LEFT JOIN part p ON i.kode = p.kode_item " +
                     "LEFT JOIN jasa j ON i.kode = j.kode_item";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String jenis = rs.getString("jenis_item");
                if ("Part".equalsIgnoreCase(jenis)) {
                    list.add(new Part(
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getDouble("harga"),
                        rs.getString("merk"),
                        rs.getInt("stok")
                    ));
                } else if ("Jasa".equalsIgnoreCase(jenis)) {
                    list.add(new Jasa(
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getDouble("harga"),
                        rs.getString("kategori"),
                        rs.getInt("estimasi_waktu")
                    ));
                }
            }
        }
        return list;
    }

    public void saveItem(ItemLayanan item) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sqlItem = "INSERT INTO item_layanan (kode, nama, harga, jenis_item) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlItem)) {
                pstmt.setString(1, item.getKode());
                pstmt.setString(2, item.getNama());
                pstmt.setDouble(3, item.getHarga());
                pstmt.setString(4, item.getJenisItem());
                pstmt.executeUpdate();
            }

            if (item instanceof Part) {
                Part p = (Part) item;
                String sqlPart = "INSERT INTO part (kode_item, merk, stok) VALUES (?, ?, ?)";
                try (PreparedStatement subStmt = conn.prepareStatement(sqlPart)) {
                    subStmt.setString(1, p.getKode());
                    subStmt.setString(2, p.getMerk());
                    subStmt.setInt(3, p.getStok());
                    subStmt.executeUpdate();
                }
            } else if (item instanceof Jasa) {
                Jasa j = (Jasa) item;
                String sqlJasa = "INSERT INTO jasa (kode_item, kategori, estimasi_waktu) VALUES (?, ?, ?)";
                try (PreparedStatement subStmt = conn.prepareStatement(sqlJasa)) {
                    subStmt.setString(1, j.getKode());
                    subStmt.setString(2, j.getKategori());
                    subStmt.setInt(3, j.getEstimasiWaktu());
                    subStmt.executeUpdate();
                }
            }
            conn.commit();
        }
    }

    public void updateItem(ItemLayanan item) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sqlItem = "UPDATE item_layanan SET nama = ?, harga = ? WHERE kode = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlItem)) {
                pstmt.setString(1, item.getNama());
                pstmt.setDouble(2, item.getHarga());
                pstmt.setString(3, item.getKode());
                pstmt.executeUpdate();
            }

            if (item instanceof Part) {
                Part p = (Part) item;
                String sqlPart = "UPDATE part SET merk = ?, stok = ? WHERE kode_item = ?";
                try (PreparedStatement subStmt = conn.prepareStatement(sqlPart)) {
                    subStmt.setString(1, p.getMerk());
                    subStmt.setInt(2, p.getStok());
                    subStmt.setString(3, p.getKode());
                    subStmt.executeUpdate();
                }
            } else if (item instanceof Jasa) {
                Jasa j = (Jasa) item;
                String sqlJasa = "UPDATE jasa SET kategori = ?, estimasi_waktu = ? WHERE kode_item = ?";
                try (PreparedStatement subStmt = conn.prepareStatement(sqlJasa)) {
                    subStmt.setString(1, j.getKategori());
                    subStmt.setInt(2, j.getEstimasiWaktu());
                    subStmt.setString(3, j.getKode());
                    subStmt.executeUpdate();
                }
            }
            conn.commit();
        }
    }

    public void deleteItem(String kode) throws SQLException {
        String sql = "DELETE FROM item_layanan WHERE kode = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, kode);
            pstmt.executeUpdate();
        }
    }
}