package com.psychiatric.Patient.service;

import com.psychiatric.Patient.dto.PatientRegistrationRequest;
import com.psychiatric.Patient.dto.PatientRegistrationResponse;
import com.psychiatric.Patient.dto.PatientResponse;
import com.psychiatric.Patient.dto.UpdatePatientRequest;
import com.psychiatric.Patient.entity.Patient;
import com.psychiatric.Patient.repository.PatientRepository;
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
public class PatientService {

    private final PatientRepository patientRepository;
    private final com.psychiatric.Patient.client.AuthServiceClient authServiceClient;

    @Transactional
    public PatientRegistrationResponse registerPatient(PatientRegistrationRequest request) {
        // Step 1: Register user in Auth Service
        Map<String, Object> authRequest = new HashMap<>();
        authRequest.put("username", request.getUsername());
        authRequest.put("email", request.getEmail());
        authRequest.put("password", request.getPassword());
        authRequest.put("role", "PATIENT"); // Always PATIENT for patient registration
        
        Map<String, Object> authResponse;
        try {
            authResponse = authServiceClient.register(authRequest);
            log.info("User registered in Auth Service: userId={}, username={}", 
                    authResponse.get("userId"), request.getUsername());
        } catch (com.psychiatric.Patient.exception.FeignException e) {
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
        
        // Step 2: Create patient profile
        // Check if patient already exists for this user
        if (patientRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("Patient profile already exists for user ID: " + userId);
        }

        Patient patient = new Patient();
        patient.setUserId(userId);
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setPhone(request.getPhone());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setAddress(request.getAddress());
        patient.setMedicalHistory(request.getMedicalHistory());
        patient.setEmergencyContact(request.getEmergencyContact());
        patient.setEmergencyPhone(request.getEmergencyPhone());

        patient = patientRepository.save(patient);
        PatientResponse patientResponse = mapToResponse(patient);
        
        // Step 3: Build combined response
        return PatientRegistrationResponse.builder()
                .accessToken((String) authResponse.get("accessToken"))
                .tokenType((String) authResponse.get("tokenType"))
                .expiresIn(authResponse.get("expiresIn") != null ? 
                        ((Number) authResponse.get("expiresIn")).longValue() : null)
                .userId(userId)
                .username((String) authResponse.get("username"))
                .email((String) authResponse.get("email"))
                .role((String) authResponse.get("role"))
                .patientId(patientResponse.getId())
                .firstName(patientResponse.getFirstName())
                .lastName(patientResponse.getLastName())
                .phone(patientResponse.getPhone())
                .dateOfBirth(patientResponse.getDateOfBirth())
                .address(patientResponse.getAddress())
                .medicalHistory(patientResponse.getMedicalHistory())
                .emergencyContact(patientResponse.getEmergencyContact())
                .emergencyPhone(patientResponse.getEmergencyPhone())
                .createdAt(patientResponse.getCreatedAt())
                .build();
    }

    public PatientResponse getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + id));
        return mapToResponse(patient);
    }

    public PatientResponse getPatientByUserId(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found for user ID: " + userId));
        return mapToResponse(patient);
    }

    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PatientResponse updatePatient(Long id, UpdatePatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with ID: " + id));

        if (request.getPhone() != null) {
            patient.setPhone(request.getPhone());
        }
        if (request.getDateOfBirth() != null) {
            patient.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getAddress() != null) {
            patient.setAddress(request.getAddress());
        }
        if (request.getMedicalHistory() != null) {
            patient.setMedicalHistory(request.getMedicalHistory());
        }
        if (request.getEmergencyContact() != null) {
            patient.setEmergencyContact(request.getEmergencyContact());
        }
        if (request.getEmergencyPhone() != null) {
            patient.setEmergencyPhone(request.getEmergencyPhone());
        }

        patient = patientRepository.save(patient);
        return mapToResponse(patient);
    }

    @Transactional
    public PatientResponse updatePatientByUserId(Long userId, UpdatePatientRequest request) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found for user ID: " + userId));

        if (request.getPhone() != null) {
            patient.setPhone(request.getPhone());
        }
        if (request.getDateOfBirth() != null) {
            patient.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getAddress() != null) {
            patient.setAddress(request.getAddress());
        }
        if (request.getMedicalHistory() != null) {
            patient.setMedicalHistory(request.getMedicalHistory());
        }
        if (request.getEmergencyContact() != null) {
            patient.setEmergencyContact(request.getEmergencyContact());
        }
        if (request.getEmergencyPhone() != null) {
            patient.setEmergencyPhone(request.getEmergencyPhone());
        }

        patient = patientRepository.save(patient);
        return mapToResponse(patient);
    }

    @Transactional
    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new IllegalArgumentException("Patient not found with ID: " + id);
        }
        patientRepository.deleteById(id);
    }

    private PatientResponse mapToResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .userId(patient.getUserId())
                .firstName(patient.getFirstName())
                .lastName(patient.getLastName())
                .phone(patient.getPhone())
                .dateOfBirth(patient.getDateOfBirth())
                .address(patient.getAddress())
                .medicalHistory(patient.getMedicalHistory())
                .emergencyContact(patient.getEmergencyContact())
                .emergencyPhone(patient.getEmergencyPhone())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
}

