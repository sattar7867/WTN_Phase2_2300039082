package com.wtn.monolith.student;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    private String studentName;
    private String departmentName;
    private String email;
    public Long getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

interface StudentRepository extends JpaRepository<Student, Long> {}

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentRepository repo;
    public StudentController(StudentRepository repo) { this.repo = repo; }
    @GetMapping public List<Student> getAll() { return repo.findAll(); }
    @PostMapping public Student create(@RequestBody Student s) { return repo.save(s); }
}
