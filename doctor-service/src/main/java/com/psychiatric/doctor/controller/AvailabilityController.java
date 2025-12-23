package com.psychiatric.doctor.controller;

import com.psychiatric.doctor.dto.AvailabilityRequest;
import com.psychiatric.doctor.dto.AvailabilityResponse;
import com.psychiatric.doctor.service.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @PostMapping("/{doctorId}/availability")
    public ResponseEntity<AvailabilityResponse> createAvailability(
            @PathVariable Long doctorId,
            @Valid @RequestBody AvailabilityRequest request) {
        AvailabilityResponse response = availabilityService.createAvailability(doctorId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{doctorId}/availability")
    public ResponseEntity<List<AvailabilityResponse>> getAvailabilityByDoctorId(@PathVariable Long doctorId) {
        List<AvailabilityResponse> availability = availabilityService.getAvailabilityByDoctorId(doctorId);
        return ResponseEntity.ok(availability);
    }

    @GetMapping("/{doctorId}/availability/available")
    public ResponseEntity<List<AvailabilityResponse>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        
        // Default to start of today and 30 days ahead if not provided
        if (startDate == null) {
            startDate = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        }
        if (endDate == null) {
            endDate = startDate.plusDays(30);
        }
        
        List<AvailabilityResponse> availability = availabilityService.getAvailableSlots(doctorId, startDate, endDate);
        return ResponseEntity.ok(availability);
    }

    @PutMapping("/availability/{id}/book")
    public ResponseEntity<AvailabilityResponse> markAsBooked(@PathVariable Long id) {
        AvailabilityResponse response = availabilityService.markAsBooked(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/availability/{id}/unbook")
    public ResponseEntity<AvailabilityResponse> markAsAvailable(@PathVariable Long id) {
        AvailabilityResponse response = availabilityService.markAsAvailable(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/availability/{id}")
    public ResponseEntity<Void> deleteAvailability(@PathVariable Long id) {
        availabilityService.deleteAvailability(id);
        return ResponseEntity.noContent().build();
    }
}

