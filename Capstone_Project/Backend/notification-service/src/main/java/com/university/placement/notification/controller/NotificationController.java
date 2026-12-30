package com.university.placement.notification.controller;

import com.university.placement.notification.dto.ApiResponse;
import com.university.placement.notification.dto.BulkNotificationRequest;
import com.university.placement.notification.dto.NotificationRequest;
import com.university.placement.notification.entity.Notification;
import com.university.placement.notification.entity.NotificationType;
import com.university.placement.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<Notification>> send(@Valid @RequestBody NotificationRequest request) {
        Notification saved = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Notification sent successfully", saved));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPANY', 'INTERNAL')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendBulk(@Valid @RequestBody BulkNotificationRequest request) {
        List<Notification> saved = notificationService.sendBulkNotifications(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Bulk notifications sent successfully", Map.of("sentCount", saved.size())));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Notification>>> getAll(
            @RequestParam(required = false) NotificationType type) {
        return ResponseEntity.ok(ApiResponse.ok("Notifications fetched", notificationService.getAll(type)));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getByStudent(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Student notifications fetched",
                notificationService.getByStudent(studentId, unreadOnly)
        ));
    }

    @GetMapping("/student/{studentId}/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUnreadCount(@PathVariable Long studentId) {
        long count = notificationService.getUnreadCount(studentId);
        return ResponseEntity.ok(ApiResponse.ok("Unread count fetched", Map.of("studentId", studentId, "unreadCount", count)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Notification>>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.ok("User notifications fetched", notificationService.getByUser(userId)));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<List<Notification>>> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(ApiResponse.ok("Email notifications fetched", notificationService.getByEmail(email)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Notification marked as read", notificationService.markAsRead(id)));
    }

    @PatchMapping("/student/{studentId}/read-all")
    public ResponseEntity<ApiResponse<Map<String, Object>>> markAllAsRead(@PathVariable Long studentId) {
        int updated = notificationService.markAllAsReadForStudent(studentId);
        return ResponseEntity.ok(ApiResponse.ok("Notifications marked as read", Map.of("updatedCount", updated)));
    }
}
