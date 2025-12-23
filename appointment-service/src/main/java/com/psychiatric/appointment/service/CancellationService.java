package com.psychiatric.appointment.service;

import com.psychiatric.appointment.dto.CancellationHistoryResponse;
import com.psychiatric.appointment.entity.Appointment;
import com.psychiatric.appointment.entity.CancellationHistory;
import com.psychiatric.appointment.entity.CancellationHistory.PaymentStatus;
import com.psychiatric.appointment.entity.CancellationHistory.PenaltyType;
import com.psychiatric.appointment.repository.CancellationHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CancellationService {

    private final CancellationHistoryRepository cancellationHistoryRepository;
    private static final long HOURS_BEFORE_NO_PENALTY = 24;

    @Transactional
    public CancellationHistoryResponse calculateCancellation(Appointment appointment, String reason) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime appointmentTime = appointment.getAppointmentDateTime();
        
        // Calculate hours before appointment
        // If appointment is in the past, hoursBeforeAppointment will be negative
        // We use Math.abs() to get the absolute value, but treat past appointments as 0 hours
        Duration duration = Duration.between(now, appointmentTime);
        long hoursBeforeAppointment = duration.toHours();
        
        // If appointment is in the past, set to 0 (appointment already passed)
        if (hoursBeforeAppointment < 0) {
            hoursBeforeAppointment = 0;
        }
        
        // Determine penalty type and amount
        PenaltyType penaltyType;
        BigDecimal penaltyAmount;
        
        if (hoursBeforeAppointment >= HOURS_BEFORE_NO_PENALTY) {
            // Cancel >= 24 hours before: NO_PENALTY
            penaltyType = PenaltyType.NO_PENALTY;
            penaltyAmount = BigDecimal.ZERO;
        } else if (hoursBeforeAppointment > 0) {
            // Cancel < 24 hours but > 0 hours: PARTIAL_FEE (50% of fee)
            penaltyType = PenaltyType.PARTIAL_FEE;
            penaltyAmount = appointment.getFee().multiply(new BigDecimal("0.5"));
        } else {
            // Cancel after appointment time or same day (or past appointment): FULL_FEE
            penaltyType = PenaltyType.FULL_FEE;
            penaltyAmount = appointment.getFee();
        }
        
        // Create cancellation history
        CancellationHistory cancellationHistory = new CancellationHistory();
        cancellationHistory.setAppointmentId(appointment.getId());
        cancellationHistory.setPatientId(appointment.getPatientId());
        cancellationHistory.setAppointmentTime(appointmentTime);
        cancellationHistory.setCancelledAt(now);
        cancellationHistory.setHoursBeforeAppointment(hoursBeforeAppointment);
        cancellationHistory.setPenaltyType(penaltyType);
        cancellationHistory.setPenaltyAmount(penaltyAmount);
        cancellationHistory.setAppointmentFee(appointment.getFee());
        cancellationHistory.setPaymentStatus(
                penaltyAmount.compareTo(BigDecimal.ZERO) == 0 
                        ? PaymentStatus.NOT_APPLICABLE 
                        : PaymentStatus.PENDING
        );
        cancellationHistory.setReason(reason);
        
        cancellationHistory = cancellationHistoryRepository.save(cancellationHistory);
        
        return mapToResponse(cancellationHistory);
    }

    public CancellationHistoryResponse getCancellationHistory(Long appointmentId) {
        CancellationHistory cancellationHistory = cancellationHistoryRepository
                .findByAppointmentId(appointmentId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cancellation history not found for appointment ID: " + appointmentId));
        return mapToResponse(cancellationHistory);
    }

    public java.util.List<CancellationHistoryResponse> getCancellationHistoryByPatientId(Long patientId) {
        return cancellationHistoryRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    private CancellationHistoryResponse mapToResponse(CancellationHistory cancellationHistory) {
        return CancellationHistoryResponse.builder()
                .id(cancellationHistory.getId())
                .appointmentId(cancellationHistory.getAppointmentId())
                .patientId(cancellationHistory.getPatientId())
                .appointmentTime(cancellationHistory.getAppointmentTime())
                .cancelledAt(cancellationHistory.getCancelledAt())
                .hoursBeforeAppointment(cancellationHistory.getHoursBeforeAppointment())
                .penaltyType(cancellationHistory.getPenaltyType())
                .penaltyAmount(cancellationHistory.getPenaltyAmount())
                .appointmentFee(cancellationHistory.getAppointmentFee())
                .paymentStatus(cancellationHistory.getPaymentStatus())
                .reason(cancellationHistory.getReason())
                .createdAt(cancellationHistory.getCreatedAt())
                .build();
    }
}

