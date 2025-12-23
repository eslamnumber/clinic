package com.psychiatric.doctor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DoctorRequest {
    
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    private String specialization;
    private String licenseNumber;
    private String phone;
    private BigDecimal consultationFee;
    private String bio;
    private Integer yearsOfExperience;
}

