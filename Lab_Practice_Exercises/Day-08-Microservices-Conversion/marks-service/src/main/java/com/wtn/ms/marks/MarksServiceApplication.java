package com.wtn.ms.marks;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class MarksServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MarksServiceApplication.class, args);
    }
}

@Entity
@Table(name = "marks")
class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private Long courseId;
    private double score;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}

interface MarksRepository extends JpaRepository<Marks, Long> {
    List<Marks> findByStudentId(Long studentId);
}

@Service
class MarksService {
    private final MarksRepository repo;
    MarksService(MarksRepository repo) { this.repo = repo; }
    List<Marks> findAll() { return repo.findAll(); }
    List<Marks> findByStudentId(Long studentId) { return repo.findByStudentId(studentId); }
    Marks save(Marks m) { return repo.save(m); }
    void delete(Long id) { repo.deleteById(id); }
}

@RestController
@RequestMapping("/api/marks")
class MarksController {
    private final MarksService service;
    MarksController(MarksService service) { this.service = service; }
    @GetMapping List<Marks> all() { return service.findAll(); }
    @GetMapping("/student/{studentId}") List<Marks> byStudent(@PathVariable Long studentId) { return service.findByStudentId(studentId); }
    @PostMapping Marks create(@RequestBody Marks m) { return service.save(m); }
    @DeleteMapping("/{id}") void delete(@PathVariable Long id) { service.delete(id); }
}
