package com.psychiatric.appointment.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DoctorResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String specialization;
    private BigDecimal consultationFee;
}

