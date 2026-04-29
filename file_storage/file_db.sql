-- ============================================
-- PROJECT 3: Secure File Storage System
-- Run this script in MySQL first
-- ============================================

CREATE DATABASE IF NOT EXISTS file_db;
USE file_db;

CREATE TABLE IF NOT EXISTS users (
    id       INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL   -- store hashed passwords in real apps
);

CREATE TABLE IF NOT EXISTS files (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT          NOT NULL,
    file_name   VARCHAR(100) NOT NULL,
    file_path   VARCHAR(200) NOT NULL,
    file_size   BIGINT       DEFAULT 0,   -- in bytes
    uploaded_on TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Sample data
INSERT INTO users (username, password) VALUES
    ('piyush',  'hashed_pass_1'),
    ('ananya',  'hashed_pass_2');

INSERT INTO files (user_id, file_name, file_path, file_size) VALUES
    (1, 'resume.pdf',    'C:/files/resume.pdf',    102400),
    (1, 'project.zip',   'C:/files/project.zip',   512000),
    (2, 'portfolio.pdf', 'C:/files/portfolio.pdf', 204800);
