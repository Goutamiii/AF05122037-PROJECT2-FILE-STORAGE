package dao;

import model.FileData;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for file upload, download tracking, listing, and deletion.
 */
public class FileDAO {

    // ──────────────────────────────────────────
    // UPLOAD (store file metadata in DB)
    // ──────────────────────────────────────────

    public boolean uploadFile(FileData file) {
        // Security check: reject dangerous extensions
        if (!isAllowedExtension(file.getFileName())) {
            System.out.println("❌ File type not allowed: " + file.getFileName());
            return false;
        }

        String sql = "INSERT INTO files (user_id, file_name, file_path, file_size) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, file.getUserId());
            ps.setString(2, file.getFileName());
            ps.setString(3, file.getFilePath());
            ps.setLong(4, file.getFileSize());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) file.setId(keys.getInt(1));
                System.out.println("✅ File uploaded: " + file);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ uploadFile failed: " + e.getMessage());
        }
        return false;
    }

    // ──────────────────────────────────────────
    // GET FILES BY USER
    // ──────────────────────────────────────────

    public List<FileData> getFilesByUser(int userId) {
        List<FileData> files = new ArrayList<>();
        String sql = "SELECT * FROM files WHERE user_id = ? ORDER BY uploaded_on DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                FileData f = new FileData();
                f.setId(rs.getInt("id"));
                f.setUserId(rs.getInt("user_id"));
                f.setFileName(rs.getString("file_name"));
                f.setFilePath(rs.getString("file_path"));
                f.setFileSize(rs.getLong("file_size"));
                f.setUploadedOn(rs.getTimestamp("uploaded_on"));
                files.add(f);
            }

        } catch (SQLException e) {
            System.err.println("❌ getFilesByUser failed: " + e.getMessage());
        }
        return files;
    }

    // ──────────────────────────────────────────
    // SEARCH FILES BY NAME
    // ──────────────────────────────────────────

    public List<FileData> searchFiles(int userId, String keyword) {
        List<FileData> files = new ArrayList<>();
        // LIKE query with PreparedStatement — still safe from SQL injection
        String sql = "SELECT * FROM files WHERE user_id = ? AND file_name LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                FileData f = new FileData();
                f.setId(rs.getInt("id"));
                f.setUserId(rs.getInt("user_id"));
                f.setFileName(rs.getString("file_name"));
                f.setFilePath(rs.getString("file_path"));
                f.setFileSize(rs.getLong("file_size"));
                f.setUploadedOn(rs.getTimestamp("uploaded_on"));
                files.add(f);
            }

        } catch (SQLException e) {
            System.err.println("❌ searchFiles failed: " + e.getMessage());
        }
        return files;
    }

    // ──────────────────────────────────────────
    // DELETE FILE
    // ──────────────────────────────────────────

    public boolean deleteFile(int fileId, int userId) {
        // Security: ensure user can only delete their own files
        String sql = "DELETE FROM files WHERE id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, fileId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ File deleted: id=" + fileId);
                return true;
            } else {
                System.out.println("❌ File not found or unauthorized.");
            }

        } catch (SQLException e) {
            System.err.println("❌ deleteFile failed: " + e.getMessage());
        }
        return false;
    }

    // ──────────────────────────────────────────
    // HELPER: Check allowed file extensions
    // ──────────────────────────────────────────

    private boolean isAllowedExtension(String fileName) {
        String[] allowed = {".pdf", ".docx", ".xlsx", ".png", ".jpg", ".zip", ".txt"};
        String lower = fileName.toLowerCase();
        for (String ext : allowed) {
            if (lower.endsWith(ext)) return true;
        }
        return false;
    }
}
