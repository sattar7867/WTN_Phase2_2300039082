package com.wtn.jpa.advanced.controller;

import com.wtn.jpa.advanced.entity.Student;
import com.wtn.jpa.advanced.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentAdvancedController {

    private final StudentRepository studentRepository;

    public StudentAdvancedController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public Student create(@RequestBody Student student) {
        return studentRepository.save(student);
    }

    @GetMapping("/page")
    public Page<Student> getPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String dir) {
        Sort sort = dir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return studentRepository.findAll(pageable);
    }

    @GetMapping("/sorted/by-name")
    public List<Student> sortByName() {
        return studentRepository.findAll(Sort.by("studentName").ascending());
    }

    @GetMapping("/sorted/by-marks")
    public List<Student> sortByMarksDesc() {
        return studentRepository.findAll(Sort.by("marks").descending());
    }

    @GetMapping("/department/{dept}")
    public Page<Student> byDepartment(
            @PathVariable String dept,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return studentRepository.findByDepartment_NameIgnoreCase(dept, PageRequest.of(page, size, Sort.by("studentName")));
    }

    @GetMapping("/top-performers")
    public List<Student> topPerformers(@RequestParam(defaultValue = "85") double minMarks) {
        return studentRepository.findTopPerformers(minMarks);
    }

    @GetMapping("/department/{dept}/range")
    public List<Student> byDeptAndRange(@PathVariable String dept, @RequestParam double min, @RequestParam double max) {
        return studentRepository.findByDepartmentAndMarksRange(dept, min, max);
    }

    @GetMapping("/department/{dept}/average")
    public Map<String, Object> avgByDept(@PathVariable String dept) {
        Double avg = studentRepository.findAverageMarksByDepartment(dept);
        return Map.of("department", dept, "averageMarks", avg == null ? 0.0 : avg);
    }

    @GetMapping("/course/{code}")
    public List<Student> byCourse(@PathVariable String code) {
        return studentRepository.findStudentsEnrolledInCourse(code);
    }
}
