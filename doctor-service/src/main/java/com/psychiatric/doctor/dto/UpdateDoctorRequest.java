package com.psychiatric.doctor.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateDoctorRequest {
    private String phone;
    private String specialization;
    private BigDecimal consultationFee;
    private String bio;
    private Integer yearsOfExperience;
}

