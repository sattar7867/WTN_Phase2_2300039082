package com.university.placement.drive.client;

import com.university.placement.drive.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "COMPANY-SERVICE")
public interface CompanyClient {

    @GetMapping("/api/companies/{id}")
    ApiResponse<Map<String, Object>> getCompanyById(@PathVariable("id") Long id);

    @GetMapping("/api/companies/stats")
    ApiResponse<Map<String, Object>> getCompanyStats();
}
