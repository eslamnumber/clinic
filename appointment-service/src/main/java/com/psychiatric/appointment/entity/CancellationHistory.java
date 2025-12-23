package com.psychiatric.appointment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cancellation_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancellationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appointment_id", nullable = false)
    private Long appointmentId;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "appointment_time", nullable = false)
    private LocalDateTime appointmentTime;

    @Column(name = "cancelled_at", nullable = false)
    private LocalDateTime cancelledAt;

    @Column(name = "hours_before_appointment", nullable = false)
    private Long hoursBeforeAppointment;

    @Enumerated(EnumType.STRING)
    @Column(name = "penalty_type", length = 20)
    private PenaltyType penaltyType;

    @Column(name = "penalty_amount", precision = 10, scale = 2)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @Column(name = "appointment_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal appointmentFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum PenaltyType {
        NO_PENALTY,
        PARTIAL_FEE,
        FULL_FEE
    }

    public enum PaymentStatus {
        PENDING,
        PAID,
        WAIVED,
        NOT_APPLICABLE
    }
}

