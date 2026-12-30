package com.university.placement.application.client;

import com.university.placement.application.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "STUDENT-SERVICE")
public interface StudentClient {
    @GetMapping("/api/students/{id}")
    ApiResponse<Map<String, Object>> getStudentById(@PathVariable("id") Long id);
}
