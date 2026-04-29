package model;

import java.sql.Timestamp;

/**
 * Represents a stored file record.
 */
public class FileData {

    private int       id;
    private int       userId;
    private String    fileName;
    private String    filePath;
    private long      fileSize;       // bytes
    private Timestamp uploadedOn;

    public FileData() {}

    public FileData(int userId, String fileName, String filePath, long fileSize) {
        this.userId   = userId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileSize = fileSize;
    }

    public int       getId()         { return id; }
    public int       getUserId()     { return userId; }
    public String    getFileName()   { return fileName; }
    public String    getFilePath()   { return filePath; }
    public long      getFileSize()   { return fileSize; }
    public Timestamp getUploadedOn() { return uploadedOn; }

    public void setId(int id)               { this.id         = id; }
    public void setUserId(int userId)       { this.userId     = userId; }
    public void setFileName(String fn)      { this.fileName   = fn; }
    public void setFilePath(String fp)      { this.filePath   = fp; }
    public void setFileSize(long fs)        { this.fileSize   = fs; }
    public void setUploadedOn(Timestamp t)  { this.uploadedOn = t; }

    // Helper: convert bytes → KB string
    public String getFileSizeKB() {
        return String.format("%.2f KB", fileSize / 1024.0);
    }

    @Override
    public String toString() {
        return "FileData{id=" + id + ", userId=" + userId
                + ", name='" + fileName + "', size=" + getFileSizeKB()
                + ", uploaded=" + uploadedOn + "}";
    }
}
