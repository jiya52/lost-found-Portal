-- Updated Lost & Found Database Schema
-- This fixes the schema to support all the improved features

CREATE DATABASE IF NOT EXISTS lostfound;
USE lostfound;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Lost items table
CREATE TABLE IF NOT EXISTS lost_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(200),
    event_date DATE,
    image_path VARCHAR(500),
    user_id INT NOT NULL,
    is_returned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_location (location),
    INDEX idx_event_date (event_date),
    INDEX idx_user_id (user_id)
);

-- Found items table
CREATE TABLE IF NOT EXISTS found_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(200),
    event_date DATE,
    image_path VARCHAR(500),
    user_id INT NOT NULL,
    is_returned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_category (category),
    INDEX idx_location (location),
    INDEX idx_event_date (event_date),
    INDEX idx_user_id (user_id)
);

-- Matches table
CREATE TABLE IF NOT EXISTS matches (
    id INT AUTO_INCREMENT PRIMARY KEY,
    lost_item_id INT NOT NULL,
    found_item_id INT NOT NULL,
    score DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (lost_item_id) REFERENCES lost_items(id) ON DELETE CASCADE,
    FOREIGN KEY (found_item_id) REFERENCES found_items(id) ON DELETE CASCADE,
    UNIQUE KEY unique_match (lost_item_id, found_item_id),
    INDEX idx_score (score DESC)
);

-- Messages table (updated to use match_id)
CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    match_id INT NOT NULL,
    from_user_id INT NOT NULL,
    content TEXT NOT NULL,
    seen BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    FOREIGN KEY (from_user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_match_id (match_id),
    INDEX idx_from_user_id (from_user_id),
    INDEX idx_created_at (created_at)
);

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    match_id INT,
    message TEXT NOT NULL,
    seen BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_seen (seen),
    INDEX idx_created_at (created_at DESC)
);

-- Returns table (for tracking successful reunions)
CREATE TABLE IF NOT EXISTS returns (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    finder_id INT NOT NULL,
    owner_id INT NOT NULL,
    photo_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (finder_id) REFERENCES users(id),
    FOREIGN KEY (owner_id) REFERENCES users(id)
);

-- Insert default admin user (password: admin123)
INSERT IGNORE INTO users (name, email, password_hash) 
VALUES ('Admin', 'admin@lostfound.com', '42540195');

-- Sample test data
INSERT IGNORE INTO users (name, email, password_hash) 
VALUES 
    ('Prem Parmar', 'prem@test.com', '42540195'),
    ('Jiya Singh', 'jiya@test.com', '42540195'),
    ('Raj Kumar', 'raj@test.com', '42540195');

-- Sample lost items
INSERT INTO lost_items (name, category, description, location, event_date, user_id) 
VALUES 
    ('Black Wallet', 'Documents', 'Black leather wallet with ID cards', 'Central Library', '2025-11-15', 2),
    ('iPhone 13', 'Electronics', 'Blue iPhone 13 with cracked screen', 'Coffee Shop', '2025-11-14', 2),
    ('House Keys', 'Keys', 'Keychain with 3 keys and red tag', 'Park Area', '2025-11-16', 3);

-- Sample found items
INSERT INTO found_items (name, category, description, location, event_date, user_id) 
VALUES 
    ('Wallet', 'Documents', 'Leather wallet found near entrance', 'Central Library', '2025-11-15', 3),
    ('Blue Phone', 'Electronics', 'iPhone with damaged screen', 'Coffee Shop Main Street', '2025-11-14', 4),
    ('Silver Watch', 'Other', 'Silver wristwatch', 'Shopping Mall', '2025-11-13', 4);
