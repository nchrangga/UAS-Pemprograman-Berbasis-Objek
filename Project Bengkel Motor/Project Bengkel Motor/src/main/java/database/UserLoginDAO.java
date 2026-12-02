package main.java.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;
import main.java.model.UserLogin;

public class UserLoginDAO {

    public UserLogin login(String email, String plainPassword) throws SQLException {
        String sql = "SELECT id_user, nama_lengkap, spesialisasi, email, password " +
                     "FROM users_login WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))";

        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedPass = rs.getString("password") != null ? rs.getString("password").trim() : "";
                    boolean match = storedPass.startsWith("$2")
                            ? BCrypt.checkpw(plainPassword, storedPass)
                            : storedPass.equals(plainPassword);

                    if (match) {
                        return new UserLogin(
                            rs.getInt("id_user"),
                            rs.getString("nama_lengkap"),
                            rs.getString("spesialisasi"),
                            rs.getString("email"),
                            storedPass
                        );
                    }
                }
            }
        }
        return null;
    }

    public List<UserLogin> getAllUsers() throws SQLException {
        List<UserLogin> list = new ArrayList<>();
        String sql = "SELECT id_user, nama_lengkap, spesialisasi, email, password FROM users_login ORDER BY id_user ASC";
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new UserLogin(
                    rs.getInt("id_user"),
                    rs.getString("nama_lengkap"),
                    rs.getString("spesialisasi"),
                    rs.getString("email"),
                    rs.getString("password")
                ));
            }
        }
        return list;
    }

    public void createUser(String nama, String spesialisasi, String email, String rawPassword) throws SQLException {
        String hashed = rawPassword.startsWith("$2") ? rawPassword : BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
        String sql = "INSERT INTO users_login (nama_lengkap, spesialisasi, email, password) VALUES (?, ?, ?, ?)";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, spesialisasi);
            ps.setString(3, email.trim());
            ps.setString(4, hashed);
            ps.executeUpdate();
        }
    }

    public void updateUser(int idUser, String nama, String spesialisasi, String email, String rawPassword) throws SQLException {
        String hashed = rawPassword.startsWith("$2") ? rawPassword : BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
        String sql = "UPDATE users_login SET nama_lengkap = ?, spesialisasi = ?, email = ?, password = ? WHERE id_user = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, spesialisasi);
            ps.setString(3, email.trim());
            ps.setString(4, hashed);
            ps.setInt(5, idUser);
            ps.executeUpdate();
        }
    }

    public void deleteUser(int idUser) throws SQLException {
        String sql = "DELETE FROM users_login WHERE id_user = ?";
        try (Connection conn = PostgreSQLConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }
}