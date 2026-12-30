package com.university.placement.drive.client;

import com.university.placement.drive.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "NOTIFICATION-SERVICE")
public interface NotificationClient {

    @PostMapping("/api/notifications")
    ApiResponse<Map<String, Object>> sendNotification(@RequestBody Map<String, Object> request);

    @PostMapping("/api/notifications/bulk")
    ApiResponse<Object> sendBulkNotifications(@RequestBody Map<String, Object> request);
}
