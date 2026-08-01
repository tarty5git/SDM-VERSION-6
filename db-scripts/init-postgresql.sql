-- PostgreSQL Database Schema Script for Software Development Document Environment

-- Drop Tables if they exist
DROP TABLE IF EXISTS DOCUMENT_SECTION CASCADE;
DROP TABLE IF EXISTS DOCUMENT CASCADE;
DROP TABLE IF EXISTS SYSTEM_CONFIG CASCADE;
DROP TABLE IF EXISTS APP_USER CASCADE;

-- Create SYSTEM_CONFIG table
CREATE TABLE SYSTEM_CONFIG (
    id BIGSERIAL PRIMARY KEY,
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value TEXT NOT NULL
);

-- Create APP_USER table
CREATE TABLE APP_USER (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(50),
    locked BOOLEAN DEFAULT FALSE,
    failed_attempts INT DEFAULT 0,
    otp_secret VARCHAR(50),
    otp_verified BOOLEAN DEFAULT FALSE,
    password_expired BOOLEAN DEFAULT FALSE,
    password_expiry_date TIMESTAMP NOT NULL
);

-- Create DOCUMENT table
CREATE TABLE DOCUMENT (
    id BIGSERIAL PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    version_number VARCHAR(50) NOT NULL,
    document_code VARCHAR(100) NOT NULL,
    phase VARCHAR(100) NOT NULL,
    maker_username VARCHAR(100) NOT NULL,
    checker_username VARCHAR(100),
    status VARCHAR(50) DEFAULT 'PENDING' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    approved_at TIMESTAMP,
    checker_remarks TEXT
);

-- Create DOCUMENT_SECTION table
CREATE TABLE DOCUMENT_SECTION (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL,
    section_title VARCHAR(255) NOT NULL,
    section_content TEXT NOT NULL,
    display_order INT NOT NULL,
    CONSTRAINT fk_doc_section_doc FOREIGN KEY (document_id) REFERENCES DOCUMENT (id) ON DELETE CASCADE
);

-- Seed initial configurations
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('app_name', 'Software Development Document Environment');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('version', '3.1.2');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('release', 'Release 2026.1');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_title', 'SDLC Phase Artifact');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_desc', 'Automatically parsed phase document deliverable.');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_version', 'V1.0.0');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_code', 'SDLC-DEL-DEFAULT');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('watcher_folder_path', 'uploads');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('ldap_enabled', 'false');
INSERT INTO SYSTEM_CONFIG (config_key, config_value) VALUES ('active_handlers', 'docx,xlsx,pptx,xml,txt');

-- Seed Default Users (Admin, Maker, Checker)
-- Passwords BCrypt hashed for 'password'
INSERT INTO APP_USER (username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES ('admin', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'ADMIN', 'admin@cth.com', '+123456789', FALSE, 0, TRUE, FALSE, '2027-01-01 00:00:00');

INSERT INTO APP_USER (username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES ('maker', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'MAKER', 'maker@cth.com', '+123456780', FALSE, 0, TRUE, FALSE, '2027-01-01 00:00:00');

INSERT INTO APP_USER (username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES ('checker', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'CHECKER', 'checker@cth.com', '+123456781', FALSE, 0, TRUE, FALSE, '2027-01-01 00:00:00');
