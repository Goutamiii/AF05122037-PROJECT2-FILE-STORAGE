package dao;

import model.StorageUser;
import util.DBConnection;

import java.sql.*;

/**
 * DAO for user authentication in the file storage system.
 */
public class UserDAO {

    public boolean registerUser(StorageUser user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword()); // hash before storing in production!

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) user.setId(keys.getInt(1));
                System.out.println("✅ User registered: " + user);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ registerUser failed: " + e.getMessage());
        }
        return false;
    }

    /**
     * Simple login — checks username + password.
     * In production: hash the input password and compare hashes.
     */
    public StorageUser login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                StorageUser u = new StorageUser();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                System.out.println("✅ Login successful: " + u);
                return u;
            } else {
                System.out.println("❌ Invalid credentials.");
            }

        } catch (SQLException e) {
            System.err.println("❌ login failed: " + e.getMessage());
        }
        return null;
    }
}
