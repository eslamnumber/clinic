package com.psychiatric.doctor.repository;

import com.psychiatric.doctor.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByDoctorId(Long doctorId);
    
    @Query("SELECT a FROM Availability a WHERE a.doctor.id = :doctorId AND a.isBooked = false AND a.startTime >= :startDate AND a.startTime <= :endDate ORDER BY a.startTime")
    List<Availability> findAvailableSlotsByDoctorIdAndDateRange(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    List<Availability> findByDoctorIdAndIsBookedFalse(Long doctorId);
}

