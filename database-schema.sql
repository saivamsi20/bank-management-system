-- PostgreSQL Database Schema for Bank Management System
-- Drop existing tables if they exist
DROP TABLE IF EXISTS transactions CASCADE;
DROP TABLE IF EXISTS accounts CASCADE;

-- Create accounts table
CREATE TABLE accounts (
    account_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    balance DECIMAL(15, 2) DEFAULT 0.00,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'BLOCKED')),
    role VARCHAR(20) DEFAULT 'ROLE_USER' CHECK (role IN ('ROLE_USER', 'ROLE_ADMIN')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create transactions table
CREATE TABLE transactions (
    transaction_id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAW')),
    amount DECIMAL(15, 2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_account FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX idx_account_email ON accounts(email);
CREATE INDEX idx_account_status ON accounts(status);
CREATE INDEX idx_transaction_account ON transactions(account_id);
CREATE INDEX idx_transaction_date ON transactions(transaction_date DESC);

-- Insert sample admin account (password: admin123 - hashed with BCrypt)
INSERT INTO accounts (name, email, password, balance, role) 
VALUES ('Admin User', 'admin@bank.com', '$2a$10$N.2kpJPGGnxiY8cN4JKPVeWFjKF8KmY3NX.NG3qK.XJ7a6z4TqOQC', 10000.00, 'ROLE_ADMIN');

-- Insert sample user account (password: user123 - hashed with BCrypt)
INSERT INTO accounts (name, email, password, balance, role) 
VALUES ('John Doe', 'user@bank.com', '$2a$10$rJQ6L3yUqM4.nO8Z9YpN5.y6VxZ2KpNn4kXJ9J3NmYzPQrM8T9U5O', 5000.00, 'ROLE_USER');

COMMENT ON TABLE accounts IS 'User accounts table storing customer information';
COMMENT ON TABLE transactions IS 'Transaction history for all banking operations';
