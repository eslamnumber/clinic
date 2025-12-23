package com.psychiatric.payment.controller;

import com.psychiatric.payment.dto.PenaltyResponse;
import com.psychiatric.payment.dto.ProcessPaymentRequest;
import com.psychiatric.payment.service.PenaltyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/penalties")
@RequiredArgsConstructor
public class PenaltyController {

    private final PenaltyService penaltyService;

    @PostMapping("/{id}/pay")
    public ResponseEntity<PenaltyResponse> processPenaltyPayment(
            @PathVariable Long id,
            @Valid @RequestBody ProcessPaymentRequest request) {
        PenaltyResponse response = penaltyService.processPenaltyPayment(id, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/waive")
    public ResponseEntity<PenaltyResponse> waivePenalty(@PathVariable Long id) {
        PenaltyResponse response = penaltyService.waivePenalty(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PenaltyResponse> getPenaltyById(@PathVariable Long id) {
        PenaltyResponse response = penaltyService.getPenaltyById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/mine")
    public ResponseEntity<List<PenaltyResponse>> getMyPenalties(
            @RequestHeader("X-User-Id") Long patientId) {
        List<PenaltyResponse> penalties = penaltyService.getPenaltiesByPatientId(patientId);
        return ResponseEntity.ok(penalties);
    }

    @GetMapping("/mine/pending")
    public ResponseEntity<List<PenaltyResponse>> getMyPendingPenalties(
            @RequestHeader("X-User-Id") Long patientId) {
        List<PenaltyResponse> penalties = penaltyService.getPendingPenaltiesByPatientId(patientId);
        return ResponseEntity.ok(penalties);
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<List<PenaltyResponse>> getPenaltiesByAppointmentId(@PathVariable Long appointmentId) {
        List<PenaltyResponse> penalties = penaltyService.getPenaltiesByAppointmentId(appointmentId);
        return ResponseEntity.ok(penalties);
    }
}

