package com.psychiatric.doctor.service;

import com.psychiatric.doctor.dto.DoctorRegistrationRequest;
import com.psychiatric.doctor.dto.DoctorRegistrationResponse;
import com.psychiatric.doctor.dto.DoctorResponse;
import com.psychiatric.doctor.dto.UpdateDoctorRequest;
import com.psychiatric.doctor.entity.Doctor;
import com.psychiatric.doctor.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final com.psychiatric.doctor.client.AuthServiceClient authServiceClient;

    @Transactional
    public DoctorRegistrationResponse registerDoctor(DoctorRegistrationRequest request) {
        // Step 1: Register user in Auth Service
        Map<String, Object> authRequest = new HashMap<>();
        authRequest.put("username", request.getUsername());
        authRequest.put("email", request.getEmail());
        authRequest.put("password", request.getPassword());
        authRequest.put("role", "DOCTOR"); // Always DOCTOR for doctor registration
        
        Map<String, Object> authResponse;
        try {
            authResponse = authServiceClient.register(authRequest);
            log.info("User registered in Auth Service: userId={}, username={}", 
                    authResponse.get("userId"), request.getUsername());
        } catch (com.psychiatric.doctor.exception.FeignException e) {
            log.error("Failed to register user in Auth Service: {}", e.getMessage());
            throw new IllegalArgumentException("Failed to register user: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error registering user in Auth Service: {}", e.getMessage());
            throw new IllegalArgumentException("Failed to register user: " + e.getMessage());
        }
        
        // Extract userId from auth response
        Long userId;
        if (authResponse.get("userId") instanceof Number) {
            userId = ((Number) authResponse.get("userId")).longValue();
        } else if (authResponse.get("userId") instanceof String) {
            userId = Long.parseLong((String) authResponse.get("userId"));
        } else {
            throw new IllegalStateException("Invalid userId format in auth response");
        }
        
        // Step 2: Create doctor profile
        // Check if doctor already exists for this user
        if (doctorRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("Doctor profile already exists for user ID: " + userId);
        }

        // Check if license number is unique (if provided)
        if (request.getLicenseNumber() != null && !request.getLicenseNumber().isEmpty()) {
            if (doctorRepository.findByLicenseNumber(request.getLicenseNumber()).isPresent()) {
                throw new IllegalArgumentException("License number already exists: " + request.getLicenseNumber());
            }
        }

        Doctor doctor = new Doctor();
        doctor.setUserId(userId);
        doctor.setFirstName(request.getFirstName());
        doctor.setLastName(request.getLastName());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setPhone(request.getPhone());
        doctor.setConsultationFee(request.getConsultationFee() != null ? request.getConsultationFee() : java.math.BigDecimal.ZERO);
        doctor.setBio(request.getBio());
        doctor.setYearsOfExperience(request.getYearsOfExperience());

        doctor = doctorRepository.save(doctor);
        DoctorResponse doctorResponse = mapToResponse(doctor);
        
        // Step 3: Build combined response
        return DoctorRegistrationResponse.builder()
                .accessToken((String) authResponse.get("accessToken"))
                .tokenType((String) authResponse.get("tokenType"))
                .expiresIn(authResponse.get("expiresIn") != null ? 
                        ((Number) authResponse.get("expiresIn")).longValue() : null)
                .userId(userId)
                .username((String) authResponse.get("username"))
                .email((String) authResponse.get("email"))
                .role((String) authResponse.get("role"))
                .doctorId(doctorResponse.getId())
                .firstName(doctorResponse.getFirstName())
                .lastName(doctorResponse.getLastName())
                .specialization(doctorResponse.getSpecialization())
                .licenseNumber(doctorResponse.getLicenseNumber())
                .phone(doctorResponse.getPhone())
                .consultationFee(doctorResponse.getConsultationFee())
                .bio(doctorResponse.getBio())
                .yearsOfExperience(doctorResponse.getYearsOfExperience())
                .createdAt(doctorResponse.getCreatedAt())
                .build();
    }

    public DoctorResponse getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + id));
        return mapToResponse(doctor);
    }

    public DoctorResponse getDoctorByUserId(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found for user ID: " + userId));
        return mapToResponse(doctor);
    }

    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DoctorResponse updateDoctor(Long id, UpdateDoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with ID: " + id));

        if (request.getPhone() != null) {
            doctor.setPhone(request.getPhone());
        }
        if (request.getSpecialization() != null) {
            doctor.setSpecialization(request.getSpecialization());
        }
        if (request.getConsultationFee() != null) {
            doctor.setConsultationFee(request.getConsultationFee());
        }
        if (request.getBio() != null) {
            doctor.setBio(request.getBio());
        }
        if (request.getYearsOfExperience() != null) {
            doctor.setYearsOfExperience(request.getYearsOfExperience());
        }

        doctor = doctorRepository.save(doctor);
        return mapToResponse(doctor);
    }

    @Transactional
    public DoctorResponse updateDoctorByUserId(Long userId, UpdateDoctorRequest request) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found for user ID: " + userId));

        if (request.getPhone() != null) {
            doctor.setPhone(request.getPhone());
        }
        if (request.getSpecialization() != null) {
            doctor.setSpecialization(request.getSpecialization());
        }
        if (request.getConsultationFee() != null) {
            doctor.setConsultationFee(request.getConsultationFee());
        }
        if (request.getBio() != null) {
            doctor.setBio(request.getBio());
        }
        if (request.getYearsOfExperience() != null) {
            doctor.setYearsOfExperience(request.getYearsOfExperience());
        }

        doctor = doctorRepository.save(doctor);
        return mapToResponse(doctor);
    }

    @Transactional
    public void deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new IllegalArgumentException("Doctor not found with ID: " + id);
        }
        doctorRepository.deleteById(id);
    }

    private DoctorResponse mapToResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .userId(doctor.getUserId())
                .firstName(doctor.getFirstName())
                .lastName(doctor.getLastName())
                .specialization(doctor.getSpecialization())
                .licenseNumber(doctor.getLicenseNumber())
                .phone(doctor.getPhone())
                .consultationFee(doctor.getConsultationFee())
                .bio(doctor.getBio())
                .yearsOfExperience(doctor.getYearsOfExperience())
                .createdAt(doctor.getCreatedAt())
                .updatedAt(doctor.getUpdatedAt())
                .build();
    }
}

