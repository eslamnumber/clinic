package com.psychiatric.appointment.dto;

import com.psychiatric.appointment.entity.Appointment.AppointmentStatus;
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
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private Long doctorId;
    private Long availabilityId;
    private LocalDateTime appointmentDateTime;
    private AppointmentStatus status;
    private BigDecimal fee;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

