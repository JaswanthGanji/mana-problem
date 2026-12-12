
package com.manaproblem.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.manaproblem.backend.bo.UserBO;
import com.manaproblem.backend.repository.UserRepository;
import com.manaproblem.backend.service.NotificationService;
import com.manaproblem.backend.vo.NotificationVO;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    private Long getCurrentUserId(Principal principal) {

        if (principal == null) {
            throw new RuntimeException("User is not authenticated");
        }

        UserBO user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return user.getId();
    }

    @GetMapping
    public ResponseEntity<List<NotificationVO>> getMyNotifications(
            Principal principal) {

        return ResponseEntity.ok(
                notificationService.getUserNotifications(
                        getCurrentUserId(principal)));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationVO>> getUnreadNotifications(
            Principal principal) {

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(
                        getCurrentUserId(principal)));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(Principal principal) {

        return ResponseEntity.ok(
                notificationService.getUnreadCount(
                        getCurrentUserId(principal)));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<NotificationVO> markAsRead(
            @PathVariable Long notificationId,
            Principal principal) {

        return ResponseEntity.ok(
                notificationService.markAsRead(
                        notificationId,
                        getCurrentUserId(principal)));
    }

    @PutMapping("/read-all")
    public ResponseEntity<String> markAllAsRead(Principal principal) {

        notificationService.markAllAsRead(
                getCurrentUserId(principal));

        return ResponseEntity.ok(
                "All notifications marked as read");
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long notificationId,
            Principal principal) {

        notificationService.deleteNotification(
                notificationId,
                getCurrentUserId(principal));

        return ResponseEntity.ok("Notification deleted successfully");
    }
}
