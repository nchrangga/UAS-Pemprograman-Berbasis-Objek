package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;
import main.java.model.*;

public class PersonDAO {

    public Mekanik findMekanik(String username, String plainPassword) throws SQLException {
        Mekanik mekanik = null;
        String sql = "SELECT p.id, p.nama, p.no_hp, p.alamat, m.id_mekanik, m.spesialisasi, m.username, m.password " +
                     "FROM person p INNER JOIN mekanik m ON p.id = m.person_id " +
                     "WHERE LOWER(TRIM(m.username)) = LOWER(TRIM(?))";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedPass = rs.getString("password") != null ? rs.getString("password").trim() : "";
                    boolean valid = storedPass.startsWith("$2")
                            ? BCrypt.checkpw(plainPassword, storedPass)
                            : storedPass.equals(plainPassword);

                    if (valid) {
                        mekanik = new Mekanik(
                            rs.getString("id"),
                            rs.getString("nama"),
                            rs.getString("no_hp"),
                            rs.getString("alamat"),
                            rs.getString("id_mekanik"),
                            rs.getString("spesialisasi"),
                            rs.getString("username"),
                            storedPass
                        );
                    }
                }
            }
        }
        return mekanik;
    }

    public List<Customer> getAllCustomer() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT p.id, p.nama, p.no_hp, p.alamat, c.no_customer, c.email " +
                     "FROM person p INNER JOIN customer c ON p.id = c.person_id ORDER BY p.id ASC";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Customer(
                    rs.getString("id"),
                    rs.getString("nama"),
                    rs.getString("no_hp"),
                    rs.getString("alamat"),
                    rs.getString("no_customer"),
                    rs.getString("email")
                ));
            }
        }
        return list;
    }

    public List<Mekanik> getAllMekanik() throws SQLException {
        List<Mekanik> list = new ArrayList<>();
        String sql = "SELECT p.id, p.nama, p.no_hp, p.alamat, m.id_mekanik, m.spesialisasi, m.username, m.password " +
                     "FROM person p INNER JOIN mekanik m ON p.id = m.person_id ORDER BY m.id_mekanik ASC";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Mekanik(
                    rs.getString("id"),
                    rs.getString("nama"),
                    rs.getString("no_hp"),
                    rs.getString("alamat"),
                    rs.getString("id_mekanik"),
                    rs.getString("spesialisasi"),
                    rs.getString("username"),
                    rs.getString("password")
                ));
            }
        }
        return list;
    }

    public List<Person> getAllPerson() throws SQLException {
        List<Person> list = new ArrayList<>();
        list.addAll(getAllCustomer());
        list.addAll(getAllMekanik());
        return list;
    }

    public void savePerson(Person person) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlPerson = "INSERT INTO person (id, nama, no_hp, alamat, peran) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlPerson)) {
                    pstmt.setString(1, person.getId());
                    pstmt.setString(2, person.getNama());
                    pstmt.setString(3, person.getNoHP());
                    pstmt.setString(4, person.getAlamat());
                    pstmt.setString(5, person.getPeran());
                    pstmt.executeUpdate();
                }

                if (person instanceof Customer) {
                    Customer c = (Customer) person;
                    String sqlCust = "INSERT INTO customer (person_id, no_customer, email) VALUES (?, ?, ?)";
                    try (PreparedStatement subStmt = conn.prepareStatement(sqlCust)) {
                        subStmt.setString(1, c.getId());
                        subStmt.setString(2, c.getNoCustomer());
                        subStmt.setString(3, c.getEmail());
                        subStmt.executeUpdate();
                    }
                } else if (person instanceof Mekanik) {
                    Mekanik m = (Mekanik) person;
                    String hashed = m.getPassword().startsWith("$2")
                            ? m.getPassword()
                            : BCrypt.hashpw(m.getPassword(), BCrypt.gensalt(12));

                    String sqlMek = "INSERT INTO mekanik (person_id, id_mekanik, spesialisasi, username, password) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement subStmt = conn.prepareStatement(sqlMek)) {
                        subStmt.setString(1, m.getId());
                        subStmt.setString(2, m.getIdMekanik());
                        subStmt.setString(3, m.getSpesialisasi());
                        subStmt.setString(4, m.getUsername().trim());
                        subStmt.setString(5, hashed);
                        subStmt.executeUpdate();
                    }

                    try (PreparedStatement syncStmt = conn.prepareStatement(
                            "INSERT INTO users_login (nama_lengkap, spesialisasi, email, password) VALUES (?, ?, ?, ?) ON CONFLICT (email) DO NOTHING")) {
                        syncStmt.setString(1, m.getNama());
                        syncStmt.setString(2, m.getSpesialisasi());
                        syncStmt.setString(3, m.getUsername().trim());
                        syncStmt.setString(4, hashed);
                        syncStmt.executeUpdate();
                    } catch (SQLException ignored) {
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void updatePerson(Person person) throws SQLException {
        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlPerson = "UPDATE person SET nama = ?, no_hp = ?, alamat = ? WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlPerson)) {
                    pstmt.setString(1, person.getNama());
                    pstmt.setString(2, person.getNoHP());
                    pstmt.setString(3, person.getAlamat());
                    pstmt.setString(4, person.getId());
                    pstmt.executeUpdate();
                }

                if (person instanceof Customer) {
                    Customer c = (Customer) person;
                    String sqlCust = "UPDATE customer SET no_customer = ?, email = ? WHERE person_id = ?";
                    try (PreparedStatement subStmt = conn.prepareStatement(sqlCust)) {
                        subStmt.setString(1, c.getNoCustomer());
                        subStmt.setString(2, c.getEmail());
                        subStmt.setString(3, c.getId());
                        subStmt.executeUpdate();
                    }
                } else if (person instanceof Mekanik) {
                    Mekanik m = (Mekanik) person;
                    String hashed = m.getPassword().startsWith("$2")
                            ? m.getPassword()
                            : BCrypt.hashpw(m.getPassword(), BCrypt.gensalt(12));

                    String sqlMek = "UPDATE mekanik SET id_mekanik = ?, spesialisasi = ?, username = ?, password = ? WHERE person_id = ?";
                    try (PreparedStatement subStmt = conn.prepareStatement(sqlMek)) {
                        subStmt.setString(1, m.getIdMekanik());
                        subStmt.setString(2, m.getSpesialisasi());
                        subStmt.setString(3, m.getUsername().trim());
                        subStmt.setString(4, hashed);
                        subStmt.setString(5, m.getId());
                        subStmt.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void deletePerson(String id) throws SQLException {
        String sql = "DELETE FROM person WHERE id = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        }
    }
}