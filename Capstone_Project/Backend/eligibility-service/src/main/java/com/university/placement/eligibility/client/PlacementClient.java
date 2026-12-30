package com.university.placement.eligibility.client;

import com.university.placement.eligibility.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "PLACEMENT-SERVICE")
public interface PlacementClient {

    @GetMapping("/api/drives/{id}")
    ApiResponse<Map<String, Object>> getDriveById(@PathVariable("id") Long id);

    @GetMapping("/api/drives")
    ApiResponse<List<Map<String, Object>>> getDrivesByStatus(@RequestParam("status") String status);
}
