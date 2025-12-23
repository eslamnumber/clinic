package com.psychiatric.appointment.client;

import com.psychiatric.appointment.dto.PatientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "patient-service")
public interface PatientServiceClient {
    
    @GetMapping("/api/patients/{id}")
    PatientResponse getPatientById(@PathVariable Long id);
    
    @GetMapping("/api/patients/user/{userId}")
    PatientResponse getPatientByUserId(@PathVariable Long userId);
}

