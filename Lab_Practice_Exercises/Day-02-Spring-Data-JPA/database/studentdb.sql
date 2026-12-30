CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    marks DOUBLE NOT NULL
);

INSERT INTO students (student_name, department, email, marks) VALUES
('Aarav Sharma', 'CSE', 'aarav@example.com', 88.5),
('Priya Reddy', 'ECE', 'priya@example.com', 92.0),
('Rohan Patel', 'CSE', 'rohan@example.com', 76.0),
('Sneha Iyer', 'IT', 'sneha@example.com', 84.5);

-- Verification queries
SELECT * FROM students;
SELECT * FROM students WHERE department = 'CSE';
SELECT * FROM students WHERE marks > 80;
