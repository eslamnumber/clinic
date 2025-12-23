package com.psychiatric.appointment.controller;

import com.psychiatric.appointment.dto.AppointmentRequest;
import com.psychiatric.appointment.dto.AppointmentResponse;
import com.psychiatric.appointment.dto.CancelAppointmentRequest;
import com.psychiatric.appointment.dto.CancellationHistoryResponse;
import com.psychiatric.appointment.service.AppointmentService;
import com.psychiatric.appointment.service.CancellationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final CancellationService cancellationService;

    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @RequestHeader("X-User-Id") Long patientId,
            @Valid @RequestBody AppointmentRequest request) {
        AppointmentResponse response = appointmentService.bookAppointment(patientId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {
        List<AppointmentResponse> appointments = appointmentService.getAllAppointments();
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(@PathVariable Long id) {
        AppointmentResponse response = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/mine")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            @RequestHeader("X-User-Id") Long patientId) {
        List<AppointmentResponse> appointments = appointmentService.getAppointmentsByPatientId(patientId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/doctor/me")
    public ResponseEntity<List<AppointmentResponse>> getDoctorAppointments(
            @RequestHeader("X-User-Id") Long doctorId) {
        List<AppointmentResponse> appointments = appointmentService.getAppointmentsByDoctorId(doctorId);
        return ResponseEntity.ok(appointments);
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<AppointmentResponse> confirmAppointment(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long doctorId) {
        AppointmentResponse response = appointmentService.confirmAppointment(id, doctorId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long patientId,
            @Valid @RequestBody CancelAppointmentRequest request) {
        AppointmentResponse response = appointmentService.cancelAppointment(id, patientId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long doctorId) {
        AppointmentResponse response = appointmentService.completeAppointment(id, doctorId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/noshow")
    public ResponseEntity<AppointmentResponse> markAsNoShow(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long doctorId) {
        AppointmentResponse response = appointmentService.markAsNoShow(id, doctorId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/cancellation")
    public ResponseEntity<CancellationHistoryResponse> getCancellationHistory(@PathVariable Long id) {
        CancellationHistoryResponse response = cancellationService.getCancellationHistory(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cancellations/mine")
    public ResponseEntity<List<CancellationHistoryResponse>> getMyCancellations(
            @RequestHeader("X-User-Id") Long patientId) {
        List<CancellationHistoryResponse> cancellations = cancellationService.getCancellationHistoryByPatientId(patientId);
        return ResponseEntity.ok(cancellations);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Appointment Service is running");
    }
}

