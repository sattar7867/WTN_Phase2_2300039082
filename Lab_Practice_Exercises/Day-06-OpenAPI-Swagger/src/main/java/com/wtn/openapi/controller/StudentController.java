package com.wtn.openapi.controller;

import com.wtn.openapi.model.Student;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
@Tag(name = "Student Controller", description = "CRUD operations for managing students")
public class StudentController {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    public StudentController() {
        long id = seq.getAndIncrement();
        store.put(id, new Student(id, "Aarav Sharma", "CSE", "aarav.sharma@example.com", 88.5));
    }

    @Operation(summary = "Get all students", description = "Retrieves the list of all registered students.")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved student list")
    @GetMapping
    public List<Student> getAll() {
        return new ArrayList<>(store.values());
    }

    @Operation(summary = "Get student by ID", description = "Retrieves a single student record by its ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student found"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@Parameter(description = "ID of the student", example = "1") @PathVariable Long id) {
        Student s = store.get(id);
        return s == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
    }

    @Operation(summary = "Create a student", description = "Adds a new student record.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Student created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input payload")
    })
    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student student) {
        Long id = seq.getAndIncrement();
        student.setStudentId(id);
        store.put(id, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @Operation(summary = "Update a student", description = "Updates an existing student record by ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Student updated"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Student> update(@Parameter(description = "ID of student to update") @PathVariable Long id,
                                          @RequestBody Student updated) {
        if (!store.containsKey(id)) return ResponseEntity.notFound().build();
        updated.setStudentId(id);
        store.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a student", description = "Deletes a student record by ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Student deleted"),
        @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "ID of student to delete") @PathVariable Long id) {
        return store.remove(id) == null ? ResponseEntity.notFound().build() : ResponseEntity.noContent().build();
    }
}
