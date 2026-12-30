package com.university.placement.drive.client;

import com.university.placement.drive.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "APPLICATION-SERVICE")
public interface ApplicationClient {

    @PatchMapping("/api/applications/{id}/status")
    ApiResponse<Map<String, Object>> updateApplicationStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Object> body);

    @GetMapping("/api/applications/stats")
    ApiResponse<Map<String, Object>> getApplicationStats();
}
