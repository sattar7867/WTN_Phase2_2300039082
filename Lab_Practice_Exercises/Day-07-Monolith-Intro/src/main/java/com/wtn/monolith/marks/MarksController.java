package com.wtn.monolith.marks;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity
class Marks {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private Long courseId;
    private double score;
    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}

interface MarksRepository extends JpaRepository<Marks, Long> {}

@RestController
@RequestMapping("/api/marks")
public class MarksController {
    private final MarksRepository repo;
    public MarksController(MarksRepository repo) { this.repo = repo; }
    @GetMapping public List<Marks> getAll() { return repo.findAll(); }
    @PostMapping public Marks create(@RequestBody Marks m) { return repo.save(m); }
}
