package com.psychiatric.Patient.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdatePatientRequest {
    private String phone;
    private LocalDate dateOfBirth;
    private String address;
    private String medicalHistory;
    private String emergencyContact;
    private String emergencyPhone;
}

