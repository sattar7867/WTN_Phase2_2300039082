package com.university.placement.application.client;

import com.university.placement.application.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Map;

@FeignClient(name = "ELIGIBILITY-SERVICE")
public interface EligibilityClient {
    @GetMapping("/api/eligibility/check")
    ApiResponse<Map<String, Object>> checkEligibility(
            @RequestParam("studentId") Long studentId,
            @RequestParam("driveId") Long driveId);
}
