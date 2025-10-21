-- Call Center Management System Database Schema
-- MySQL Database Setup

-- Drop database if exists and create new one
DROP DATABASE IF EXISTS ccms_db;
CREATE DATABASE ccms_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- Create user and grant privileges
CREATE USER 'ccms_user'@'localhost' IDENTIFIED BY 'ccms_password';
GRANT ALL PRIVILEGES ON ccms_db.* TO 'ccms_user'@'localhost';
FLUSH PRIVILEGES;

-- Use the database
USE ccms_db;

-- Users table (for authentication)
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role ENUM('AGENT', 'ADMIN', 'SUPERVISOR') NOT NULL DEFAULT 'AGENT',
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL DEFAULT NULL,
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role)
);

-- Agents table (extends users for agent-specific data)
CREATE TABLE agents (
    agent_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    employee_id VARCHAR(20) NOT NULL UNIQUE,
    department VARCHAR(50),
    supervisor_id INT,
    status ENUM('AVAILABLE', 'BUSY', 'BREAK', 'OFFLINE') NOT NULL DEFAULT 'AVAILABLE',
    skill_level INT NOT NULL DEFAULT 1,
    hire_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (supervisor_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_employee_id (employee_id),
    INDEX idx_status (status),
    INDEX idx_department (department),
    CHECK (skill_level BETWEEN 1 AND 10)
);

-- Calls table (call logging and management)
CREATE TABLE calls (
    call_id INT AUTO_INCREMENT PRIMARY KEY,
    agent_id INT,
    customer_phone VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100),
    call_type ENUM('INBOUND', 'OUTBOUND') NOT NULL,
    call_direction VARCHAR(10) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    duration INT, -- in seconds
    status ENUM('ACTIVE', 'COMPLETED', 'MISSED', 'TRANSFERRED') NOT NULL DEFAULT 'COMPLETED',
    notes TEXT,
    recording_path VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (agent_id) REFERENCES agents(agent_id) ON DELETE SET NULL,
    INDEX idx_agent_start_time (agent_id, start_time),
    INDEX idx_customer_phone (customer_phone),
    INDEX idx_call_type (call_type),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
);

