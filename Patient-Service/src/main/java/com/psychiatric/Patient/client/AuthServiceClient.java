package com.psychiatric.Patient.client;

import com.psychiatric.Patient.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "auth-service", path = "/auth")
public interface AuthServiceClient {
    
    @PostMapping("/register")
    Map<String, Object> register(@RequestBody Map<String, Object> registerRequest);
    
    @GetMapping("/users/{userId}")
    UserResponse getUserById(@PathVariable Long userId);
    
    @GetMapping("/users/{userId}/exists")
    Boolean userExists(@PathVariable Long userId);
}

