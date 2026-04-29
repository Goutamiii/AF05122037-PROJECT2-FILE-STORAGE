package model;

/**
 * Represents an authenticated user in the file storage system.
 */
public class StorageUser {

    private int    id;
    private String username;
    private String password;

    public StorageUser() {}

    public StorageUser(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public int    getId()       { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setId(int id)            { this.id       = id; }
    public void setUsername(String u)    { this.username = u; }
    public void setPassword(String p)    { this.password = p; }

    @Override
    public String toString() {
        return "StorageUser{id=" + id + ", username='" + username + "'}";
    }
}
