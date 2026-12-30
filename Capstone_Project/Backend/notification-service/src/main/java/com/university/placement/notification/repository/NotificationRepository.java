package com.university.placement.notification.repository;

import com.university.placement.notification.entity.Notification;
import com.university.placement.notification.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Notification> findByStudentIdAndReadStatusFalseOrderByCreatedAtDesc(Long studentId);
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    List<Notification> findByTypeOrderByCreatedAtDesc(NotificationType type);
    long countByStudentIdAndReadStatusFalse(Long studentId);
}
