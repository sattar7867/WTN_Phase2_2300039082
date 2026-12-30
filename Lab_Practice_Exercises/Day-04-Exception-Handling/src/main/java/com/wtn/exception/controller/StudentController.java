package com.wtn.exception.controller;

import com.wtn.exception.exception.DuplicateStudentException;
import com.wtn.exception.exception.InvalidMarksException;
import com.wtn.exception.exception.StudentNotFoundException;
import com.wtn.exception.model.Student;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    @GetMapping
    public List<Student> getAll() {
        return new ArrayList<>(store.values());
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        Student s = store.get(id);
        if (s == null) {
            throw new StudentNotFoundException("Student not found with ID: " + id);
        }
        return s;
    }

    @PostMapping
    public ResponseEntity<Student> create(@Valid @RequestBody Student student) {
        if (student.getMarks() < 0 || student.getMarks() > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100. Received: " + student.getMarks());
        }
        boolean duplicate = store.values().stream()
                .anyMatch(s -> s.getEmail().equalsIgnoreCase(student.getEmail()));
        if (duplicate) {
            throw new DuplicateStudentException("Student already exists with email: " + student.getEmail());
        }
        Long id = seq.getAndIncrement();
        student.setStudentId(id);
        store.put(id, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @PutMapping("/{id}/marks")
    public Student updateMarks(@PathVariable Long id, @RequestParam double marks) {
        Student s = getById(id);
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100. Received: " + marks);
        }
        s.setMarks(marks);
        return s;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (store.remove(id) == null) {
            throw new StudentNotFoundException("Student not found with ID: " + id);
        }
        return ResponseEntity.noContent().build();
    }
}
