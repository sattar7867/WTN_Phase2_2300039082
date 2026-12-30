package com.university.placement.eligibility.client;

import com.university.placement.eligibility.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@FeignClient(name = "STUDENT-SERVICE")
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    ApiResponse<Map<String, Object>> getStudentById(@PathVariable("id") Long id);

    @GetMapping("/api/students/eligible")
    ApiResponse<List<Map<String, Object>>> filterEligibleStudents(
            @RequestParam(value = "minCgpa", required = false) BigDecimal minCgpa,
            @RequestParam(value = "branches", required = false) List<String> branches,
            @RequestParam(value = "maxBacklogs", required = false) Integer maxBacklogs);
}
