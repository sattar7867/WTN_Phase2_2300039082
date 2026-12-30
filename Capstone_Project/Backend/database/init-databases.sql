-- =====================================================================
-- University Placement Management System (UPMS) - Database Initialization
-- MySQL 8.0+
-- Note: Spring Boot services also use createDatabaseIfNotExist=true and
--       spring.jpa.hibernate.ddl-auto=update, so running this script is
--       recommended for clean explicit setup & DBA review.
-- =====================================================================

-- 1. Auth Service Database
CREATE DATABASE IF NOT EXISTS placement_auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_auth_db;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BIT(1) NOT NULL DEFAULT b'1',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB;

-- 2. Student Service Database
CREATE DATABASE IF NOT EXISTS placement_student_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_student_db;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    roll_number VARCHAR(30) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NULL,
    branch VARCHAR(50) NOT NULL,
    semester INT NOT NULL,
    graduation_year INT NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    tenth_percentage DECIMAL(5,2) NULL,
    twelfth_percentage DECIMAL(5,2) NULL,
    active_backlogs INT NOT NULL DEFAULT 0,
    skills TEXT NULL,
    resume_url VARCHAR(500) NULL,
    placement_status VARCHAR(20) NOT NULL DEFAULT 'UNPLACED',
    placed_company VARCHAR(150) NULL,
    offered_package_lpa DECIMAL(10,2) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_students_roll UNIQUE (roll_number),
    CONSTRAINT uk_students_email UNIQUE (email),
    CONSTRAINT uk_students_user UNIQUE (user_id)
) ENGINE=InnoDB;

-- 3. Company Service Database
CREATE DATABASE IF NOT EXISTS placement_company_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_company_db;

CREATE TABLE IF NOT EXISTS companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    company_name VARCHAR(150) NOT NULL,
    industry VARCHAR(100) NOT NULL,
    website VARCHAR(255) NULL,
    headquarters VARCHAR(150) NULL,
    description TEXT NULL,
    hr_name VARCHAR(120) NOT NULL,
    hr_email VARCHAR(150) NOT NULL,
    hr_phone VARCHAR(20) NULL,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_companies_name UNIQUE (company_name),
    CONSTRAINT uk_companies_hr_email UNIQUE (hr_email),
    CONSTRAINT uk_companies_user UNIQUE (user_id)
) ENGINE=InnoDB;

-- 4. Placement Service Database
CREATE DATABASE IF NOT EXISTS placement_drive_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_drive_db;

CREATE TABLE IF NOT EXISTS placement_drives (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    title VARCHAR(180) NOT NULL,
    job_role VARCHAR(120) NOT NULL,
    description TEXT NULL,
    package_lpa DECIMAL(10,2) NOT NULL,
    location VARCHAR(120) NOT NULL,
    min_cgpa DECIMAL(4,2) NOT NULL,
    allowed_branches VARCHAR(255) NOT NULL,
    max_backlogs INT NOT NULL DEFAULT 0,
    application_deadline DATE NOT NULL,
    drive_date DATE NOT NULL,
    openings INT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS test_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    application_id BIGINT NULL,
    test_type VARCHAR(30) NOT NULL,
    score DECIMAL(6,2) NOT NULL,
    max_score DECIMAL(6,2) NOT NULL,
    passing_score DECIMAL(6,2) NOT NULL,
    passed BIT(1) NOT NULL,
    remarks VARCHAR(500) NULL,
    evaluated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_test_drive_student_type UNIQUE (drive_id, student_id, test_type)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS interview_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    application_id BIGINT NULL,
    round_name VARCHAR(100) NOT NULL,
    interview_type VARCHAR(20) NOT NULL,
    scheduled_at DATETIME(6) NOT NULL,
    mode VARCHAR(20) NOT NULL DEFAULT 'ONLINE',
    meeting_link_or_venue VARCHAR(300) NOT NULL,
    interviewer_name VARCHAR(120) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    result VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    feedback VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS final_selections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drive_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    application_id BIGINT NULL,
    company_name VARCHAR(150) NOT NULL,
    job_role VARCHAR(120) NOT NULL,
    offered_package_lpa DECIMAL(10,2) NULL,
    status VARCHAR(20) NOT NULL,
    offer_letter_url VARCHAR(500) NULL,
    remarks VARCHAR(500) NULL,
    decided_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_selection_drive_student UNIQUE (drive_id, student_id)
) ENGINE=InnoDB;

-- 5. Eligibility Service Database
CREATE DATABASE IF NOT EXISTS placement_eligibility_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_eligibility_db;

CREATE TABLE IF NOT EXISTS eligibility_check_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    drive_id BIGINT NOT NULL,
    student_cgpa DECIMAL(4,2) NULL,
    required_min_cgpa DECIMAL(4,2) NULL,
    student_branch VARCHAR(50) NULL,
    allowed_branches VARCHAR(255) NULL,
    student_backlogs INT NULL,
    max_allowed_backlogs INT NULL,
    eligible BIT(1) NOT NULL,
    reasons VARCHAR(500) NULL,
    checked_at DATETIME(6) NOT NULL
) ENGINE=InnoDB;

-- 6. Application Service Database
CREATE DATABASE IF NOT EXISTS placement_application_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_application_db;

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    student_roll_number VARCHAR(30) NOT NULL,
    student_name VARCHAR(120) NOT NULL,
    student_email VARCHAR(150) NOT NULL,
    student_branch VARCHAR(50) NOT NULL,
    student_cgpa DECIMAL(4,2) NOT NULL,
    drive_id BIGINT NOT NULL,
    company_name VARCHAR(150) NOT NULL,
    drive_title VARCHAR(180) NOT NULL,
    job_role VARCHAR(120) NOT NULL,
    resume_url VARCHAR(500) NULL,
    cover_note VARCHAR(1000) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'APPLIED',
    remarks VARCHAR(500) NULL,
    applied_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT uk_app_student_drive UNIQUE (student_id, drive_id)
) ENGINE=InnoDB;

-- 7. Notification Service Database
CREATE DATABASE IF NOT EXISTS placement_notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE placement_notification_db;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NULL,
    user_id BIGINT NULL,
    recipient_email VARCHAR(150) NOT NULL,
    type VARCHAR(40) NOT NULL,
    reference_id BIGINT NULL,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    channel VARCHAR(20) NOT NULL DEFAULT 'IN_APP',
    read_status BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL,
    read_at DATETIME(6) NULL
) ENGINE=InnoDB;
