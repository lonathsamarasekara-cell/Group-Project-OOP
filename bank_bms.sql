CREATE DATABASE IF NOT EXISTS bank_bms;
USE bank_bms;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    nic_number VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    account_type ENUM('SAVINGS', 'CURRENT') NOT NULL DEFAULT 'SAVINGS',
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status ENUM('ACTIVE', 'FROZEN', 'CLOSED') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT') NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    balance_after DECIMAL(15, 2) NOT NULL,
    related_account_number VARCHAR(20) NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id)
        REFERENCES accounts(account_id) ON DELETE CASCADE
);

INSERT INTO users (username, password_hash, full_name, nic_number, email, phone, role, status) VALUES
('admin',  SHA2('admin123', 256), 'System Administrator', '199000000001', 'admin@bms.local',  '0770000001', 'ADMIN',    'ACTIVE'),
('kamal',  SHA2('pass123', 256),  'Kamal Perera',         '199812345678', 'kamal@bms.local',  '0771234567', 'CUSTOMER', 'ACTIVE'),
('nimali', SHA2('pass123', 256),  'Nimali Silva',         '200012345678', 'nimali@bms.local', '0777654321', 'CUSTOMER', 'ACTIVE');

INSERT INTO accounts (account_number, user_id, account_type, balance, status) VALUES
('ACC1001', 2, 'SAVINGS', 50000.00, 'ACTIVE'),
('ACC1002', 3, 'SAVINGS', 25000.00, 'ACTIVE'),
('ACC1003', 2, 'CURRENT', 15000.00, 'ACTIVE');

INSERT INTO transactions (account_id, transaction_type, amount, balance_after, related_account_number, description) VALUES
(1, 'DEPOSIT', 50000.00, 50000.00, NULL, 'Initial opening deposit'),
(2, 'DEPOSIT', 25000.00, 25000.00, NULL, 'Initial opening deposit'),
(3, 'DEPOSIT', 15000.00, 15000.00, NULL, 'Initial opening deposit');
