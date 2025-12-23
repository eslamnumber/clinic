package com.psychiatric.notification.controller;

import com.psychiatric.notification.dto.NotificationResponse;
import com.psychiatric.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/recipient/{recipientId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByRecipientId(@PathVariable Long recipientId) {
        List<NotificationResponse> notifications = notificationService.getNotificationsByRecipientId(recipientId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByAppointmentId(@PathVariable Long appointmentId) {
        List<NotificationResponse> notifications = notificationService.getNotificationsByAppointmentId(appointmentId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Notification Service is running");
    }
}

