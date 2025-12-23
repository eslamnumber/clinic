package com.psychiatric.notification.repository;

import com.psychiatric.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientId(Long recipientId);
    List<Notification> findByRecipientIdAndRecipientType(Long recipientId, String recipientType);
    List<Notification> findByAppointmentId(Long appointmentId);
    List<Notification> findByStatus(Notification.NotificationStatus status);
}

