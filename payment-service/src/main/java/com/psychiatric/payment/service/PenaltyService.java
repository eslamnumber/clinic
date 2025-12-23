package com.psychiatric.payment.service;

import com.psychiatric.payment.dto.CancellationEvent;
import com.psychiatric.payment.dto.PenaltyResponse;
import com.psychiatric.payment.dto.ProcessPaymentRequest;
import com.psychiatric.payment.entity.Penalty;
import com.psychiatric.payment.entity.Penalty.PenaltyStatus;
import com.psychiatric.payment.entity.Penalty.PenaltyType;
import com.psychiatric.payment.repository.PenaltyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PenaltyService {

    private final PenaltyRepository penaltyRepository;
    private final PaymentService paymentService;

    @Transactional
    public PenaltyResponse createPenaltyFromCancellation(CancellationEvent event) {
        // Skip if no penalty
        if ("NO_PENALTY".equals(event.getPenaltyType()) || 
            event.getPenaltyAmount() == null || 
            event.getPenaltyAmount().compareTo(java.math.BigDecimal.ZERO) == 0) {
            log.info("No penalty for cancellation: Appointment ID={}", event.getAppointmentId());
            return null;
        }

        // Check if penalty already exists for this appointment
        List<Penalty> existingPenalties = penaltyRepository.findByAppointmentId(event.getAppointmentId());
        if (!existingPenalties.isEmpty()) {
            log.warn("Penalty already exists for appointment: {}", event.getAppointmentId());
            // Return existing penalty instead of creating duplicate
            return mapToResponse(existingPenalties.get(0));
        }

        Penalty penalty = new Penalty();
        penalty.setPatientId(event.getPatientId());
        penalty.setAppointmentId(event.getAppointmentId());
        penalty.setAmount(event.getPenaltyAmount());
        penalty.setPenaltyType(PenaltyType.valueOf(event.getPenaltyType()));
        penalty.setStatus(PenaltyStatus.PENDING);

        penalty = penaltyRepository.save(penalty);
        log.info("Created penalty from cancellation: ID={}, Appointment={}, Amount={}, Type={}", 
                penalty.getId(), event.getAppointmentId(), penalty.getAmount(), penalty.getPenaltyType());
        
        return mapToResponse(penalty);
    }

    @Transactional
    public PenaltyResponse processPenaltyPayment(Long penaltyId, ProcessPaymentRequest request) {
        Penalty penalty = penaltyRepository.findById(penaltyId)
                .orElseThrow(() -> new IllegalArgumentException("Penalty not found with ID: " + penaltyId));

        if (penalty.getStatus() != PenaltyStatus.PENDING) {
            throw new IllegalStateException("Only PENDING penalties can be processed. Current status: " + penalty.getStatus());
        }

        // Create payment record for penalty
        com.psychiatric.payment.dto.PaymentRequest paymentRequest = new com.psychiatric.payment.dto.PaymentRequest();
        paymentRequest.setAmount(penalty.getAmount());
        paymentRequest.setPaymentType(com.psychiatric.payment.entity.Payment.PaymentType.PENALTY);
        paymentRequest.setAppointmentId(penalty.getAppointmentId());
        paymentRequest.setPaymentMethod(request.getPaymentMethod());
        paymentRequest.setTransactionId(request.getTransactionId());

        try {
            // Process payment
            com.psychiatric.payment.dto.PaymentResponse paymentResponse = paymentService.createPayment(
                    penalty.getPatientId(), paymentRequest);
            
            // Process the payment
            com.psychiatric.payment.dto.ProcessPaymentRequest processRequest = new ProcessPaymentRequest();
            processRequest.setPaymentMethod(request.getPaymentMethod());
            processRequest.setTransactionId(request.getTransactionId());
            paymentService.processPayment(paymentResponse.getId(), processRequest);

            // Update penalty status
            penalty.setStatus(PenaltyStatus.PAID);
            penalty.setPaymentMethod(request.getPaymentMethod());
            penalty.setTransactionId(paymentResponse.getTransactionId());
            penalty.setPaidAt(LocalDateTime.now());
            penalty = penaltyRepository.save(penalty);

            log.info("Penalty payment processed: ID={}, Transaction={}", penalty.getId(), penalty.getTransactionId());
            
            return mapToResponse(penalty);
        } catch (Exception e) {
            log.error("Failed to process penalty payment: ID={}, Error={}", penalty.getId(), e.getMessage());
            throw new IllegalStateException("Failed to process penalty payment: " + e.getMessage(), e);
        }
    }

    @Transactional
    public PenaltyResponse waivePenalty(Long penaltyId) {
        Penalty penalty = penaltyRepository.findById(penaltyId)
                .orElseThrow(() -> new IllegalArgumentException("Penalty not found with ID: " + penaltyId));

        if (penalty.getStatus() != PenaltyStatus.PENDING) {
            throw new IllegalStateException("Only PENDING penalties can be waived. Current status: " + penalty.getStatus());
        }

        penalty.setStatus(PenaltyStatus.WAIVED);
        penalty = penaltyRepository.save(penalty);
        
        log.info("Penalty waived: ID={}, Amount={}", penalty.getId(), penalty.getAmount());
        
        return mapToResponse(penalty);
    }

    public PenaltyResponse getPenaltyById(Long id) {
        Penalty penalty = penaltyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Penalty not found with ID: " + id));
        return mapToResponse(penalty);
    }

    public List<PenaltyResponse> getPenaltiesByPatientId(Long patientId) {
        return penaltyRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PenaltyResponse> getPenaltiesByAppointmentId(Long appointmentId) {
        return penaltyRepository.findByAppointmentId(appointmentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PenaltyResponse> getPendingPenaltiesByPatientId(Long patientId) {
        return penaltyRepository.findByPatientIdAndStatus(patientId, PenaltyStatus.PENDING).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PenaltyResponse mapToResponse(Penalty penalty) {
        return PenaltyResponse.builder()
                .id(penalty.getId())
                .patientId(penalty.getPatientId())
                .appointmentId(penalty.getAppointmentId())
                .cancellationHistoryId(penalty.getCancellationHistoryId())
                .amount(penalty.getAmount())
                .penaltyType(penalty.getPenaltyType())
                .status(penalty.getStatus())
                .paymentMethod(penalty.getPaymentMethod())
                .transactionId(penalty.getTransactionId())
                .createdAt(penalty.getCreatedAt())
                .paidAt(penalty.getPaidAt())
                .build();
    }
}

