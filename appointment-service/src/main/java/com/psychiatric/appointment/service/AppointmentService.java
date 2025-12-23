package com.psychiatric.appointment.service;

import com.psychiatric.appointment.client.DoctorServiceClient;
import com.psychiatric.appointment.client.PatientServiceClient;
import com.psychiatric.appointment.config.RabbitMQConfig;
import com.psychiatric.appointment.dto.*;
import com.psychiatric.appointment.entity.Appointment;
import com.psychiatric.appointment.entity.Appointment.AppointmentStatus;
import com.psychiatric.appointment.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientServiceClient patientServiceClient;
    private final DoctorServiceClient doctorServiceClient;
    private final CancellationService cancellationService;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public AppointmentResponse bookAppointment(Long patientId, AppointmentRequest request) {
        // Validate patient exists
        try {
            PatientResponse patient = patientServiceClient.getPatientById(patientId);
            if (patient == null) {
                throw new IllegalArgumentException("Patient not found with ID: " + patientId);
            }
        } catch (com.psychiatric.appointment.exception.FeignException e) {
            if (e.getStatus() == 400 || e.getStatus() == 404) {
                throw new IllegalArgumentException("Patient not found with ID: " + patientId);
            }
            throw e;
        } catch (Exception e) {
            log.error("Error validating patient: {}", e.getMessage());
            throw new IllegalArgumentException("Patient not found with ID: " + patientId);
        }

        // Validate doctor exists
        DoctorResponse doctor;
        try {
            doctor = doctorServiceClient.getDoctorById(request.getDoctorId());
            if (doctor == null) {
                throw new IllegalArgumentException("Doctor not found with ID: " + request.getDoctorId());
            }
        } catch (com.psychiatric.appointment.exception.FeignException e) {
            if (e.getStatus() == 400 || e.getStatus() == 404) {
                throw new IllegalArgumentException("Doctor not found with ID: " + request.getDoctorId());
            }
            throw e;
        } catch (Exception e) {
            log.error("Error validating doctor: {}", e.getMessage());
            throw new IllegalArgumentException("Doctor not found with ID: " + request.getDoctorId());
        }

        // Validate availability slot exists and is available
        AvailabilityResponse availability;
        try {
            List<AvailabilityResponse> availabilities = doctorServiceClient.getAvailabilityByDoctorId(request.getDoctorId());
            if (availabilities == null || availabilities.isEmpty()) {
                throw new IllegalArgumentException("No availability slots found for doctor ID: " + request.getDoctorId());
            }
            
            availability = availabilities.stream()
                    .filter(av -> av.getId().equals(request.getAvailabilityId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Availability slot with ID " + request.getAvailabilityId() + " not found for doctor ID " + request.getDoctorId() + ". Please check the availability ID and ensure it belongs to this doctor."));

            // Check if availability is already booked
            if (availability.getIsBooked()) {
                throw new IllegalStateException("Availability slot with ID " + request.getAvailabilityId() + " is already booked. Please select a different time slot.");
            }
        } catch (com.psychiatric.appointment.exception.FeignException e) {
            if (e.getStatus() == 400 || e.getStatus() == 404) {
                throw new IllegalArgumentException("Invalid availability slot. Doctor ID: " + request.getDoctorId() + ", Availability ID: " + request.getAvailabilityId());
            }
            throw e;
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Re-throw business logic exceptions as-is
            throw e;
        } catch (Exception e) {
            log.error("Error validating availability: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid availability slot. Doctor ID: " + request.getDoctorId() + ", Availability ID: " + request.getAvailabilityId());
        }

        // Check if there's already an active appointment for this availability
        appointmentRepository.findActiveByAvailabilityId(request.getAvailabilityId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("Availability slot with ID " + request.getAvailabilityId() + " is already booked by another appointment. Please select a different time slot.");
                });

        // Create appointment
        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(request.getDoctorId());
        appointment.setAvailabilityId(request.getAvailabilityId());
        appointment.setAppointmentDateTime(availability.getStartTime());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setFee(doctor.getConsultationFee() != null ? doctor.getConsultationFee() : BigDecimal.ZERO);
        appointment.setNotes(request.getNotes());

        appointment = appointmentRepository.save(appointment);

        // Mark availability as booked
        try {
            doctorServiceClient.markAvailabilityAsBooked(request.getAvailabilityId());
        } catch (Exception e) {
            log.error("Failed to mark availability as booked: {}", e.getMessage());
            // Rollback appointment creation
            appointmentRepository.delete(appointment);
            throw new IllegalStateException("Failed to book availability slot", e);
        }

        // Publish event to RabbitMQ
        publishAppointmentCreatedEvent(appointment);

        return mapToResponse(appointment);
    }

    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));
        return mapToResponse(appointment);
    }

    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getAppointmentsByPatientId(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getAppointmentsByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponse confirmAppointment(Long id, Long doctorId) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));

        // Verify doctor owns this appointment
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new IllegalStateException("Doctor does not have permission to confirm this appointment");
        }

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new IllegalStateException("Only PENDING appointments can be confirmed");
        }

        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment = appointmentRepository.save(appointment);

        // Publish event
        publishAppointmentConfirmedEvent(appointment);

        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long id, Long patientId, CancelAppointmentRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));

        // Verify patient owns this appointment
        if (!appointment.getPatientId().equals(patientId)) {
            throw new IllegalStateException("Patient does not have permission to cancel this appointment");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed appointment");
        }

        // Check if appointment is in the past
        if (appointment.getAppointmentDateTime().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Cannot cancel an appointment that has already passed");
        }

        // Calculate cancellation penalty
        CancellationHistoryResponse cancellationHistory = cancellationService.calculateCancellation(
                appointment, request.getReason());

        // Update appointment status
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment = appointmentRepository.save(appointment);

        // Mark availability as available again
        if (appointment.getAvailabilityId() != null) {
            try {
                doctorServiceClient.markAvailabilityAsAvailable(appointment.getAvailabilityId());
            } catch (Exception e) {
                log.error("Failed to mark availability as available: {}", e.getMessage());
            }
        }

        // Publish event
        publishAppointmentCancelledEvent(appointment, cancellationHistory);

        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse completeAppointment(Long id, Long doctorId) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));

        // Verify doctor owns this appointment
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new IllegalStateException("Doctor does not have permission to complete this appointment");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED appointments can be completed");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment = appointmentRepository.save(appointment);

        // Publish event
        publishAppointmentCompletedEvent(appointment);

        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse markAsNoShow(Long id, Long doctorId) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with ID: " + id));

        // Verify doctor owns this appointment
        if (!appointment.getDoctorId().equals(doctorId)) {
            throw new IllegalStateException("Doctor does not have permission to mark this appointment as no-show");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED appointments can be marked as no-show");
        }

        appointment.setStatus(AppointmentStatus.NO_SHOW);
        appointment = appointmentRepository.save(appointment);

        // Publish event
        publishAppointmentNoShowEvent(appointment);

        return mapToResponse(appointment);
    }

    private void publishAppointmentCreatedEvent(Appointment appointment) {
        try {
            AppointmentEvent event = AppointmentEvent.builder()
                    .appointmentId(appointment.getId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .appointmentDateTime(appointment.getAppointmentDateTime())
                    .status(appointment.getStatus().name())
                    .fee(appointment.getFee())
                    .eventTime(LocalDateTime.now())
                    .build();
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_APPOINTMENT_CREATED,
                    event);
            log.info("Published appointment created event: Appointment ID={}", appointment.getId());
        } catch (Exception e) {
            log.error("Failed to publish appointment created event: {}", e.getMessage());
        }
    }

    private void publishAppointmentConfirmedEvent(Appointment appointment) {
        try {
            AppointmentEvent event = AppointmentEvent.builder()
                    .appointmentId(appointment.getId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .appointmentDateTime(appointment.getAppointmentDateTime())
                    .status(appointment.getStatus().name())
                    .fee(appointment.getFee())
                    .eventTime(LocalDateTime.now())
                    .build();
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_APPOINTMENT_CONFIRMED,
                    event);
            log.info("Published appointment confirmed event: Appointment ID={}", appointment.getId());
        } catch (Exception e) {
            log.error("Failed to publish appointment confirmed event: {}", e.getMessage());
        }
    }

    private void publishAppointmentCancelledEvent(Appointment appointment, CancellationHistoryResponse cancellation) {
        try {
            CancellationEvent event = CancellationEvent.builder()
                    .appointmentId(appointment.getId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .appointmentDateTime(appointment.getAppointmentDateTime())
                    .cancelledAt(cancellation.getCancelledAt())
                    .hoursBeforeAppointment(cancellation.getHoursBeforeAppointment())
                    .penaltyType(cancellation.getPenaltyType() != null ? cancellation.getPenaltyType().name() : null)
                    .penaltyAmount(cancellation.getPenaltyAmount())
                    .appointmentFee(cancellation.getAppointmentFee())
                    .reason(cancellation.getReason())
                    .build();
            // Send as JSON object (not string) so Payment Service can deserialize it
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_APPOINTMENT_CANCELLED,
                    event);
            log.info("Published appointment cancelled event: Appointment ID={}, Penalty={}", 
                    appointment.getId(), cancellation.getPenaltyAmount());
        } catch (Exception e) {
            log.error("Failed to publish appointment cancelled event: {}", e.getMessage());
        }
    }

    private void publishAppointmentCompletedEvent(Appointment appointment) {
        try {
            AppointmentEvent event = AppointmentEvent.builder()
                    .appointmentId(appointment.getId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .appointmentDateTime(appointment.getAppointmentDateTime())
                    .status(appointment.getStatus().name())
                    .fee(appointment.getFee())
                    .eventTime(LocalDateTime.now())
                    .build();
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_APPOINTMENT_COMPLETED,
                    event);
            log.info("Published appointment completed event: Appointment ID={}", appointment.getId());
        } catch (Exception e) {
            log.error("Failed to publish appointment completed event: {}", e.getMessage());
        }
    }

    private void publishAppointmentNoShowEvent(Appointment appointment) {
        try {
            AppointmentEvent event = AppointmentEvent.builder()
                    .appointmentId(appointment.getId())
                    .patientId(appointment.getPatientId())
                    .doctorId(appointment.getDoctorId())
                    .appointmentDateTime(appointment.getAppointmentDateTime())
                    .status(appointment.getStatus().name())
                    .fee(appointment.getFee())
                    .eventTime(LocalDateTime.now())
                    .build();
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_APPOINTMENT_NOSHOW,
                    event);
            log.info("Published appointment no-show event: Appointment ID={}", appointment.getId());
        } catch (Exception e) {
            log.error("Failed to publish appointment no-show event: {}", e.getMessage());
        }
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .doctorId(appointment.getDoctorId())
                .availabilityId(appointment.getAvailabilityId())
                .appointmentDateTime(appointment.getAppointmentDateTime())
                .status(appointment.getStatus())
                .fee(appointment.getFee())
                .notes(appointment.getNotes())
                .createdAt(appointment.getCreatedAt())
                .updatedAt(appointment.getUpdatedAt())
                .build();
    }
}

