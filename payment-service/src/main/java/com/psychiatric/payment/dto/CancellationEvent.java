package com.psychiatric.payment.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CancellationEvent {
    private Long appointmentId;
    private Long patientId;
    private Long doctorId;
    private LocalDateTime appointmentDateTime;
    private LocalDateTime cancelledAt;
    private Long hoursBeforeAppointment;
    private String penaltyType;
    private BigDecimal penaltyAmount;
    private BigDecimal appointmentFee;
    private String reason;
}

