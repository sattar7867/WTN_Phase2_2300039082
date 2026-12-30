package com.university.placement.drive.client;

import com.university.placement.drive.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "ELIGIBILITY-SERVICE")
public interface EligibilityClient {

    @GetMapping("/api/eligibility/drive/{driveId}/eligible-students")
    ApiResponse<List<Map<String, Object>>> getEligibleStudentsForDrive(@PathVariable("driveId") Long driveId);
}
