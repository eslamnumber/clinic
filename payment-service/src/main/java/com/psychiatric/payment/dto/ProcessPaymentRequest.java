package com.psychiatric.payment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProcessPaymentRequest {
    
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
    
    private String transactionId;
}

