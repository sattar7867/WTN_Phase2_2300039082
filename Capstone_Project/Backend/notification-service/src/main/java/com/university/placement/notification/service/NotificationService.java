package com.university.placement.notification.service;

import com.university.placement.notification.dto.BulkNotificationRequest;
import com.university.placement.notification.dto.NotificationRequest;
import com.university.placement.notification.entity.Notification;
import com.university.placement.notification.entity.NotificationType;
import com.university.placement.notification.exception.ResourceNotFoundException;
import com.university.placement.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification sendNotification(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setStudentId(request.getStudentId());
        notification.setUserId(request.getUserId());
        notification.setRecipientEmail(request.getRecipientEmail().trim().toLowerCase());
        notification.setType(request.getType());
        notification.setReferenceId(request.getReferenceId());
        notification.setTitle(request.getTitle().trim());
        notification.setMessage(request.getMessage().trim());
        notification.setChannel(request.getChannel() == null ? Notification.Channel.IN_APP : request.getChannel());
        notification.setReadStatus(false);

        Notification saved = notificationRepository.save(notification);
        log.info("[NOTIFICATION DISPATCHED] type={} to={} title=\"{}\"", saved.getType(), saved.getRecipientEmail(), saved.getTitle());
        return saved;
    }

    public List<Notification> sendBulkNotifications(BulkNotificationRequest request) {
        List<Notification> batch = new ArrayList<>();
        for (BulkNotificationRequest.Recipient recipient : request.getRecipients()) {
            if (recipient.getEmail() == null || recipient.getEmail().isBlank()) {
                continue;
            }
            Notification n = new Notification();
            n.setStudentId(recipient.getStudentId());
            n.setUserId(recipient.getUserId());
            n.setRecipientEmail(recipient.getEmail().trim().toLowerCase());
            n.setType(request.getType());
            n.setReferenceId(request.getReferenceId());
            n.setTitle(request.getTitle().trim());
            n.setMessage(request.getMessage().trim());
            n.setChannel(Notification.Channel.IN_APP);
            n.setReadStatus(false);
            batch.add(n);
        }
        List<Notification> saved = notificationRepository.saveAll(batch);
        log.info("[BULK NOTIFICATION DISPATCHED] type={} count={} title=\"{}\"", request.getType(), saved.size(), request.getTitle());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Notification> getAll(NotificationType type) {
        if (type != null) {
            return notificationRepository.findByTypeOrderByCreatedAtDesc(type);
        }
        return notificationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Notification> getByStudent(Long studentId, boolean unreadOnly) {
        return unreadOnly
                ? notificationRepository.findByStudentIdAndReadStatusFalseOrderByCreatedAtDesc(studentId)
                : notificationRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getByUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getByEmail(String email) {
        return notificationRepository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long studentId) {
        return notificationRepository.countByStudentIdAndReadStatusFalse(studentId);
    }

    public Notification markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        notification.setReadStatus(true);
        notification.setReadAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }

    public int markAllAsReadForStudent(Long studentId) {
        List<Notification> unread = notificationRepository.findByStudentIdAndReadStatusFalseOrderByCreatedAtDesc(studentId);
        LocalDateTime now = LocalDateTime.now();
        for (Notification n : unread) {
            n.setReadStatus(true);
            n.setReadAt(now);
        }
        notificationRepository.saveAll(unread);
        return unread.size();
    }
}
