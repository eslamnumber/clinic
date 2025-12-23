package com.psychiatric.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "doctor-service", path = "/api/doctors")
public interface DoctorServiceClient {

    @GetMapping("/{id}")
    Map<String, Object> getDoctorById(@PathVariable Long id);
}

