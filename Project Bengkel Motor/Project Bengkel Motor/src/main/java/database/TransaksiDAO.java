package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import main.java.model.*;

public class TransaksiDAO {

    public List<Transaksi> getAllTransaksi() throws SQLException {
        List<Transaksi> list = new ArrayList<>();
        String sql = "SELECT t.no_pkb, t.tanggal_waktu, t.km_saat_ini, t.saran_perbaikan, t.garansi, " +
                     "k.no_polisi, k.merk, k.tipe, k.tahun, k.warna, k.km, k.no_rangka, k.no_mesin, mtr.jenis_motor, " +
                     "p1.id AS cust_pid, p1.nama AS cust_nama, p1.no_hp AS cust_hp, p1.alamat AS cust_alamat, c.no_customer, c.email, " +
                     "p2.id AS mek_pid, p2.nama AS mek_nama, p2.no_hp AS mek_hp, p2.alamat AS mek_alamat, m.id_mekanik, m.spesialisasi, m.username, m.password " +
                     "FROM transaksi t " +
                     "INNER JOIN kendaraan k ON t.no_polisi = k.no_polisi " +
                     "INNER JOIN motor mtr ON k.no_polisi = mtr.no_polisi " +
                     "INNER JOIN customer c ON t.no_customer = c.no_customer " +
                     "INNER JOIN person p1 ON c.person_id = p1.id " +
                     "INNER JOIN mekanik m ON t.id_mekanik = m.id_mekanik " +
                     "INNER JOIN person p2 ON m.person_id = p2.id";

        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String noPKB = rs.getString("no_pkb");
                Motor motor = new Motor(
                    rs.getString("no_polisi"), rs.getString("merk"), rs.getString("tipe"),
                    rs.getInt("tahun"), rs.getString("warna"), rs.getInt("km"),
                    rs.getString("no_rangka"), rs.getString("no_mesin"), rs.getString("jenis_motor")
                );
                Customer customer = new Customer(
                    rs.getString("cust_pid"), rs.getString("cust_nama"), rs.getString("cust_hp"),
                    rs.getString("cust_alamat"), rs.getString("no_customer"), rs.getString("email")
                );
                Mekanik mekanik = new Mekanik(
                    rs.getString("mek_pid"), rs.getString("mek_nama"), rs.getString("mek_hp"),
                    rs.getString("mek_alamat"), rs.getString("id_mekanik"), rs.getString("spesialisasi"),
                    rs.getString("username"), rs.getString("password")
                );

                ObservableList<ItemLayanan> items = getItemsByPKB(conn, noPKB);
                list.add(new Transaksi(
                    noPKB,
                    rs.getObject("tanggal_waktu", LocalDateTime.class),
                    rs.getInt("km_saat_ini"),
                    motor,
                    customer,
                    mekanik,
                    items,
                    rs.getString("saran_perbaikan"),
                    rs.getString("garansi")
                ));
            }
        }
        return list;
    }

    private ObservableList<ItemLayanan> getItemsByPKB(Connection conn, String noPKB) throws SQLException {
        ObservableList<ItemLayanan> items = FXCollections.observableArrayList();
        String sql = "SELECT i.kode, i.nama, i.harga, i.jenis_item, p.merk, p.stok, j.kategori, j.estimasi_waktu " +
                     "FROM transaksi_item ti " +
                     "INNER JOIN item_layanan i ON ti.kode_item = i.kode " +
                     "LEFT JOIN part p ON i.kode = p.kode_item " +
                     "LEFT JOIN jasa j ON i.kode = j.kode_item " +
                     "WHERE ti.no_pkb = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, noPKB);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String jenis = rs.getString("jenis_item");
                    if ("Part".equalsIgnoreCase(jenis)) {
                        items.add(new Part(
                            rs.getString("kode"), rs.getString("nama"), rs.getDouble("harga"),
                            rs.getString("merk"), rs.getInt("stok")
                        ));
                    } else if ("Jasa".equalsIgnoreCase(jenis)) {
                        items.add(new Jasa(
                            rs.getString("kode"), rs.getString("nama"), rs.getDouble("harga"),
                            rs.getString("kategori"), rs.getInt("estimasi_waktu")
                        ));
                    }
                }
            }
        }
        return items;
    }

    public void saveTransaksi(Transaksi t) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            t.hitungTotal();

            String sql = "INSERT INTO transaksi (no_pkb, tanggal_waktu, km_saat_ini, no_polisi, no_customer, id_mekanik, saran_perbaikan, garansi, total_jasa, total_part, grand_total) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, t.getNoPKB());
                pstmt.setObject(2, t.getTanggalWaktu() != null ? t.getTanggalWaktu() : LocalDateTime.now());
                pstmt.setInt(3, t.getKmSaatIni());
                pstmt.setString(4, t.getKendaraan().getNoPolisi());
                pstmt.setString(5, t.getCustomer().getNoCustomer());
                pstmt.setString(6, t.getMekanik().getIdMekanik());
                pstmt.setString(7, t.getSaranPerbaikan());
                pstmt.setString(8, t.getGaransi());
                pstmt.setDouble(9, t.getTotalJasa());
                pstmt.setDouble(10, t.getTotalPart());
                pstmt.setDouble(11, t.getGrandTotal());
                pstmt.executeUpdate();
            }

            String sqlDetail = "INSERT INTO transaksi_item (no_pkb, kode_item) VALUES (?, ?)";
            String sqlStok = "UPDATE part SET stok = stok - 1 WHERE kode_item = ? AND stok > 0";
            try (PreparedStatement detailStmt = conn.prepareStatement(sqlDetail);
                 PreparedStatement stokStmt = conn.prepareStatement(sqlStok)) {
                for (ItemLayanan item : t.getListItem()) {
                    detailStmt.setString(1, t.getNoPKB());
                    detailStmt.setString(2, item.getKode());
                    detailStmt.executeUpdate();

                    if (item instanceof Part) {
                        stokStmt.setString(1, item.getKode());
                        int updated = stokStmt.executeUpdate();
                        if (updated == 0) {
                            conn.rollback();
                            throw new SQLException("Stok part " + item.getNama() + " sudah habis!");
                        }
                    }
                }
            }

            String sqlKm = "UPDATE kendaraan SET km = ? WHERE no_polisi = ? AND km < ?";
            try (PreparedStatement kmStmt = conn.prepareStatement(sqlKm)) {
                kmStmt.setInt(1, t.getKmSaatIni());
                kmStmt.setString(2, t.getKendaraan().getNoPolisi());
                kmStmt.setInt(3, t.getKmSaatIni());
                kmStmt.executeUpdate();
            }

            conn.commit();
        }
    }

    public void updateTransaksi(Transaksi t) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            t.hitungTotal();

            String sql = "UPDATE transaksi SET km_saat_ini = ?, no_polisi = ?, no_customer = ?, id_mekanik = ?, saran_perbaikan = ?, garansi = ?, total_jasa = ?, total_part = ?, grand_total = ? WHERE no_pkb = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, t.getKmSaatIni());
                pstmt.setString(2, t.getKendaraan().getNoPolisi());
                pstmt.setString(3, t.getCustomer().getNoCustomer());
                pstmt.setString(4, t.getMekanik().getIdMekanik());
                pstmt.setString(5, t.getSaranPerbaikan());
                pstmt.setString(6, t.getGaransi());
                pstmt.setDouble(7, t.getTotalJasa());
                pstmt.setDouble(8, t.getTotalPart());
                pstmt.setDouble(9, t.getGrandTotal());
                pstmt.setString(10, t.getNoPKB());
                pstmt.executeUpdate();
            }

            String sqlDel = "DELETE FROM transaksi_item WHERE no_pkb = ?";
            try (PreparedStatement delStmt = conn.prepareStatement(sqlDel)) {
                delStmt.setString(1, t.getNoPKB());
                delStmt.executeUpdate();
            }

            String sqlDetail = "INSERT INTO transaksi_item (no_pkb, kode_item) VALUES (?, ?)";
            try (PreparedStatement detailStmt = conn.prepareStatement(sqlDetail)) {
                for (ItemLayanan item : t.getListItem()) {
                    detailStmt.setString(1, t.getNoPKB());
                    detailStmt.setString(2, item.getKode());
                    detailStmt.executeUpdate();
                }
            }

            conn.commit();
        }
    }

    public void deleteTransaksi(String noPKB) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE no_pkb = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, noPKB);
            pstmt.executeUpdate();
        }
    }
}