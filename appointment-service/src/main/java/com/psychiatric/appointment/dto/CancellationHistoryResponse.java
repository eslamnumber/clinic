package com.psychiatric.appointment.dto;

import com.psychiatric.appointment.entity.CancellationHistory.PaymentStatus;
import com.psychiatric.appointment.entity.CancellationHistory.PenaltyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationHistoryResponse {
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private LocalDateTime appointmentTime;
    private LocalDateTime cancelledAt;
    private Long hoursBeforeAppointment;
    private PenaltyType penaltyType;
    private BigDecimal penaltyAmount;
    private BigDecimal appointmentFee;
    private PaymentStatus paymentStatus;
    private String reason;
    private LocalDateTime createdAt;
}

