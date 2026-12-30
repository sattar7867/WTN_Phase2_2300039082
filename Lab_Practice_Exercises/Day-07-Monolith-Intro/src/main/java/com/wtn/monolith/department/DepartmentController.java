package com.wtn.monolith.department;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity
class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String headOfDepartment;
    public Department() {}
    public Department(String name, String headOfDepartment) { this.name = name; this.headOfDepartment = headOfDepartment; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getHeadOfDepartment() { return headOfDepartment; }
    public void setHeadOfDepartment(String headOfDepartment) { this.headOfDepartment = headOfDepartment; }
}

interface DepartmentRepository extends JpaRepository<Department, Long> {}

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentRepository repo;
    public DepartmentController(DepartmentRepository repo) { this.repo = repo; }
    @GetMapping public List<Department> getAll() { return repo.findAll(); }
    @PostMapping public Department create(@RequestBody Department d) { return repo.save(d); }
}
