import dao.FileDAO;
import dao.UserDAO;
import model.FileData;
import model.StorageUser;

import java.util.List;

/**
 * Main entry point — demonstrates the Secure File Storage System.
 */
public class Main {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();
        FileDAO fileDAO = new FileDAO();

        System.out.println("=== SECURE FILE STORAGE SYSTEM ===\n");

        // ── 1. Register a new user ─────────────────────
        System.out.println("--- Register User ---");
        StorageUser newUser = new StorageUser("rahul_v", "hashed_pass_3");
        userDAO.registerUser(newUser);

        // ── 2. Login ───────────────────────────────────
        System.out.println("\n--- Login ---");
        StorageUser loggedIn = userDAO.login("piyush", "hashed_pass_1");

        if (loggedIn == null) {
            System.out.println("Login failed. Exiting.");
            return;
        }

        int userId = loggedIn.getId();

        // ── 3. Upload files ────────────────────────────
        System.out.println("\n--- Upload Files ---");
        fileDAO.uploadFile(new FileData(userId, "report.pdf",    "C:/files/report.pdf",    204800));
        fileDAO.uploadFile(new FileData(userId, "notes.txt",     "C:/files/notes.txt",     1024));
        fileDAO.uploadFile(new FileData(userId, "malware.exe",   "C:/files/malware.exe",   5120));  // blocked!

        // ── 4. List files for user ─────────────────────
        System.out.println("\n--- Files for User: " + loggedIn.getUsername() + " ---");
        List<FileData> files = fileDAO.getFilesByUser(userId);
        files.forEach(System.out::println);

        // ── 5. Search files ────────────────────────────
        System.out.println("\n--- Search: 'pdf' ---");
        List<FileData> searchResults = fileDAO.searchFiles(userId, "pdf");
        searchResults.forEach(System.out::println);

        // ── 6. Delete a file ───────────────────────────
        System.out.println("\n--- Delete File ---");
        if (!files.isEmpty()) {
            fileDAO.deleteFile(files.get(0).getId(), userId);   // delete first file
        }

        // ── 7. Try to delete another user's file (security check) ──
        System.out.println("\n--- Unauthorized Delete Attempt ---");
        fileDAO.deleteFile(3, userId);  // file 3 belongs to user 2 — should fail

        // ── 8. Final list ──────────────────────────────
        System.out.println("\n--- Final File List ---");
        fileDAO.getFilesByUser(userId).forEach(System.out::println);

        System.out.println("\n=== DONE ===");
    }
}
