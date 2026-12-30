package com.wtn.ms.student;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class StudentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }
}

@Entity
@Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    private String studentName;
    private String department;
    private String email;
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

interface StudentRepository extends JpaRepository<Student, Long> {}

@Service
class StudentService {
    private final StudentRepository repo;
    StudentService(StudentRepository repo) { this.repo = repo; }
    List<Student> findAll() { return repo.findAll(); }
    Student findById(Long id) { return repo.findById(id).orElseThrow(); }
    Student save(Student s) { return repo.save(s); }
    void delete(Long id) { repo.deleteById(id); }
}

@RestController
@RequestMapping("/api/students")
class StudentController {
    private final StudentService service;
    StudentController(StudentService service) { this.service = service; }
    @GetMapping List<Student> all() { return service.findAll(); }
    @GetMapping("/{id}") Student byId(@PathVariable Long id) { return service.findById(id); }
    @PostMapping Student create(@RequestBody Student s) { return service.save(s); }
    @DeleteMapping("/{id}") void delete(@PathVariable Long id) { service.delete(id); }
}
