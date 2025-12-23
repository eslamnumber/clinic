package com.psychiatric.appointment.repository;

import com.psychiatric.appointment.entity.CancellationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CancellationHistoryRepository extends JpaRepository<CancellationHistory, Long> {
    List<CancellationHistory> findByPatientId(Long patientId);
    List<CancellationHistory> findByAppointmentId(Long appointmentId);
}

