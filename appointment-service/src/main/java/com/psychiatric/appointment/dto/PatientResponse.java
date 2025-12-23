package com.psychiatric.appointment.dto;

import lombok.Data;

@Data
public class PatientResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String phone;
}

