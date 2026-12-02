package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import main.java.model.*;

public class KendaraanDAO {

    public List<Kendaraan> getAllKendaraan() throws SQLException {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT k.no_polisi, k.merk, k.tipe, k.tahun, k.warna, k.km, k.no_rangka, k.no_mesin, m.jenis_motor " +
                     "FROM kendaraan k INNER JOIN motor m ON k.no_polisi = m.no_polisi";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Motor(
                    rs.getString("no_polisi"),
                    rs.getString("merk"),
                    rs.getString("tipe"),
                    rs.getInt("tahun"),
                    rs.getString("warna"),
                    rs.getInt("km"),
                    rs.getString("no_rangka"),
                    rs.getString("no_mesin"),
                    rs.getString("jenis_motor")
                ));
            }
        }
        return list;
    }

    public void saveKendaraan(Kendaraan kendaraan) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sqlKendaraan = "INSERT INTO kendaraan (no_polisi, merk, tipe, tahun, warna, km, no_rangka, no_mesin, jenis_kendaraan) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlKendaraan)) {
                pstmt.setString(1, kendaraan.getNoPolisi());
                pstmt.setString(2, kendaraan.getMerk());
                pstmt.setString(3, kendaraan.getTipe());
                pstmt.setInt(4, kendaraan.getTahun());
                pstmt.setString(5, kendaraan.getWarna());
                pstmt.setInt(6, kendaraan.getKm());
                pstmt.setString(7, kendaraan.getNoRangka());
                pstmt.setString(8, kendaraan.getNoMesin());
                pstmt.setString(9, kendaraan.getJenisKendaraan());
                pstmt.executeUpdate();
            }

            if (kendaraan instanceof Motor) {
                String sqlMotor = "INSERT INTO motor (no_polisi, jenis_motor) VALUES (?, ?)";
                try (PreparedStatement subStmt = conn.prepareStatement(sqlMotor)) {
                    subStmt.setString(1, kendaraan.getNoPolisi());
                    subStmt.setString(2, ((Motor) kendaraan).getJenisMotor());
                    subStmt.executeUpdate();
                }
            }
            conn.commit();
        }
    }

    public void updateKendaraan(Kendaraan kendaraan) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sqlKendaraan = "UPDATE kendaraan SET merk = ?, tipe = ?, tahun = ?, warna = ?, km = ?, no_rangka = ?, no_mesin = ? WHERE no_polisi = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlKendaraan)) {
                pstmt.setString(1, kendaraan.getMerk());
                pstmt.setString(2, kendaraan.getTipe());
                pstmt.setInt(3, kendaraan.getTahun());
                pstmt.setString(4, kendaraan.getWarna());
                pstmt.setInt(5, kendaraan.getKm());
                pstmt.setString(6, kendaraan.getNoRangka());
                pstmt.setString(7, kendaraan.getNoMesin());
                pstmt.setString(8, kendaraan.getNoPolisi());
                pstmt.executeUpdate();
            }

            if (kendaraan instanceof Motor) {
                String sqlMotor = "UPDATE motor SET jenis_motor = ? WHERE no_polisi = ?";
                try (PreparedStatement subStmt = conn.prepareStatement(sqlMotor)) {
                    subStmt.setString(1, ((Motor) kendaraan).getJenisMotor());
                    subStmt.setString(2, kendaraan.getNoPolisi());
                    subStmt.executeUpdate();
                }
            }
            conn.commit();
        }
    }

    public void deleteKendaraan(String noPolisi) throws SQLException {
        String sql = "DELETE FROM kendaraan WHERE no_polisi = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, noPolisi);
            pstmt.executeUpdate();
        }
    }
}