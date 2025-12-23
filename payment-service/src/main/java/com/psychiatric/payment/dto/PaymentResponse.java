package com.psychiatric.payment.dto;

import com.psychiatric.payment.entity.Payment.PaymentStatus;
import com.psychiatric.payment.entity.Payment.PaymentType;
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
public class PaymentResponse {
    private Long id;
    private Long patientId;
    private Long appointmentId;
    private BigDecimal amount;
    private PaymentType paymentType;
    private String paymentMethod;
    private String transactionId;
    private PaymentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

