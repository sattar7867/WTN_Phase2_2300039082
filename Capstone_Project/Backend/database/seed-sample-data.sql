-- =====================================================================
-- Optional Sample Seed Data for Quick Demonstration
-- Run AFTER database/init-databases.sql
-- Default Admin is auto-seeded by auth-service: admin@university.edu / Admin@123
-- =====================================================================

USE placement_student_db;
INSERT IGNORE INTO students
    (roll_number, full_name, email, phone, branch, semester, graduation_year, cgpa, tenth_percentage, twelfth_percentage, active_backlogs, skills, resume_url, placement_status, created_at, updated_at)
VALUES
    ('CS2023001', 'Aarav Sharma', 'aarav.sharma@university.edu', '9876543210', 'CSE', 7, 2027, 8.65, 92.50, 90.20, 0, 'Java, Spring Boot, MySQL, React, DSA', 'https://resume.university.edu/aarav', 'UNPLACED', NOW(), NOW()),
    ('IT2023002', 'Priya Nair', 'priya.nair@university.edu', '9876543211', 'IT', 7, 2027, 7.80, 88.00, 86.50, 0, 'Python, SQL, Spring Boot, Docker', 'https://resume.university.edu/priya', 'UNPLACED', NOW(), NOW()),
    ('EC2023003', 'Rohan Verma', 'rohan.verma@university.edu', '9876543212', 'ECE', 7, 2027, 6.40, 79.00, 76.00, 2, 'C++, Embedded Systems, IoT', 'https://resume.university.edu/rohan', 'UNPLACED', NOW(), NOW()),
    ('CS2023004', 'Ananya Reddy', 'ananya.reddy@university.edu', '9876543213', 'CSE', 7, 2027, 9.10, 95.00, 94.00, 0, 'Java, Microservices, AWS, Kubernetes', 'https://resume.university.edu/ananya', 'UNPLACED', NOW(), NOW());

USE placement_company_db;
INSERT IGNORE INTO companies
    (company_name, industry, website, headquarters, description, hr_name, hr_email, hr_phone, verification_status, created_at, updated_at)
VALUES
    ('TechNova Solutions', 'Software & Cloud', 'https://technova.example.com', 'Bengaluru', 'Enterprise SaaS and cloud engineering company', 'Meera Kapoor', 'hr@technova.example.com', '9811122233', 'APPROVED', NOW(), NOW()),
    ('FinCore Analytics', 'FinTech', 'https://fincore.example.com', 'Hyderabad', 'Data engineering and quantitative fintech platform', 'Vikram Mehta', 'careers@fincore.example.com', '9811122244', 'APPROVED', NOW(), NOW());
