package com.psychiatric.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AppointmentRequest {
    
    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    @NotNull(message = "Availability ID is required")
    private Long availabilityId;

    private String notes;
}

