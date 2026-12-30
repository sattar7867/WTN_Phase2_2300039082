package com.wtn.resilience;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@SpringBootApplication
public class StudentResilienceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentResilienceApplication.class, args);
    }

    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

@Service
class CourseIntegrationService {
    private final RestTemplate restTemplate;

    CourseIntegrationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "courseServiceCB", fallbackMethod = "courseFallback")
    public Map<String, Object> fetchCoursesForStudent(Long studentId) {
        @SuppressWarnings("unchecked")
        List<Object> courses = restTemplate.getForObject("http://localhost:8082/api/courses", List.class);
        return Map.of("studentId", studentId, "source", "LIVE_COURSE_SERVICE", "courses", courses == null ? List.of() : courses);
    }

    public Map<String, Object> courseFallback(Long studentId, Throwable ex) {
        return Map.of(
                "studentId", studentId,
                "source", "FALLBACK_RESPONSE",
                "message", "Course Service is temporarily unavailable. Showing cached/default message.",
                "reason", ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage(),
                "courses", List.of()
        );
    }
}

@RestController
@RequestMapping("/api/students")
class ResilientStudentController {
    private final CourseIntegrationService service;
    ResilientStudentController(CourseIntegrationService service) { this.service = service; }

    @GetMapping("/{id}/courses")
    public Map<String, Object> getStudentCourses(@PathVariable Long id) {
        return service.fetchCoursesForStudent(id);
    }
}
