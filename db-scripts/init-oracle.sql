-- Oracle Database Schema Script for Software Development Document Environment

-- Drop Tables if they exist (ignore errors in environment)
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE DOCUMENT_SECTION';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE DOCUMENT';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE SYSTEM_CONFIG';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP TABLE APP_USER';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- Drop Sequences if they exist
BEGIN
   EXECUTE IMMEDIATE 'DROP SEQUENCE SYSTEM_CONFIG_SEQ';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP SEQUENCE APP_USER_SEQ';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP SEQUENCE DOCUMENT_SEQ';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
   EXECUTE IMMEDIATE 'DROP SEQUENCE DOCUMENT_SECTION_SEQ';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/

-- Create Sequences
CREATE SEQUENCE SYSTEM_CONFIG_SEQ START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE APP_USER_SEQ START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE DOCUMENT_SEQ START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE DOCUMENT_SECTION_SEQ START WITH 1 INCREMENT BY 1;

-- Create SYSTEM_CONFIG table
CREATE TABLE SYSTEM_CONFIG (
    id NUMBER(19) PRIMARY KEY,
    config_key VARCHAR2(100) UNIQUE NOT NULL,
    config_value VARCHAR2(4000) NOT NULL
);

-- Create APP_USER table
CREATE TABLE APP_USER (
    id NUMBER(19) PRIMARY KEY,
    username VARCHAR2(100) UNIQUE NOT NULL,
    password VARCHAR2(255) NOT NULL,
    role VARCHAR2(50) NOT NULL,
    email VARCHAR2(255),
    phone VARCHAR2(50),
    locked NUMBER(1) DEFAULT 0 CHECK (locked IN (0, 1)),
    failed_attempts NUMBER(10) DEFAULT 0,
    otp_secret VARCHAR2(50),
    otp_verified NUMBER(1) DEFAULT 0 CHECK (otp_verified IN (0, 1)),
    password_expired NUMBER(1) DEFAULT 0 CHECK (password_expired IN (0, 1)),
    password_expiry_date TIMESTAMP NOT NULL
);

-- Create DOCUMENT table
CREATE TABLE DOCUMENT (
    id NUMBER(19) PRIMARY KEY,
    filename VARCHAR2(255) NOT NULL,
    title VARCHAR2(255) NOT NULL,
    description VARCHAR2(1000),
    version_number VARCHAR2(50) NOT NULL,
    document_code VARCHAR2(100) NOT NULL,
    phase VARCHAR2(100) NOT NULL,
    maker_username VARCHAR2(100) NOT NULL,
    checker_username VARCHAR2(100),
    status VARCHAR2(50) DEFAULT 'PENDING' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    approved_at TIMESTAMP,
    checker_remarks VARCHAR2(1000)
);

-- Create DOCUMENT_SECTION table
CREATE TABLE DOCUMENT_SECTION (
    id NUMBER(19) PRIMARY KEY,
    document_id NUMBER(19) NOT NULL,
    section_title VARCHAR2(255) NOT NULL,
    section_content CLOB NOT NULL,
    display_order NUMBER(10) NOT NULL,
    CONSTRAINT fk_doc_section_doc FOREIGN KEY (document_id) REFERENCES DOCUMENT (id) ON DELETE CASCADE
);

-- Seed initial configuration metadata (SystemConfig default values)
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'app_name', 'Software Development Document Environment');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'version', '3.1.2');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'release', 'Release 2026.1');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'default_doc_title', 'SDLC Phase Artifact');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'default_doc_desc', 'Automatically parsed phase document deliverable.');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'default_doc_version', 'V1.0.0');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'default_doc_code', 'SDLC-DEL-DEFAULT');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'watcher_folder_path', 'uploads');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'ldap_enabled', 'false');
INSERT INTO SYSTEM_CONFIG (id, config_key, config_value) VALUES (SYSTEM_CONFIG_SEQ.NEXTVAL, 'active_handlers', 'docx,xlsx,pptx,xml,txt');

-- Seed Default Users (Admin, Maker, Checker)
-- Passwords BCrypt hashed for 'password'
INSERT INTO APP_USER (id, username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES (APP_USER_SEQ.NEXTVAL, 'admin', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'ADMIN', 'admin@cth.com', '+123456789', 0, 0, 1, 0, TIMESTAMP '2027-01-01 00:00:00');

INSERT INTO APP_USER (id, username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES (APP_USER_SEQ.NEXTVAL, 'maker', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'MAKER', 'maker@cth.com', '+123456780', 0, 0, 1, 0, TIMESTAMP '2027-01-01 00:00:00');

INSERT INTO APP_USER (id, username, password, role, email, phone, locked, failed_attempts, otp_verified, password_expired, password_expiry_date)
VALUES (APP_USER_SEQ.NEXTVAL, 'checker', '$2a$10$X5vHox1v8Oq3N/9uWjGqE.e8qg1X952Csnm3v7zFhP3i2UvX6I4uW', 'CHECKER', 'checker@cth.com', '+123456781', 0, 0, 1, 0, TIMESTAMP '2027-01-01 00:00:00');

COMMIT;
