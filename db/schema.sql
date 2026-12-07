-- =============================================================
-- MediLink: Hospital & Lab Network
-- Database schema + sample data (MySQL 8)
-- Runs automatically the first time the Docker container starts.
-- You can also run it manually in MySQL Workbench to reset data.
-- =============================================================

CREATE DATABASE IF NOT EXISTS medilink_db;
USE medilink_db;

DROP TABLE IF EXISTS work_request;
DROP TABLE IF EXISTS patient;
DROP TABLE IF EXISTS user_account;
DROP TABLE IF EXISTS enterprise;

-- Enterprises taking part in the network (hospitals and labs)
CREATE TABLE enterprise (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    type       ENUM('HOSPITAL', 'LAB') NOT NULL,
    address    VARCHAR(200)
);

-- Login accounts. role decides which work area a user sees.
CREATE TABLE user_account (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(30)  NOT NULL UNIQUE,
    password_hash  CHAR(64)     NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100),
    role           VARCHAR(30)  NOT NULL,
    enterprise_id  INT          NOT NULL,
    created_at     TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_enterprise FOREIGN KEY (enterprise_id) REFERENCES enterprise(id)
);

-- Patients registered at a hospital
CREATE TABLE patient (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    age          INT          NOT NULL,
    gender       VARCHAR(10)  NOT NULL,
    phone        VARCHAR(20)  NOT NULL,
    doctor_id    INT          NULL,
    hospital_id  INT          NOT NULL,
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient_doctor   FOREIGN KEY (doctor_id)   REFERENCES user_account(id) ON DELETE SET NULL,
    CONSTRAINT fk_patient_hospital FOREIGN KEY (hospital_id) REFERENCES enterprise(id)
);

-- All work requests (single-table inheritance, request_type tells the subclass)
CREATE TABLE work_request (
    id                      INT AUTO_INCREMENT PRIMARY KEY,
    request_type            VARCHAR(30)  NOT NULL,   -- PATIENT_ASSIGNMENT, LAB_TEST, TEST_RESULT, EQUIPMENT
    status                  VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    sender_id               INT          NOT NULL,
    receiver_id             INT          NULL,       -- NULL = waiting in the role's queue
    receiver_enterprise_id  INT          NOT NULL,
    receiver_role           VARCHAR(30)  NOT NULL,
    patient_id              INT          NULL,
    parent_request_id       INT          NULL,       -- a TEST_RESULT points to its LAB_TEST
    test_type               VARCHAR(60),
    priority                VARCHAR(10),
    item_name               VARCHAR(100),
    quantity                INT,
    message                 VARCHAR(500),
    result_text             VARCHAR(1000),
    created_at              TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    resolved_at             TIMESTAMP    NULL,
    CONSTRAINT fk_wr_sender     FOREIGN KEY (sender_id)              REFERENCES user_account(id),
    CONSTRAINT fk_wr_receiver   FOREIGN KEY (receiver_id)            REFERENCES user_account(id) ON DELETE SET NULL,
    CONSTRAINT fk_wr_enterprise FOREIGN KEY (receiver_enterprise_id) REFERENCES enterprise(id),
    CONSTRAINT fk_wr_patient    FOREIGN KEY (patient_id)             REFERENCES patient(id) ON DELETE CASCADE,
    CONSTRAINT fk_wr_parent     FOREIGN KEY (parent_request_id)      REFERENCES work_request(id) ON DELETE CASCADE
);

