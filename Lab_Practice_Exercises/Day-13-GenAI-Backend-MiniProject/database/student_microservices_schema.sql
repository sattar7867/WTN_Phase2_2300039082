CREATE DATABASE IF NOT EXISTS student_ms_db;
CREATE DATABASE IF NOT EXISTS course_ms_db;
CREATE DATABASE IF NOT EXISTS marks_ms_db;

USE student_ms_db;
CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE
);

USE course_ms_db;
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    credits INT NOT NULL
);

USE marks_ms_db;
CREATE TABLE IF NOT EXISTS marks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    score DOUBLE NOT NULL CHECK (score BETWEEN 0 AND 100)
);

-- Sample SQL verification queries (GenAI Exercise 3)
SELECT department, COUNT(*) AS student_count FROM student_ms_db.students GROUP BY department;
SELECT * FROM marks_ms_db.marks WHERE score >= 85 ORDER BY score DESC;
SELECT m.student_id, AVG(m.score) AS avg_score FROM marks_ms_db.marks m GROUP BY m.student_id HAVING AVG(m.score) >= 75;
