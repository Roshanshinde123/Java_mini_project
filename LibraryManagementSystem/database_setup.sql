-- ============================================
-- Library Management System - Database Setup
-- Run this in MySQL before starting the app
-- ============================================

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Books Table
CREATE TABLE IF NOT EXISTS books (
    book_id    INT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    author     VARCHAR(100),
    genre      VARCHAR(50),
    quantity   INT DEFAULT 1
);

-- Members Table
CREATE TABLE IF NOT EXISTS members (
    member_id  INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(100),
    phone      VARCHAR(20)
);

-- Issued Books Table
CREATE TABLE IF NOT EXISTS issued_books (
    issue_id    INT AUTO_INCREMENT PRIMARY KEY,
    member_id   INT NOT NULL,
    book_id     INT NOT NULL,
    issue_date  DATE NOT NULL,
    return_date DATE,
    status      ENUM('Issued', 'Returned') DEFAULT 'Issued',
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE,
    FOREIGN KEY (book_id)   REFERENCES books(book_id)   ON DELETE CASCADE
);

-- Sample Data
INSERT INTO books (title, author, genre, quantity) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', 'Fiction', 3),
('To Kill a Mockingbird', 'Harper Lee', 'Classic', 2),
('1984', 'George Orwell', 'Dystopia', 4),
('Clean Code', 'Robert C. Martin', 'Technology', 2),
('Java Programming', 'James Gosling', 'Technology', 5);

INSERT INTO members (name, email, phone) VALUES
('Alice Johnson', 'alice@email.com', '9876543210'),
('Bob Smith', 'bob@email.com', '9123456780'),
('Carol White', 'carol@email.com', '9988776655');
