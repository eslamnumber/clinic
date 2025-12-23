package com.psychiatric.payment.repository;

import com.psychiatric.payment.entity.Payment;
import com.psychiatric.payment.entity.Payment.PaymentStatus;
import com.psychiatric.payment.entity.Payment.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByPatientId(Long patientId);
    List<Payment> findByAppointmentId(Long appointmentId);
    List<Payment> findByPatientIdAndStatus(Long patientId, PaymentStatus status);
    List<Payment> findByPaymentType(PaymentType paymentType);
    Optional<Payment> findByTransactionId(String transactionId);
}

