package com.university.placement.drive.client;

import com.university.placement.drive.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "STUDENT-SERVICE")
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    ApiResponse<Map<String, Object>> getStudentById(@PathVariable("id") Long id);

    @PatchMapping("/api/students/{id}/placement-status")
    ApiResponse<Map<String, Object>> updatePlacementStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> body);

    @GetMapping("/api/students/stats")
    ApiResponse<Map<String, Object>> getStudentStats();
}
