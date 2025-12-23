package com.psychiatric.payment.service;

import com.psychiatric.payment.dto.PaymentRequest;
import com.psychiatric.payment.dto.PaymentResponse;
import com.psychiatric.payment.dto.ProcessPaymentRequest;
import com.psychiatric.payment.entity.Payment;
import com.psychiatric.payment.entity.Payment.PaymentStatus;
import com.psychiatric.payment.repository.PaymentRepository;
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
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public PaymentResponse createPayment(Long patientId, PaymentRequest request) {
        Payment payment = new Payment();
        payment.setPatientId(patientId);
        payment.setAppointmentId(request.getAppointmentId());
        payment.setAmount(request.getAmount());
        payment.setPaymentType(request.getPaymentType());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransactionId(request.getTransactionId());
        payment.setStatus(PaymentStatus.PENDING);

        payment = paymentRepository.save(payment);
        log.info("Created payment: ID={}, Patient={}, Amount={}, Type={}", 
                payment.getId(), patientId, payment.getAmount(), payment.getPaymentType());
        
        return mapToResponse(payment);
    }

    @Transactional
    public PaymentResponse processPayment(Long paymentId, ProcessPaymentRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found with ID: " + paymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Only PENDING payments can be processed. Current status: " + payment.getStatus());
        }

        // Simulate payment processing (in production, integrate with payment gateway)
        try {
            // TODO: Integrate with actual payment gateway (Stripe, PayPal, etc.)
            // For now, simulate successful payment
            payment.setStatus(PaymentStatus.COMPLETED);
            payment.setPaymentMethod(request.getPaymentMethod());
            payment.setTransactionId(request.getTransactionId() != null ? request.getTransactionId() : generateTransactionId());
            
            payment = paymentRepository.save(payment);
            log.info("Payment processed successfully: ID={}, Transaction={}", payment.getId(), payment.getTransactionId());
            
            return mapToResponse(payment);
        } catch (Exception e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment = paymentRepository.save(payment);
            log.error("Payment processing failed: ID={}, Error={}", payment.getId(), e.getMessage());
            throw new IllegalStateException("Payment processing failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public PaymentResponse markPaymentAsFailed(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found with ID: " + paymentId));

        payment.setStatus(PaymentStatus.FAILED);
        payment = paymentRepository.save(payment);
        
        return mapToResponse(payment);
    }

    @Transactional
    public PaymentResponse refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found with ID: " + paymentId));

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Only COMPLETED payments can be refunded. Current status: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment = paymentRepository.save(payment);
        
        log.info("Payment refunded: ID={}, Amount={}", payment.getId(), payment.getAmount());
        
        return mapToResponse(payment);
    }

    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found with ID: " + id));
        return mapToResponse(payment);
    }

    public List<PaymentResponse> getPaymentsByPatientId(Long patientId) {
        return paymentRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<PaymentResponse> getPaymentsByAppointmentId(Long appointmentId) {
        return paymentRepository.findByAppointmentId(appointmentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 10000);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .patientId(payment.getPatientId())
                .appointmentId(payment.getAppointmentId())
                .amount(payment.getAmount())
                .paymentType(payment.getPaymentType())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}

