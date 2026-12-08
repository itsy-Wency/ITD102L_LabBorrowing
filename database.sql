CREATE DATABASE IF NOT EXISTS lab_borrowing;
USE lab_borrowing;

CREATE TABLE borrowers (
    borrower_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    department VARCHAR(80) NOT NULL,
    contact_number VARCHAR(20) NOT NULL
);

CREATE TABLE equipment_loans (
    loan_id INT AUTO_INCREMENT PRIMARY KEY,
    borrower_id INT NOT NULL,
    equipment_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    daily_rate DECIMAL(10,2) NOT NULL,
    days_borrowed INT NOT NULL,
    total_charge DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (borrower_id) REFERENCES borrowers(borrower_id)
);
