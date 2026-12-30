package com.wtn.ms.course;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class CourseServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }
}

@Entity
@Table(name = "courses")
class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String courseCode;
    private String title;
    private int credits;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
}

interface CourseRepository extends JpaRepository<Course, Long> {}

@Service
class CourseService {
    private final CourseRepository repo;
    CourseService(CourseRepository repo) { this.repo = repo; }
    List<Course> findAll() { return repo.findAll(); }
    Course findById(Long id) { return repo.findById(id).orElseThrow(); }
    Course save(Course c) { return repo.save(c); }
    void delete(Long id) { repo.deleteById(id); }
}

@RestController
@RequestMapping("/api/courses")
class CourseController {
    private final CourseService service;
    CourseController(CourseService service) { this.service = service; }
    @GetMapping List<Course> all() { return service.findAll(); }
    @GetMapping("/{id}") Course byId(@PathVariable Long id) { return service.findById(id); }
    @PostMapping Course create(@RequestBody Course c) { return service.save(c); }
    @DeleteMapping("/{id}") void delete(@PathVariable Long id) { service.delete(id); }
}
