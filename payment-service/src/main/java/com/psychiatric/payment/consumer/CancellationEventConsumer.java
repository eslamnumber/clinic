package com.psychiatric.payment.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.psychiatric.payment.dto.CancellationEvent;
import com.psychiatric.payment.dto.PenaltyResponse;
import com.psychiatric.payment.service.PenaltyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CancellationEventConsumer {

    private final PenaltyService penaltyService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitListener(queues = "payment.queue")
    public void handleCancellationEvent(CancellationEvent event) {
        try {
            log.info("Received cancellation event: Appointment ID={}, Patient ID={}, Penalty Amount={}", 
                    event.getAppointmentId(), event.getPatientId(), event.getPenaltyAmount());
            
            // Create penalty from cancellation
            PenaltyResponse penalty = penaltyService.createPenaltyFromCancellation(event);
            
            if (penalty != null) {
                log.info("Penalty created for cancellation: Penalty ID={}, Appointment ID={}, Amount={}", 
                        penalty.getId(), event.getAppointmentId(), penalty.getAmount());
            } else {
                log.info("No penalty created (NO_PENALTY or zero amount): Appointment ID={}", event.getAppointmentId());
            }
        } catch (Exception e) {
            log.error("Error processing cancellation event: {}", e.getMessage(), e);
        }
    }
}

