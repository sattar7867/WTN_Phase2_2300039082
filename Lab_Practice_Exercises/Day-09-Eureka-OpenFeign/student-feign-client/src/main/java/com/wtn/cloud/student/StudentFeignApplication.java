package com.wtn.cloud.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@EnableFeignClients
public class StudentFeignApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentFeignApplication.class, args);
    }
}

@FeignClient(name = "course-service")
interface CourseClient {
    @GetMapping("/api/courses")
    List<Map<String, Object>> getAllCourses();
}

@FeignClient(name = "marks-service")
interface MarksClient {
    @GetMapping("/api/marks/student/{studentId}")
    List<Map<String, Object>> getMarksByStudent(@PathVariable("studentId") Long studentId);
}

@RestController
@RequestMapping("/api/students")
class StudentAggregateController {
    private final CourseClient courseClient;
    private final MarksClient marksClient;

    StudentAggregateController(CourseClient courseClient, MarksClient marksClient) {
        this.courseClient = courseClient;
        this.marksClient = marksClient;
    }

    @GetMapping("/{id}/summary")
    public Map<String, Object> getStudentSummary(@PathVariable Long id) {
        return Map.of(
            "studentId", id,
            "courses", courseClient.getAllCourses(),
            "marks", marksClient.getMarksByStudent(id)
        );
    }
}
