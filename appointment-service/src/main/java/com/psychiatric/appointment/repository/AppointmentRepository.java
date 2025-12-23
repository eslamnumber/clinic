package com.psychiatric.appointment.repository;

import com.psychiatric.appointment.entity.Appointment;
import com.psychiatric.appointment.entity.Appointment.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientId(Long patientId);
    List<Appointment> findByDoctorId(Long doctorId);
    List<Appointment> findByPatientIdAndStatus(Long patientId, AppointmentStatus status);
    List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.availabilityId = :availabilityId AND a.status NOT IN ('CANCELLED', 'COMPLETED')")
    Optional<Appointment> findActiveByAvailabilityId(@Param("availabilityId") Long availabilityId);
    
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.appointmentDateTime >= :startDate AND a.appointmentDateTime <= :endDate ORDER BY a.appointmentDateTime")
    List<Appointment> findByPatientIdAndDateRange(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDateTime >= :startDate AND a.appointmentDateTime <= :endDate ORDER BY a.appointmentDateTime")
    List<Appointment> findByDoctorIdAndDateRange(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}

