package com.wtn.jpa.advanced.config;

import com.wtn.jpa.advanced.entity.Address;
import com.wtn.jpa.advanced.entity.Course;
import com.wtn.jpa.advanced.entity.Department;
import com.wtn.jpa.advanced.entity.Student;
import com.wtn.jpa.advanced.repository.CourseRepository;
import com.wtn.jpa.advanced.repository.DepartmentRepository;
import com.wtn.jpa.advanced.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(StudentRepository students, DepartmentRepository departments, CourseRepository courses) {
        return args -> {
            if (students.count() > 0 || departments.count() > 0 || courses.count() > 0) {
                return;
            }
            Department cse = departments.save(new Department("CSE"));
            Department ece = departments.save(new Department("ECE"));
            Course java = courses.save(new Course("CS101", "Java Full Stack", 4));
            Course react = courses.save(new Course("CS102", "React JS", 3));

            students.save(student("Aarav Sharma", "aarav@example.com", 88.5, cse, "Vijayawada", java));
            students.save(student("Priya Reddy", "priya@example.com", 92.0, ece, "Guntur", react));
            students.save(student("Rohan Patel", "rohan@example.com", 76.0, cse, "Hyderabad", java));
        };
    }

    private static Student student(String name, String email, double marks, Department department,
                                   String city, Course course) {
        Student s = new Student();
        s.setStudentName(name);
        s.setEmail(email);
        s.setMarks(marks);
        s.setDepartment(department);
        s.setAddress(new Address("MG Road", city, city.equals("Hyderabad") ? "Telangana" : "Andhra Pradesh", "520001"));
        s.getCourses().add(course);
        return s;
    }
}
