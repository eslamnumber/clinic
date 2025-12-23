package com.psychiatric.notification.dto;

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

