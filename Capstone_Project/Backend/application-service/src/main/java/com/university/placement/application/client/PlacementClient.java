package com.university.placement.application.client;

import com.university.placement.application.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Map;

@FeignClient(name = "PLACEMENT-SERVICE")
public interface PlacementClient {
    @GetMapping("/api/drives/{id}")
    ApiResponse<Map<String, Object>> getDriveById(@PathVariable("id") Long id);
}
