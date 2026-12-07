-- =============================================================
-- CareBridge: Hospital & Lab Network
-- Database schema + sample data (MySQL 8)
-- Runs automatically the first time the Docker container starts.
-- You can also run it manually in MySQL Workbench to reset data.
-- =============================================================

CREATE DATABASE IF NOT EXISTS carebridge_db;
USE carebridge_db;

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

-- ---------------------------------------------------------------
-- Sample data
-- ---------------------------------------------------------------
INSERT INTO enterprise (id, name, type, address) VALUES
 (1, 'City General Hospital',      'HOSPITAL', '100 Queen St W, Toronto'),
 (2, 'Precision Diagnostics Lab',  'LAB',      '25 King St E, Toronto'),
 (3, 'Metro Pathology Lab',        'LAB',      '880 Bay St, Toronto');

-- Passwords are stored as SHA-256 hashes (the Java app hashes the same way)
INSERT INTO user_account (id, username, password_hash, full_name, email, role, enterprise_id) VALUES
 (1, 'hadmin',    SHA2('admin123', 256),  'Grace Wilson',     'grace.wilson@citygeneral.ca', 'HOSPITAL_ADMIN', 1),
 (2, 'doctor1',   SHA2('doctor123', 256), 'Dr. Sarah Lee',    'sarah.lee@citygeneral.ca',    'DOCTOR',         1),
 (3, 'doctor2',   SHA2('doctor123', 256), 'Dr. James Patel',  'james.patel@citygeneral.ca',  'DOCTOR',         1),
 (4, 'labadmin',  SHA2('admin123', 256),  'Olivia Martin',    'olivia@precisionlab.ca',      'LAB_ADMIN',      2),
 (5, 'labtech1',  SHA2('tech123', 256),   'Daniel Kim',       'daniel@precisionlab.ca',      'LAB_TECHNICIAN', 2),
 (6, 'labtech2',  SHA2('tech123', 256),   'Priya Sharma',     'priya@precisionlab.ca',       'LAB_TECHNICIAN', 2),
 (7, 'labadmin2', SHA2('admin123', 256),  'Henry Clarke',     'henry@metropath.ca',          'LAB_ADMIN',      3),
 (8, 'labtech3',  SHA2('tech123', 256),   'Lucas Moreau',     'lucas@metropath.ca',          'LAB_TECHNICIAN', 3);

INSERT INTO patient (id, full_name, age, gender, phone, doctor_id, hospital_id) VALUES
 (1, 'Emily Johnson',  34, 'Female', '416-555-0101', 2,    1),
 (2, 'Michael Chen',   52, 'Male',   '416-555-0102', 2,    1),
 (3, 'Aisha Khan',     27, 'Female', '416-555-0103', 3,    1),
 (4, 'Robert Brown',   61, 'Male',   '416-555-0104', NULL, 1),
 (5, 'Sofia Martinez', 45, 'Female', '416-555-0105', NULL, 1);

INSERT INTO work_request
 (id, request_type, status, sender_id, receiver_id, receiver_enterprise_id, receiver_role,
  patient_id, parent_request_id, test_type, priority, item_name, quantity, message, result_text, resolved_at) VALUES
 (1, 'PATIENT_ASSIGNMENT', 'ACCEPTED',    1, 2,    1, 'DOCTOR',         1, NULL, NULL, NULL, NULL, NULL, 'Routine check-up', NULL, NOW()),
 (2, 'PATIENT_ASSIGNMENT', 'ACCEPTED',    1, 2,    1, 'DOCTOR',         2, NULL, NULL, NULL, NULL, NULL, 'High blood pressure follow-up', NULL, NOW()),
 (3, 'PATIENT_ASSIGNMENT', 'ACCEPTED',    1, 3,    1, 'DOCTOR',         3, NULL, NULL, NULL, NULL, NULL, 'Fatigue and weight changes', NULL, NOW()),
 (4, 'PATIENT_ASSIGNMENT', 'PENDING',     1, 3,    1, 'DOCTOR',         4, NULL, NULL, NULL, NULL, NULL, 'New patient with chest pain', NULL, NULL),
 (5, 'LAB_TEST',           'PENDING',     2, NULL, 2, 'LAB_TECHNICIAN', 1, NULL, 'Complete Blood Count (CBC)', 'Routine', NULL, NULL, 'Annual check-up', NULL, NULL),
 (6, 'LAB_TEST',           'IN_PROGRESS', 2, 5,    2, 'LAB_TECHNICIAN', 2, NULL, 'Lipid Panel', 'Urgent', NULL, NULL, 'Patient is fasting', NULL, NULL),
 (7, 'LAB_TEST',           'COMPLETED',   3, 5,    2, 'LAB_TECHNICIAN', 3, NULL, 'Thyroid Panel (TSH)', 'Routine', NULL, NULL, 'Check thyroid function', 'TSH: 2.1 mIU/L (normal range 0.4 - 4.0)', NOW()),
 (8, 'TEST_RESULT',        'PENDING',     5, 3,    1, 'DOCTOR',         3, 7,    'Thyroid Panel (TSH)', NULL, NULL, NULL, NULL, 'TSH: 2.1 mIU/L (normal range 0.4 - 4.0)', NULL),
 (9, 'EQUIPMENT',          'PENDING',     5, NULL, 2, 'LAB_ADMIN',      NULL, NULL, NULL, NULL, 'Reagent Kit', 5, 'Running low on CBC reagents', NULL, NULL);
