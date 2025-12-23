package com.psychiatric.payment.dto;

import com.psychiatric.payment.entity.Penalty.PenaltyStatus;
import com.psychiatric.payment.entity.Penalty.PenaltyType;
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
public class PenaltyResponse {
    private Long id;
    private Long patientId;
    private Long appointmentId;
    private Long cancellationHistoryId;
    private BigDecimal amount;
    private PenaltyType penaltyType;
    private PenaltyStatus status;
    private String paymentMethod;
    private String transactionId;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}

