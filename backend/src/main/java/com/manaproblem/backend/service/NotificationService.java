
package com.manaproblem.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.manaproblem.backend.bo.NotificationBO;
import com.manaproblem.backend.repository.NotificationRepository;
import com.manaproblem.backend.vo.NotificationVO;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public NotificationVO createNotification(
            Long userId,
            String title,
            String message,
            String notificationType,
            Integer referenceId) {

        if (userId == null || title == null || title.isBlank()
                || message == null || message.isBlank()
                || notificationType == null || notificationType.isBlank()) {
            throw new IllegalArgumentException(
                    "Notification details are required");
        }

        NotificationBO notification = new NotificationBO();

        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(notificationType);
        notification.setReferenceId(referenceId);
        notification.setReadStatus(false);

        return convertToVO(notificationRepository.save(notification));
    }

    @Transactional(readOnly = true)
    public List<NotificationVO> getUserNotifications(Long userId) {

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationVO> getUnreadNotifications(Long userId) {

        return notificationRepository
                .findByUserIdAndReadStatusFalse(userId)
                .stream()
                .map(this::convertToVO)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository
                .countByUserIdAndReadStatusFalse(userId);
    }

    public NotificationVO markAsRead(Long notificationId, Long userId) {

        NotificationBO notification = notificationRepository
                .findByIdAndUserId(notificationId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notification.setReadStatus(true);

        return convertToVO(notificationRepository.save(notification));
    }

    public void markAllAsRead(Long userId) {

        List<NotificationBO> notifications =
                notificationRepository
                        .findByUserIdAndReadStatusFalse(userId);

        notifications.forEach(
                notification -> notification.setReadStatus(true));

        notificationRepository.saveAll(notifications);
    }

    public void deleteNotification(Long notificationId, Long userId) {

        NotificationBO notification = notificationRepository
                .findByIdAndUserId(notificationId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notificationRepository.delete(notification);
    }

    private NotificationVO convertToVO(NotificationBO notification) {

        NotificationVO vo = new NotificationVO();

        vo.setId(notification.getId());
        vo.setUserId(notification.getUserId());
        vo.setTitle(notification.getTitle());
        vo.setMessage(notification.getMessage());
        vo.setNotificationType(notification.getNotificationType());
        vo.setReferenceId(notification.getReferenceId());
        vo.setReadStatus(notification.getReadStatus());
        vo.setCreatedAt(notification.getCreatedAt());

        return vo;
    }
}
