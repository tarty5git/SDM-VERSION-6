-- SQL Server Database Schema Script for Software Development Document Environment

-- Drop Tables if they exist
IF OBJECT_ID('dbo.DOCUMENT_SECTION', 'U') IS NOT NULL DROP TABLE dbo.DOCUMENT_SECTION;
IF OBJECT_ID('dbo.DOCUMENT', 'U') IS NOT NULL DROP TABLE dbo.DOCUMENT;
IF OBJECT_ID('dbo.SYSTEM_CONFIG', 'U') IS NOT NULL DROP TABLE dbo.SYSTEM_CONFIG;
IF OBJECT_ID('dbo.APP_USER', 'U') IS NOT NULL DROP TABLE dbo.APP_USER;

-- Create SYSTEM_CONFIG table
CREATE TABLE dbo.SYSTEM_CONFIG (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    config_key NVARCHAR(100) UNIQUE NOT NULL,
    config_value NVARCHAR(MAX) NOT NULL
);

-- Create APP_USER table
CREATE TABLE dbo.APP_USER (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(100) UNIQUE NOT NULL,
    password NVARCHAR(255) NOT NULL,
    role NVARCHAR(50) NOT NULL,
    email NVARCHAR(255),
    phone NVARCHAR(50),
    locked BIT DEFAULT 0,
    failed_attempts INT DEFAULT 0,
    otp_secret NVARCHAR(50),
    otp_verified BIT DEFAULT 0,
    password_expired BIT DEFAULT 0,
    password_expiry_date DATETIME2 NOT NULL
);

-- Create DOCUMENT table
CREATE TABLE dbo.DOCUMENT (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    filename NVARCHAR(255) NOT NULL,
    title NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX),
    version_number NVARCHAR(50) NOT NULL,
    document_code NVARCHAR(100) NOT NULL,
    phase NVARCHAR(100) NOT NULL,
    maker_username NVARCHAR(100) NOT NULL,
    checker_username NVARCHAR(100),
    status NVARCHAR(50) DEFAULT 'PENDING' NOT NULL,
    created_at DATETIME2 DEFAULT CURRENT_TIMESTAMP NOT NULL,
    approved_at DATETIME2,
    checker_remarks NVARCHAR(MAX)
);

-- Create DOCUMENT_SECTION table
CREATE TABLE dbo.DOCUMENT_SECTION (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    document_id BIGINT NOT NULL,
    section_title NVARCHAR(255) NOT NULL,
    section_content NVARCHAR(MAX) NOT NULL,
    display_order INT NOT NULL,
    CONSTRAINT fk_doc_section_doc FOREIGN KEY (document_id) REFERENCES dbo.DOCUMENT (id) ON DELETE CASCADE
);

-- Seed initial configurations
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('app_name', 'Software Development Document Environment');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('version', '3.1.2');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('release', 'Release 2026.1');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_title', 'SDLC Phase Artifact');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_desc', 'Automatically parsed phase document deliverable.');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_version', 'V1.0.0');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('default_doc_code', 'SDLC-DEL-DEFAULT');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('watcher_folder_path', 'uploads');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('ldap_enabled', 'false');
INSERT INTO dbo.SYSTEM_CONFIG (config_key, config_value) VALUES ('active_handlers', 'docx,xlsx,pptx,xml,txt');

-- Seed Default Users (Admin, Maker, Checker)
-- Passwords BCrypt hashed for 'password'
INSERT INTO dbo.APP_USER (username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES ('admin', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'ADMIN', 'admin@cth.com', '+123456789', 0, 0, 1, 0, '2027-01-01 00:00:00');

INSERT INTO dbo.APP_USER (username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES ('maker', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'MAKER', 'maker@cth.com', '+123456780', 0, 0, 1, 0, '2027-01-01 00:00:00');

INSERT INTO dbo.APP_USER (username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES ('checker', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'CHECKER', 'checker@cth.com', '+123456781', 0, 0, 1, 0, '2027-01-01 00:00:00');
