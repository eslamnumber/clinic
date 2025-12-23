package com.psychiatric.doctor.service;

import com.psychiatric.doctor.dto.AvailabilityRequest;
import com.psychiatric.doctor.dto.AvailabilityResponse;
import com.psychiatric.doctor.entity.Availability;
import com.psychiatric.doctor.entity.Doctor;
import com.psychiatric.doctor.repository.AvailabilityRepository;
import com.psychiatric.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final DoctorRepository doctorRepository;

    @Transactional
    public AvailabilityResponse createAvailability(Long doctorId, AvailabilityRequest request) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + doctorId));

        // Validate time range
        if (request.getEndTime().isBefore(request.getStartTime()) || 
            request.getEndTime().isEqual(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        // Check for overlapping slots
        List<Availability> existingSlots = availabilityRepository.findByDoctorId(doctorId);
        for (Availability existing : existingSlots) {
            if (isOverlapping(existing.getStartTime(), existing.getEndTime(), 
                             request.getStartTime(), request.getEndTime())) {
                throw new IllegalArgumentException("Time slot overlaps with existing availability");
            }
        }

        Availability availability = new Availability();
        availability.setDoctor(doctor);
        availability.setStartTime(request.getStartTime());
        availability.setEndTime(request.getEndTime());
        availability.setIsBooked(false);

        availability = availabilityRepository.save(availability);
        return mapToResponse(availability);
    }

    public List<AvailabilityResponse> getAvailabilityByDoctorId(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new IllegalArgumentException("Doctor not found with ID: " + doctorId);
        }
        return availabilityRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AvailabilityResponse> getAvailableSlots(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new IllegalArgumentException("Doctor not found with ID: " + doctorId);
        }
        // Also filter out past slots (slots that have already ended)
        LocalDateTime now = LocalDateTime.now();
        return availabilityRepository.findAvailableSlotsByDoctorIdAndDateRange(doctorId, startDate, endDate).stream()
                .filter(availability -> availability.getEndTime().isAfter(now)) // Only future slots
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteAvailability(Long id) {
        if (!availabilityRepository.existsById(id)) {
            throw new IllegalArgumentException("Availability not found with ID: " + id);
        }
        availabilityRepository.deleteById(id);
    }

    @Transactional
    public AvailabilityResponse markAsBooked(Long id) {
        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Availability not found with ID: " + id));
        availability.setIsBooked(true);
        availability = availabilityRepository.save(availability);
        return mapToResponse(availability);
    }

    @Transactional
    public AvailabilityResponse markAsAvailable(Long id) {
        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Availability not found with ID: " + id));
        availability.setIsBooked(false);
        availability = availabilityRepository.save(availability);
        return mapToResponse(availability);
    }

    private boolean isOverlapping(LocalDateTime start1, LocalDateTime end1, 
                                  LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private AvailabilityResponse mapToResponse(Availability availability) {
        return AvailabilityResponse.builder()
                .id(availability.getId())
                .doctorId(availability.getDoctor().getId())
                .startTime(availability.getStartTime())
                .endTime(availability.getEndTime())
                .isBooked(availability.getIsBooked())
                .createdAt(availability.getCreatedAt())
                .build();
    }
}

