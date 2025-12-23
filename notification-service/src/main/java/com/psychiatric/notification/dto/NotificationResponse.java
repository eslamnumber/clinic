package com.psychiatric.notification.dto;

import com.psychiatric.notification.entity.Notification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private Long recipientId;
    private String recipientType;
    private String recipientEmail;
    private String notificationType;
    private String subject;
    private String message;
    private String status;
    private String errorMessage;
    private Long appointmentId;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;

    public static NotificationResponse fromEntity(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .recipientId(notification.getRecipientId())
                .recipientType(notification.getRecipientType())
                .recipientEmail(notification.getRecipientEmail())
                .notificationType(notification.getNotificationType())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .status(notification.getStatus().name())
                .errorMessage(notification.getErrorMessage())
                .appointmentId(notification.getAppointmentId())
                .createdAt(notification.getCreatedAt())
                .sentAt(notification.getSentAt())
                .build();
    }
}

