package com.psychiatric.doctor.dto;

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
public class DoctorRegistrationResponse {
    // Auth response
    private String accessToken;
    private String tokenType;
    private Long expiresIn;
    private Long userId;
    private String username;
    private String email;
    private String role;
    
    // Doctor profile
    private Long doctorId;
    private String firstName;
    private String lastName;
    private String specialization;
    private String licenseNumber;
    private String phone;
    private BigDecimal consultationFee;
    private String bio;
    private Integer yearsOfExperience;
    private LocalDateTime createdAt;
}

