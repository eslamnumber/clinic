package com.psychiatric.appointment.client;

import com.psychiatric.appointment.dto.AvailabilityResponse;
import com.psychiatric.appointment.dto.DoctorResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.List;

@FeignClient(name = "doctor-service")
public interface DoctorServiceClient {
    
    @GetMapping("/api/doctors/{id}")
    DoctorResponse getDoctorById(@PathVariable Long id);
    
    @GetMapping("/api/doctors/{doctorId}/availability")
    List<AvailabilityResponse> getAvailabilityByDoctorId(@PathVariable Long doctorId);
    
    @PutMapping("/api/doctors/availability/{id}/book")
    AvailabilityResponse markAvailabilityAsBooked(@PathVariable Long id);
    
    @PutMapping("/api/doctors/availability/{id}/unbook")
    AvailabilityResponse markAvailabilityAsAvailable(@PathVariable Long id);
}