-- Schedules table (agent scheduling)
CREATE TABLE schedules (
    schedule_id INT AUTO_INCREMENT PRIMARY KEY,
    agent_id INT NOT NULL,
    shift_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    break_duration INT DEFAULT 30, -- in minutes
    status ENUM('SCHEDULED', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    notes TEXT,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (agent_id) REFERENCES agents(agent_id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    INDEX idx_agent_date (agent_id, shift_date),
    INDEX idx_shift_date (shift_date),
    UNIQUE KEY unique_agent_shift (agent_id, shift_date)
);

-- Performance Metrics table
CREATE TABLE performance_metrics (
    metric_id INT AUTO_INCREMENT PRIMARY KEY,
    agent_id INT NOT NULL,
    date DATE NOT NULL,
    total_calls INT NOT NULL DEFAULT 0,
    completed_calls INT NOT NULL DEFAULT 0,
    total_talk_time INT NOT NULL DEFAULT 0, -- in seconds
    average_call_duration DECIMAL(10, 2) DEFAULT 0.00,
    success_rate DECIMAL(5, 2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (agent_id) REFERENCES agents(agent_id) ON DELETE CASCADE,
    INDEX idx_agent_date (agent_id, date),
    INDEX idx_date (date),
    UNIQUE KEY unique_agent_date_metric (agent_id, date)
);

-- Sample Data Insertion

-- Insert sample users
INSERT INTO users (username, password_hash, email, role, first_name, last_name, phone) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye', 'admin@ccms.com', 'ADMIN', 'System', 'Administrator', '+1234567890'),
('john.doe', '$2a$10$N9qo8uLOickgx2ZMRZoMye', 'john.doe@ccms.com', 'AGENT', 'John', 'Doe', '+1234567891'),
('jane.smith', '$2a$10$N9qo8uLOickgx2ZMRZoMye', 'jane.smith@ccms.com', 'AGENT', 'Jane', 'Smith', '+1234567892');

-- Insert sample agents
INSERT INTO agents (user_id, employee_id, department, hire_date) VALUES
(2, 'EMP001', 'Customer Service', '2024-01-15'),
(3, 'EMP002', 'Technical Support', '2024-02-01');

-- Create Views for reporting

-- Agent Performance View
CREATE VIEW agent_performance_view AS
SELECT 
    a.agent_id,
    u.first_name,
    u.last_name,
    a.employee_id,
    a.department,
    pm.date,
    pm.total_calls,
    pm.completed_calls,
    pm.average_call_duration,
    pm.success_rate,
    a.status
FROM agents a
JOIN users u ON a.user_id = u.user_id
LEFT JOIN performance_metrics pm ON a.agent_id = pm.agent_id;

-- Daily Call Summary View
CREATE VIEW daily_call_summary AS
SELECT 
    DATE(start_time) as call_date,
    COUNT(*) as total_calls,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed_calls,
    COUNT(CASE WHEN call_type = 'INBOUND' THEN 1 END) as inbound_calls,
    COUNT(CASE WHEN call_type = 'OUTBOUND' THEN 1 END) as outbound_calls,
    AVG(duration) as average_duration
FROM calls
GROUP BY DATE(start_time);

-- Stored Procedures

DELIMITER //

-- Procedure to update agent status
CREATE PROCEDURE UpdateAgentStatus(
    IN p_agent_id INT,
    IN p_status VARCHAR(20)
)
BEGIN
    UPDATE agents 
    SET status = p_status, 
        updated_at = CURRENT_TIMESTAMP 
    WHERE agent_id = p_agent_id;
END //

-- Procedure to log a call
CREATE PROCEDURE LogCall(
    IN p_agent_id INT,
    IN p_customer_phone VARCHAR(20),
    IN p_customer_name VARCHAR(100),
    IN p_call_type VARCHAR(10),
    IN p_call_direction VARCHAR(10),
    IN p_notes TEXT
)
BEGIN
    DECLARE call_start TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
    
    INSERT INTO calls (
        agent_id, customer_phone, customer_name, 
        call_type, call_direction, start_time, notes
    ) VALUES (
        p_agent_id, p_customer_phone, p_customer_name,
        p_call_type, p_call_direction, call_start, p_notes
    );
    
    -- Update agent status to BUSY
    IF p_agent_id IS NOT NULL THEN
        UPDATE agents SET status = 'BUSY' WHERE agent_id = p_agent_id;
    END IF;
END //

-- Procedure to end a call
CREATE PROCEDURE EndCall(
    IN p_call_id INT,
    IN p_notes TEXT
)
BEGIN
    DECLARE v_agent_id INT;
    DECLARE v_start_time TIMESTAMP;
    DECLARE v_duration INT;
    
    -- Get call details
    SELECT agent_id, start_time INTO v_agent_id, v_start_time
    FROM calls WHERE call_id = p_call_id;
    
    -- Calculate duration
    SET v_duration = TIMESTAMPDIFF(SECOND, v_start_time, CURRENT_TIMESTAMP);
    
    -- Update call
    UPDATE calls 
    SET end_time = CURRENT_TIMESTAMP,
        duration = v_duration,
        status = 'COMPLETED',
        notes = CONCAT(IFNULL(notes, ''), ' ', IFNULL(p_notes, ''))
    WHERE call_id = p_call_id;
    
    -- Update agent status back to AVAILABLE
    UPDATE agents SET status = 'AVAILABLE' WHERE agent_id = v_agent_id;
    
    -- Update performance metrics
    INSERT INTO performance_metrics (agent_id, date, total_calls, completed_calls, total_talk_time)
    VALUES (v_agent_id, CURDATE(), 1, 1, v_duration)
    ON DUPLICATE KEY UPDATE 
        total_calls = VALUES(total_calls) + total_calls,
        completed_calls = VALUES(completed_calls) + completed_calls,
        total_talk_time = VALUES(total_talk_time) + total_talk_time,
        average_call_duration = total_talk_time / total_calls,
        success_rate = (completed_calls / total_calls) * 100;
END //

DELIMITER ;

-- Triggers for automatic updates

-- Trigger to update performance metrics after call completion
DELIMITER //
CREATE TRIGGER after_call_update
AFTER UPDATE ON calls
FOR EACH ROW
BEGIN
    IF NEW.status = 'COMPLETED' AND OLD.status != 'COMPLETED' THEN
        INSERT INTO performance_metrics (agent_id, date, total_calls, completed_calls, total_talk_time)
        VALUES (NEW.agent_id, DATE(NEW.start_time), 1, 1, IFNULL(NEW.duration, 0))
        ON DUPLICATE KEY UPDATE 
            total_calls = total_calls + 1,
            completed_calls = completed_calls + 1,
            total_talk_time = total_talk_time + IFNULL(NEW.duration, 0),
            average_call_duration = total_talk_time / total_calls,
            success_rate = (completed_calls / total_calls) * 100;
    END IF;
END //
DELIMITER ;