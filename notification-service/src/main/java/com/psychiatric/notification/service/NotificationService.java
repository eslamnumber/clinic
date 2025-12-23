package com.psychiatric.notification.service;

import com.psychiatric.notification.client.DoctorServiceClient;
import com.psychiatric.notification.client.PatientServiceClient;
import com.psychiatric.notification.dto.AppointmentEvent;
import com.psychiatric.notification.dto.CancellationEvent;
import com.psychiatric.notification.entity.Notification;
import com.psychiatric.notification.repository.NotificationRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final PatientServiceClient patientServiceClient;
    private final DoctorServiceClient doctorServiceClient;
    private final com.psychiatric.notification.client.AuthServiceClient authServiceClient;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Transactional
    public void handleAppointmentCreated(AppointmentEvent event) {
        log.info("Handling appointment created event: {}", event);

        try {
            // Get patient details
            log.info("Fetching patient details for patientId: {}", event.getPatientId());
            Map<String, Object> patient = patientServiceClient.getPatientById(event.getPatientId());
            log.info("Received patient data: {}", patient);
            
            String patientEmail = getEmailFromPatient(patient);
            String patientName = getPatientName(patient);
            log.info("Extracted email: {}, name: {}", patientEmail, patientName);

            // Create notification record
            Notification notification = Notification.builder()
                    .recipientId(event.getPatientId())
                    .recipientType("PATIENT")
                    .recipientEmail(patientEmail)
                    .notificationType("APPOINTMENT_CREATED")
                    .subject("Appointment Confirmation")
                    .message(buildAppointmentCreatedMessage(patientName, event))
                    .status(Notification.NotificationStatus.PENDING)
                    .appointmentId(event.getAppointmentId())
                    .build();

            notification = notificationRepository.save(notification);

            // Send email
            try {
                emailService.sendEmail(notification.getRecipientEmail(), notification.getSubject(), notification.getMessage());
                notification.setStatus(Notification.NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Failed to send email for notification {}: {}", notification.getId(), e.getMessage());
                notification.setStatus(Notification.NotificationStatus.FAILED);
                notification.setErrorMessage(e.getMessage());
            }

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Error handling appointment created event: {}", e.getMessage(), e);
        }
    }

    @Transactional
    public void handleAppointmentConfirmed(AppointmentEvent event) {
        log.info("Handling appointment confirmed event: {}", event);

        try {
            // Get patient details
            Map<String, Object> patient = patientServiceClient.getPatientById(event.getPatientId());
            String patientEmail = getEmailFromPatient(patient);
            String patientName = getPatientName(patient);

            Notification notification = Notification.builder()
                    .recipientId(event.getPatientId())
                    .recipientType("PATIENT")
                    .recipientEmail(patientEmail)
                    .notificationType("APPOINTMENT_CONFIRMED")
                    .subject("Appointment Confirmed")
                    .message(buildAppointmentConfirmedMessage(patientName, event))
                    .status(Notification.NotificationStatus.PENDING)
                    .appointmentId(event.getAppointmentId())
                    .build();

            notification = notificationRepository.save(notification);

            try {
                emailService.sendEmail(notification.getRecipientEmail(), notification.getSubject(), notification.getMessage());
                notification.setStatus(Notification.NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Failed to send email for notification {}: {}", notification.getId(), e.getMessage());
                notification.setStatus(Notification.NotificationStatus.FAILED);
                notification.setErrorMessage(e.getMessage());
            }

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Error handling appointment confirmed event: {}", e.getMessage(), e);
        }
    }

    @Transactional
    public void handleAppointmentCancelled(CancellationEvent event) {
        log.info("Handling appointment cancelled event: {}", event);

        try {
            // Get patient details
            Map<String, Object> patient = patientServiceClient.getPatientById(event.getPatientId());
            String patientEmail = getEmailFromPatient(patient);
            String patientName = getPatientName(patient);

            Notification notification = Notification.builder()
                    .recipientId(event.getPatientId())
                    .recipientType("PATIENT")
                    .recipientEmail(patientEmail)
                    .notificationType("APPOINTMENT_CANCELLED")
                    .subject("Appointment Cancelled")
                    .message(buildAppointmentCancelledMessage(patientName, event))
                    .status(Notification.NotificationStatus.PENDING)
                    .appointmentId(event.getAppointmentId())
                    .build();

            notification = notificationRepository.save(notification);

            try {
                emailService.sendEmail(notification.getRecipientEmail(), notification.getSubject(), notification.getMessage());
                notification.setStatus(Notification.NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Failed to send email for notification {}: {}", notification.getId(), e.getMessage());
                notification.setStatus(Notification.NotificationStatus.FAILED);
                notification.setErrorMessage(e.getMessage());
            }

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Error handling appointment cancelled event: {}", e.getMessage(), e);
        }
    }

    @Transactional
    public void handleAppointmentCompleted(AppointmentEvent event) {
        log.info("Handling appointment completed event: {}", event);

        try {
            // Get patient details
            Map<String, Object> patient = patientServiceClient.getPatientById(event.getPatientId());
            String patientEmail = getEmailFromPatient(patient);
            String patientName = getPatientName(patient);

            Notification notification = Notification.builder()
                    .recipientId(event.getPatientId())
                    .recipientType("PATIENT")
                    .recipientEmail(patientEmail)
                    .notificationType("APPOINTMENT_COMPLETED")
                    .subject("Appointment Completed")
                    .message(buildAppointmentCompletedMessage(patientName, event))
                    .status(Notification.NotificationStatus.PENDING)
                    .appointmentId(event.getAppointmentId())
                    .build();

            notification = notificationRepository.save(notification);

            try {
                emailService.sendEmail(notification.getRecipientEmail(), notification.getSubject(), notification.getMessage());
                notification.setStatus(Notification.NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Failed to send email for notification {}: {}", notification.getId(), e.getMessage());
                notification.setStatus(Notification.NotificationStatus.FAILED);
                notification.setErrorMessage(e.getMessage());
            }

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Error handling appointment completed event: {}", e.getMessage(), e);
        }
    }

    @Transactional
    public void handleAppointmentNoShow(AppointmentEvent event) {
        log.info("Handling appointment no-show event: {}", event);

        try {
            // Get patient details
            Map<String, Object> patient = patientServiceClient.getPatientById(event.getPatientId());
            String patientEmail = getEmailFromPatient(patient);
            String patientName = getPatientName(patient);

            Notification notification = Notification.builder()
                    .recipientId(event.getPatientId())
                    .recipientType("PATIENT")
                    .recipientEmail(patientEmail)
                    .notificationType("APPOINTMENT_NOSHOW")
                    .subject("Missed Appointment")
                    .message(buildAppointmentNoShowMessage(patientName, event))
                    .status(Notification.NotificationStatus.PENDING)
                    .appointmentId(event.getAppointmentId())
                    .build();

            notification = notificationRepository.save(notification);

            try {
                emailService.sendEmail(notification.getRecipientEmail(), notification.getSubject(), notification.getMessage());
                notification.setStatus(Notification.NotificationStatus.SENT);
                notification.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Failed to send email for notification {}: {}", notification.getId(), e.getMessage());
                notification.setStatus(Notification.NotificationStatus.FAILED);
                notification.setErrorMessage(e.getMessage());
            }

            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Error handling appointment no-show event: {}", e.getMessage(), e);
        }
    }

    public List<com.psychiatric.notification.dto.NotificationResponse> getNotificationsByRecipientId(Long recipientId) {
        return notificationRepository.findByRecipientId(recipientId).stream()
                .map(com.psychiatric.notification.dto.NotificationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<com.psychiatric.notification.dto.NotificationResponse> getNotificationsByAppointmentId(Long appointmentId) {
        return notificationRepository.findByAppointmentId(appointmentId).stream()
                .map(com.psychiatric.notification.dto.NotificationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // Helper methods to extract data from patient/doctor maps
    private String getEmailFromPatient(Map<String, Object> patient) {
        try {
            Long userId = getUserIdFromPatient(patient);
            log.info("Extracted userId from patient: {}", userId);
            
            if (userId == null) {
                log.error("userId is null in patient data. Patient map: {}", patient);
                throw new IllegalArgumentException("Patient userId is null");
            }
            
            log.info("Calling Auth Service to get user by ID: {}", userId);
            Map<String, Object> user = authServiceClient.getUserById(userId);
            log.info("Received user data from Auth Service: {}", user);
            
            if (user == null || user.isEmpty()) {
                log.error("Auth Service returned null or empty user data for userId: {}", userId);
                throw new IllegalStateException("User not found in Auth Service for userId: " + userId);
            }
            
            // Auth Service returns email in the response
            Object email = user.get("email");
            if (email == null) {
                log.error("Email field is null in user data. User map: {}", user);
                throw new IllegalStateException("Email not found in user data for userId: " + userId);
            }
            
            String emailStr = email.toString();
            log.info("Successfully extracted email: {} for userId: {}", emailStr, userId);
            return emailStr;
            
        } catch (FeignException e) {
            log.error("❌ CRITICAL: Feign error when fetching email from Auth Service. Status: {}, Message: {}", 
                    e.status(), e.contentUTF8());
            log.error("Patient data: {}", patient);
            // Re-throw with more context
            throw new IllegalStateException(
                    String.format("Auth Service error (status %d): %s", e.status(), e.contentUTF8()), e);
        } catch (Exception e) {
            log.error("❌ CRITICAL: Failed to fetch email from Auth Service for patient. Error: {}", e.getMessage(), e);
            log.error("Patient data: {}", patient);
            // Don't use placeholder - throw exception instead
            throw new IllegalStateException("Failed to fetch email from Auth Service: " + e.getMessage(), e);
        }
    }

    private Long getUserIdFromPatient(Map<String, Object> patient) {
        Object userId = patient.get("userId");
        if (userId == null) return null;
        if (userId instanceof Number) {
            return ((Number) userId).longValue();
        }
        if (userId instanceof String) {
            try {
                return Long.parseLong((String) userId);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private String getPatientName(Map<String, Object> patient) {
        String firstName = (String) patient.getOrDefault("firstName", "");
        String lastName = (String) patient.getOrDefault("lastName", "");
        return (firstName + " " + lastName).trim();
    }

    // Message builders - HTML Email Templates
    private String buildAppointmentCreatedMessage(String patientName, AppointmentEvent event) {
        return String.format(
                "<!DOCTYPE html>" +
                "<html lang='en'>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<style>" +
                "  * { margin: 0; padding: 0; box-sizing: border-box; }" +
                "  body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333333; background-color: #f4f4f4; }" +
                "  .email-wrapper { max-width: 600px; margin: 0 auto; background-color: #ffffff; }" +
                "  .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: #ffffff; padding: 40px 30px; text-align: center; }" +
                "  .header h1 { font-size: 32px; font-weight: 700; margin-bottom: 10px; text-shadow: 2px 2px 4px rgba(0,0,0,0.2); }" +
                "  .header p { font-size: 18px; opacity: 0.95; font-weight: 300; }" +
                "  .content { padding: 40px 30px; background-color: #ffffff; }" +
                "  .greeting { font-size: 20px; color: #333333; margin-bottom: 20px; }" +
                "  .greeting strong { color: #667eea; font-weight: 600; }" +
                "  .intro-text { font-size: 16px; color: #666666; margin-bottom: 30px; line-height: 1.8; }" +
                "  .card { background: linear-gradient(to bottom, #ffffff 0%%, #f8f9fa 100%%); padding: 30px; border-radius: 12px; margin: 25px 0; box-shadow: 0 4px 6px rgba(0,0,0,0.1); border: 1px solid #e9ecef; }" +
                "  .card-title { font-size: 24px; color: #667eea; margin-bottom: 25px; font-weight: 600; display: flex; align-items: center; }" +
                "  .card-title::before { content: '📅'; margin-right: 10px; font-size: 28px; }" +
                "  .info-row { display: flex; align-items: center; padding: 15px 0; border-bottom: 1px solid #e9ecef; }" +
                "  .info-row:last-child { border-bottom: none; }" +
                "  .info-label { font-weight: 600; color: #667eea; font-size: 15px; min-width: 180px; flex-shrink: 0; }" +
                "  .info-value { color: #333333; font-size: 16px; font-weight: 500; text-align: right; flex: 1; }" +
                "  .info-value strong { color: #212529; }" +
                "  .status-badge { display: inline-block; padding: 12px 24px; background: linear-gradient(135deg, #fff3cd 0%%, #ffeaa7 100%%); color: #856404; border-radius: 25px; font-size: 15px; font-weight: 600; margin-top: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "  .info-box { background: linear-gradient(135deg, #e7f3ff 0%%, #d1ecf1 100%%); padding: 25px; border-radius: 10px; margin: 25px 0; border-left: 5px solid #2196F3; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }" +
                "  .info-box-title { color: #1976D2; font-size: 18px; font-weight: 600; margin-bottom: 15px; display: flex; align-items: center; }" +
                "  .info-box-title::before { content: '📋'; margin-right: 10px; font-size: 20px; }" +
                "  .info-box ul { margin: 10px 0; padding-left: 25px; color: #555555; }" +
                "  .info-box li { margin: 8px 0; line-height: 1.6; }" +
                "  .footer { background-color: #f8f9fa; padding: 30px; text-align: center; color: #6c757d; font-size: 14px; border-top: 1px solid #e9ecef; }" +
                "  .footer strong { color: #667eea; font-weight: 600; }" +
                "  .footer p { margin: 8px 0; }" +
                "  @media only screen and (max-width: 600px) {" +
                "    .content { padding: 25px 20px; }" +
                "    .header { padding: 30px 20px; }" +
                "    .header h1 { font-size: 26px; }" +
                "    .info-row { flex-direction: column; align-items: flex-start; }" +
                "    .info-value { margin-top: 5px; }" +
                "  }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='email-wrapper'>" +
                "  <div class='header'>" +
                "    <h1>🏥 Psychiatric Clinic</h1>" +
                "    <p>Appointment Confirmation</p>" +
                "  </div>" +
                "  <div class='content'>" +
                "    <p class='greeting'>Dear <strong>%s</strong>,</p>" +
                "    <p class='intro-text'>Your appointment has been successfully created and is currently pending doctor confirmation. We'll notify you as soon as it's confirmed.</p>" +
                "    <div class='card'>" +
                "      <h2 class='card-title'>Appointment Details</h2>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Appointment ID:</span>" +
                "        <span class='info-value'><strong>#%d</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Date & Time:</span>" +
                "        <span class='info-value'><strong>%s</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Consultation Fee:</span>" +
                "        <span class='info-value'><strong style='color: #28a745; font-size: 20px;'>$%.2f</strong></span>" +
                "      </div>" +
                "      <div style='text-align: center; margin-top: 25px;'>" +
                "        <span class='status-badge'>⏳ Pending Confirmation</span>" +
                "      </div>" +
                "    </div>" +
                "    <div class='info-box'>" +
                "      <p class='info-box-title'>Next Steps</p>" +
                "      <ul>" +
                "        <li>Please wait for doctor confirmation - you'll receive an email notification</li>" +
                "        <li>Arrive <strong>10 minutes early</strong> for check-in and paperwork</li>" +
                "        <li>Bring a valid ID and insurance card (if applicable)</li>" +
                "        <li>Contact us if you need to reschedule or have any questions</li>" +
                "      </ul>" +
                "    </div>" +
                "  </div>" +
                "  <div class='footer'>" +
                "    <p><strong>Psychiatric Clinic Team</strong></p>" +
                "    <p>Best regards,</p>" +
                "    <p style='margin-top: 15px; font-size: 12px; color: #adb5bd;'>This is an automated email. Please do not reply to this message.</p>" +
                "    <p style='font-size: 12px; color: #adb5bd;'>For inquiries, please contact us through our official channels.</p>" +
                "  </div>" +
                "</div>" +
                "</body>" +
                "</html>",
                patientName,
                event.getAppointmentId(),
                event.getAppointmentDateTime().format(DATE_TIME_FORMATTER),
                event.getFee() != null ? event.getFee().doubleValue() : 0.0
        );
    }

    private String buildAppointmentConfirmedMessage(String patientName, AppointmentEvent event) {
        return String.format(
                "<!DOCTYPE html>" +
                "<html lang='en'>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "<style>" +
                "  * { margin: 0; padding: 0; box-sizing: border-box; }" +
                "  body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333333; background-color: #f4f4f4; }" +
                "  .email-wrapper { max-width: 600px; margin: 0 auto; background-color: #ffffff; }" +
                "  .header { background: linear-gradient(135deg, #28a745 0%%, #20c997 100%%); color: #ffffff; padding: 40px 30px; text-align: center; }" +
                "  .header h1 { font-size: 32px; font-weight: 700; margin-bottom: 10px; text-shadow: 2px 2px 4px rgba(0,0,0,0.2); }" +
                "  .header p { font-size: 18px; opacity: 0.95; font-weight: 300; }" +
                "  .content { padding: 40px 30px; background-color: #ffffff; }" +
                "  .greeting { font-size: 20px; color: #333333; margin-bottom: 20px; }" +
                "  .greeting strong { color: #28a745; font-weight: 600; }" +
                "  .intro-text { font-size: 16px; color: #666666; margin-bottom: 30px; line-height: 1.8; }" +
                "  .card { background: linear-gradient(to bottom, #ffffff 0%%, #f8f9fa 100%%); padding: 30px; border-radius: 12px; margin: 25px 0; box-shadow: 0 4px 6px rgba(0,0,0,0.1); border: 1px solid #e9ecef; }" +
                "  .card-title { font-size: 24px; color: #28a745; margin-bottom: 25px; font-weight: 600; display: flex; align-items: center; }" +
                "  .card-title::before { content: '✅'; margin-right: 10px; font-size: 28px; }" +
                "  .info-row { display: flex; align-items: center; padding: 15px 0; border-bottom: 1px solid #e9ecef; }" +
                "  .info-row:last-child { border-bottom: none; }" +
                "  .info-label { font-weight: 600; color: #28a745; font-size: 15px; min-width: 180px; flex-shrink: 0; }" +
                "  .info-value { color: #333333; font-size: 16px; font-weight: 500; text-align: right; flex: 1; }" +
                "  .info-value strong { color: #212529; }" +
                "  .status-badge { display: inline-block; padding: 12px 24px; background: linear-gradient(135deg, #d4edda 0%%, #c3e6cb 100%%); color: #155724; border-radius: 25px; font-size: 15px; font-weight: 600; margin-top: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "  .info-box { background: linear-gradient(135deg, #fff3cd 0%%, #ffeaa7 100%%); padding: 25px; border-radius: 10px; margin: 25px 0; border-left: 5px solid #ffc107; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }" +
                "  .info-box-title { color: #856404; font-size: 18px; font-weight: 600; margin-bottom: 15px; display: flex; align-items: center; }" +
                "  .info-box-title::before { content: '⏰'; margin-right: 10px; font-size: 20px; }" +
                "  .info-box ul { margin: 10px 0; padding-left: 25px; color: #555555; }" +
                "  .info-box li { margin: 8px 0; line-height: 1.6; }" +
                "  .success-box { background: linear-gradient(135deg, #d4edda 0%%, #c3e6cb 100%%); padding: 25px; border-radius: 10px; margin: 25px 0; border-left: 5px solid #28a745; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }" +
                "  .success-box p { color: #155724; font-size: 16px; margin: 0; }" +
                "  .footer { background-color: #f8f9fa; padding: 30px; text-align: center; color: #6c757d; font-size: 14px; border-top: 1px solid #e9ecef; }" +
                "  .footer strong { color: #28a745; font-weight: 600; }" +
                "  .footer p { margin: 8px 0; }" +
                "  @media only screen and (max-width: 600px) {" +
                "    .content { padding: 25px 20px; }" +
                "    .header { padding: 30px 20px; }" +
                "    .header h1 { font-size: 26px; }" +
                "    .info-row { flex-direction: column; align-items: flex-start; }" +
                "    .info-value { margin-top: 5px; }" +
                "  }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='email-wrapper'>" +
                "  <div class='header'>" +
                "    <h1>✅ Appointment Confirmed</h1>" +
                "    <p>Your appointment is ready!</p>" +
                "  </div>" +
                "  <div class='content'>" +
                "    <p class='greeting'>Dear <strong>%s</strong>,</p>" +
                "    <p class='intro-text'>Great news! Your appointment has been confirmed by the doctor. We're looking forward to seeing you.</p>" +
                "    <div class='success-box'>" +
                "      <p><strong>🎉 Your appointment is confirmed and ready!</strong></p>" +
                "    </div>" +
                "    <div class='card'>" +
                "      <h2 class='card-title'>Appointment Details</h2>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Appointment ID:</span>" +
                "        <span class='info-value'><strong>#%d</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Date & Time:</span>" +
                "        <span class='info-value'><strong>%s</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Consultation Fee:</span>" +
                "        <span class='info-value'><strong style='color: #28a745; font-size: 20px;'>$%.2f</strong></span>" +
                "      </div>" +
                "      <div style='text-align: center; margin-top: 25px;'>" +
                "        <span class='status-badge'>✓ Confirmed</span>" +
                "      </div>" +
                "    </div>" +
                "    <div class='info-box'>" +
                "      <p class='info-box-title'>Important Reminders</p>" +
                "      <ul>" +
                "        <li>Please arrive <strong>10 minutes early</strong> for check-in and paperwork</li>" +
                "        <li>Bring a <strong>valid ID</strong> and insurance card (if applicable)</li>" +
                "        <li>Contact us <strong>at least 24 hours in advance</strong> if you need to reschedule</li>" +
                "        <li>If you have any questions, feel free to reach out to us</li>" +
                "      </ul>" +
                "    </div>" +
                "  </div>" +
                "  <div class='footer'>" +
                "    <p><strong>Psychiatric Clinic Team</strong></p>" +
                "    <p>Best regards,</p>" +
                "    <p style='margin-top: 15px; font-size: 12px; color: #adb5bd;'>This is an automated email. Please do not reply to this message.</p>" +
                "    <p style='font-size: 12px; color: #adb5bd;'>For inquiries, please contact us through our official channels.</p>" +
                "  </div>" +
                "</div>" +
                "</body>" +
                "</html>",
                patientName,
                event.getAppointmentId(),
                event.getAppointmentDateTime().format(DATE_TIME_FORMATTER),
                event.getFee() != null ? event.getFee().doubleValue() : 0.0
        );
    }

    private String buildAppointmentCancelledMessage(String patientName, CancellationEvent event) {
        StringBuilder penaltySection = new StringBuilder();
        String penaltyBadge = "";
        
        if (event.getPenaltyAmount() != null && event.getPenaltyAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            penaltySection.append(
                "<div style='background: #f8d7da; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #dc3545;'>" +
                "  <p style='margin: 0; color: #721c24;'><strong>⚠️ Cancellation Penalty</strong></p>" +
                "  <div style='margin-top: 15px;'>" +
                "    <div class='info-row'>" +
                "      <span class='info-label'>Penalty Type:</span>" +
                "      <span class='info-value'><strong>" + event.getPenaltyType() + "</strong></span>" +
                "    </div>" +
                "    <div class='info-row'>" +
                "      <span class='info-label'>Penalty Amount:</span>" +
                "      <span class='info-value'><strong style='color: #dc3545; font-size: 18px;'>$" + 
                String.format("%.2f", event.getPenaltyAmount().doubleValue()) + "</strong></span>" +
                "    </div>" +
                "    <div class='info-row'>" +
                "      <span class='info-label'>Hours Before Appointment:</span>" +
                "      <span class='info-value'><strong>" + event.getHoursBeforeAppointment() + " hours</strong></span>" +
                "    </div>" +
                "  </div>" +
                "  <p style='margin-top: 15px; color: #721c24;'><strong>Please complete the penalty payment to avoid any issues.</strong></p>" +
                "</div>"
            );
            penaltyBadge = "<span class='status-badge' style='background: #f8d7da; color: #721c24;'>⚠️ Penalty Applied</span>";
        } else {
            penaltySection.append(
                "<div style='background: #d1ecf1; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #17a2b8;'>" +
                "  <p style='margin: 0; color: #0c5460;'><strong>✓ No cancellation penalty applies</strong></p>" +
                "  <p style='margin: 10px 0 0 0; color: #555;'>You cancelled with sufficient notice (24+ hours before appointment).</p>" +
                "</div>"
            );
            penaltyBadge = "<span class='status-badge' style='background: #d1ecf1; color: #0c5460;'>✓ No Penalty</span>";
        }
        
        String reasonSection = "";
        if (event.getReason() != null && !event.getReason().isEmpty()) {
            reasonSection = "<div class='info-row'><span class='info-label'>Cancellation Reason:</span><span class='info-value'>" + 
                           event.getReason() + "</span></div>";
        }
        
        return String.format(
                "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "  body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "  .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "  .header { background: linear-gradient(135deg, #dc3545 0%%, #c82333 100%%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
                "  .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }" +
                "  .card { background: white; padding: 25px; border-radius: 8px; margin: 20px 0; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "  .info-row { display: flex; align-items: center; padding: 12px 0; border-bottom: 1px solid #eee; }" +
                "  .info-label { font-weight: 600; color: #dc3545; min-width: 180px; flex-shrink: 0; }" +
                "  .info-value { color: #333; text-align: right; flex: 1; }" +
                "  .status-badge { display: inline-block; padding: 8px 16px; border-radius: 20px; font-size: 14px; font-weight: 600; margin: 10px 0; }" +
                "  .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "  <div class='header'>" +
                "    <h1 style='margin: 0; font-size: 28px;'>❌ Appointment Cancelled</h1>" +
                "    <p style='margin: 10px 0 0 0; font-size: 16px; opacity: 0.9;'>Cancellation Confirmation</p>" +
                "  </div>" +
                "  <div class='content'>" +
                "    <p style='font-size: 18px; margin-bottom: 20px;'>Dear <strong>%s</strong>,</p>" +
                "    <p style='font-size: 16px; color: #555;'>Your appointment has been cancelled as requested.</p>" +
                "    <div class='card'>" +
                "      <h2 style='margin-top: 0; color: #dc3545;'>Appointment Details</h2>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Appointment ID:</span>" +
                "        <span class='info-value'><strong>#%d</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Original Date & Time:</span>" +
                "        <span class='info-value'><strong>%s</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Cancelled At:</span>" +
                "        <span class='info-value'><strong>%s</strong></span>" +
                "      </div>" +
                reasonSection +
                "      <div style='margin-top: 20px;'>" + penaltyBadge + "</div>" +
                "    </div>" +
                penaltySection.toString() +
                "    <div style='background: #e7f3ff; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #2196F3;'>" +
                "      <p style='margin: 0; color: #1976D2;'><strong>💡 Need to Reschedule?</strong></p>" +
                "      <p style='margin: 10px 0 0 0; color: #555;'>You can book a new appointment anytime through our system.</p>" +
                "    </div>" +
                "  </div>" +
                "  <div class='footer'>" +
                "    <p>Best regards,<br><strong>Psychiatric Clinic Team</strong></p>" +
                "    <p style='margin-top: 10px;'>This is an automated email. Please do not reply.</p>" +
                "  </div>" +
                "</div>" +
                "</body>" +
                "</html>",
                patientName,
                event.getAppointmentId(),
                event.getAppointmentDateTime().format(DATE_TIME_FORMATTER),
                event.getCancelledAt().format(DATE_TIME_FORMATTER)
        );
    }

    private String buildAppointmentCompletedMessage(String patientName, AppointmentEvent event) {
        return String.format(
                "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "  body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "  .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "  .header { background: linear-gradient(135deg, #17a2b8 0%%, #138496 100%%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
                "  .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }" +
                "  .card { background: white; padding: 25px; border-radius: 8px; margin: 20px 0; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "  .info-row { display: flex; align-items: center; padding: 12px 0; border-bottom: 1px solid #eee; }" +
                "  .info-label { font-weight: 600; color: #17a2b8; min-width: 180px; flex-shrink: 0; }" +
                "  .info-value { color: #333; text-align: right; flex: 1; }" +
                "  .status-badge { display: inline-block; padding: 8px 16px; background: #d1ecf1; color: #0c5460; border-radius: 20px; font-size: 14px; font-weight: 600; margin: 10px 0; }" +
                "  .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "  <div class='header'>" +
                "    <h1 style='margin: 0; font-size: 28px;'>✓ Appointment Completed</h1>" +
                "    <p style='margin: 10px 0 0 0; font-size: 16px; opacity: 0.9;'>Thank you for visiting us!</p>" +
                "  </div>" +
                "  <div class='content'>" +
                "    <p style='font-size: 18px; margin-bottom: 20px;'>Dear <strong>%s</strong>,</p>" +
                "    <p style='font-size: 16px; color: #555;'>Your appointment has been successfully completed. We hope you had a positive experience.</p>" +
                "    <div class='card'>" +
                "      <h2 style='margin-top: 0; color: #17a2b8;'>Appointment Summary</h2>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Appointment ID:</span>" +
                "        <span class='info-value'><strong>#%d</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Date & Time:</span>" +
                "        <span class='info-value'><strong>%s</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Fee Paid:</span>" +
                "        <span class='info-value'><strong style='color: #28a745; font-size: 18px;'>$%.2f</strong></span>" +
                "      </div>" +
                "      <div style='margin-top: 20px;'>" +
                "        <span class='status-badge'>✓ Completed</span>" +
                "      </div>" +
                "    </div>" +
                "    <div style='background: #d4edda; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #28a745;'>" +
                "      <p style='margin: 0; color: #155724;'><strong>💙 We Value Your Feedback</strong></p>" +
                "      <p style='margin: 10px 0 0 0; color: #555;'>Your feedback helps us improve our services. Please feel free to share your experience with us.</p>" +
                "    </div>" +
                "  </div>" +
                "  <div class='footer'>" +
                "    <p>Best regards,<br><strong>Psychiatric Clinic Team</strong></p>" +
                "    <p style='margin-top: 10px;'>This is an automated email. Please do not reply.</p>" +
                "  </div>" +
                "</div>" +
                "</body>" +
                "</html>",
                patientName,
                event.getAppointmentId(),
                event.getAppointmentDateTime().format(DATE_TIME_FORMATTER),
                event.getFee() != null ? event.getFee().doubleValue() : 0.0
        );
    }

    private String buildAppointmentNoShowMessage(String patientName, AppointmentEvent event) {
        return String.format(
                "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "  body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "  .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "  .header { background: linear-gradient(135deg, #ffc107 0%%, #ff9800 100%%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
                "  .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }" +
                "  .card { background: white; padding: 25px; border-radius: 8px; margin: 20px 0; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "  .info-row { display: flex; align-items: center; padding: 12px 0; border-bottom: 1px solid #eee; }" +
                "  .info-label { font-weight: 600; color: #ff9800; min-width: 180px; flex-shrink: 0; }" +
                "  .info-value { color: #333; text-align: right; flex: 1; }" +
                "  .status-badge { display: inline-block; padding: 8px 16px; background: #fff3cd; color: #856404; border-radius: 20px; font-size: 14px; font-weight: 600; margin: 10px 0; }" +
                "  .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "  <div class='header'>" +
                "    <h1 style='margin: 0; font-size: 28px;'>⚠️ Missed Appointment</h1>" +
                "    <p style='margin: 10px 0 0 0; font-size: 16px; opacity: 0.9;'>No-Show Notification</p>" +
                "  </div>" +
                "  <div class='content'>" +
                "    <p style='font-size: 18px; margin-bottom: 20px;'>Dear <strong>%s</strong>,</p>" +
                "    <p style='font-size: 16px; color: #555;'>We noticed that you missed your scheduled appointment. We're here to help you reschedule if needed.</p>" +
                "    <div class='card'>" +
                "      <h2 style='margin-top: 0; color: #ff9800;'>Missed Appointment Details</h2>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Appointment ID:</span>" +
                "        <span class='info-value'><strong>#%d</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Scheduled Date & Time:</span>" +
                "        <span class='info-value'><strong>%s</strong></span>" +
                "      </div>" +
                "      <div class='info-row'>" +
                "        <span class='info-label'>Fee:</span>" +
                "        <span class='info-value'><strong style='color: #dc3545; font-size: 18px;'>$%.2f</strong></span>" +
                "      </div>" +
                "      <div style='margin-top: 20px;'>" +
                "        <span class='status-badge'>⚠️ No-Show</span>" +
                "      </div>" +
                "    </div>" +
                "    <div style='background: #fff3cd; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #ffc107;'>" +
                "      <p style='margin: 0; color: #856404;'><strong>📞 Need to Reschedule?</strong></p>" +
                "      <p style='margin: 10px 0 0 0; color: #555;'>Please contact us as soon as possible to reschedule your appointment. We're here to help you get the care you need.</p>" +
                "    </div>" +
                "    <div style='background: #f8d7da; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #dc3545;'>" +
                "      <p style='margin: 0; color: #721c24;'><strong>⚠️ Important Notice</strong></p>" +
                "      <p style='margin: 10px 0 0 0; color: #555;'>Frequent no-shows may result in restrictions on future bookings. Please notify us in advance if you cannot attend.</p>" +
                "    </div>" +
                "  </div>" +
                "  <div class='footer'>" +
                "    <p>Best regards,<br><strong>Psychiatric Clinic Team</strong></p>" +
                "    <p style='margin-top: 10px;'>This is an automated email. Please do not reply.</p>" +
                "  </div>" +
                "</div>" +
                "</body>" +
                "</html>",
                patientName,
                event.getAppointmentId(),
                event.getAppointmentDateTime().format(DATE_TIME_FORMATTER),
                event.getFee() != null ? event.getFee().doubleValue() : 0.0
        );
    }
}

