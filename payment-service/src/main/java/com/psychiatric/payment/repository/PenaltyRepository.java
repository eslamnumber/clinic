package com.psychiatric.payment.repository;

import com.psychiatric.payment.entity.Penalty;
import com.psychiatric.payment.entity.Penalty.PenaltyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PenaltyRepository extends JpaRepository<Penalty, Long> {
    List<Penalty> findByPatientId(Long patientId);
    List<Penalty> findByAppointmentId(Long appointmentId);
    List<Penalty> findByPatientIdAndStatus(Long patientId, PenaltyStatus status);
    Optional<Penalty> findByAppointmentIdAndCancellationHistoryId(Long appointmentId, Long cancellationHistoryId);
}

