package com.psychiatric.notification.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long recipientId; // Patient ID or Doctor ID

    @Column(nullable = false)
    private String recipientType; // PATIENT or DOCTOR

    @Column(nullable = false)
    private String recipientEmail;

    @Column(nullable = false)
    private String notificationType; // APPOINTMENT_CREATED, APPOINTMENT_CONFIRMED, etc.

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationStatus status; // PENDING, SENT, FAILED

    @Column
    private String errorMessage;

    @Column
    private Long appointmentId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime sentAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = NotificationStatus.PENDING;
        }
    }

    public enum NotificationStatus {
        PENDING,
        SENT,
        FAILED
    }
}

