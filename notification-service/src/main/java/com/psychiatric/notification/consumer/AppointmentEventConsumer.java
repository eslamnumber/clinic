package com.psychiatric.notification.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.psychiatric.notification.dto.AppointmentEvent;
import com.psychiatric.notification.dto.CancellationEvent;
import com.psychiatric.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentEventConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper = JsonMapper.builder()
            .findAndAddModules()
            .build();

    @RabbitListener(queues = "notification.queue")
    public void handleAppointmentEvent(Message message) {
        log.info("✅ Received message from notification queue. Routing key: {}, Headers: {}", 
                message.getMessageProperties().getReceivedRoutingKey(),
                message.getMessageProperties().getHeaders());

        try {
            // Extract body as string
            String body = new String(message.getBody(), StandardCharsets.UTF_8);
            log.info("Message body: {}", body);

            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> eventMap = objectMapper.readValue(body, java.util.Map.class);
            log.info("Deserialized to Map. Keys: {}, Status: {}", 
                    eventMap.keySet(), eventMap.get("status"));

            if (eventMap.containsKey("penaltyType") || eventMap.containsKey("cancelledAt")) {
                log.info("Detected CancellationEvent from map");
                CancellationEvent cancellationEvent = mapToCancellationEvent(eventMap);
                notificationService.handleAppointmentCancelled(cancellationEvent);
                return;
            }

            // Otherwise, treat as AppointmentEvent
            log.info("Treating as AppointmentEvent. Status: {}", eventMap.get("status"));
            AppointmentEvent appointmentEvent = mapToAppointmentEvent(eventMap);
            if (appointmentEvent != null) {
                handleAppointmentEvent(appointmentEvent);
            } else {
                log.error("Failed to map event to AppointmentEvent. Event map: {}", eventMap);
            }
        } catch (Exception e) {
            log.error("❌ Error processing appointment event: {}", e.getMessage(), e);
            try {
                log.error("Message body: {}", new String(message.getBody(), StandardCharsets.UTF_8));
            } catch (Exception ex) {
                log.error("Could not read message body");
            }
        }
    }

    private void handleAppointmentEvent(AppointmentEvent event) {
        String status = event.getStatus();
        if (status == null) {
            log.warn("Appointment event has null status");
            return;
        }

        log.info("Processing AppointmentEvent with status: {}", status);
        switch (status.toUpperCase()) {
            case "PENDING":
            case "CREATED":
                log.info("Calling handleAppointmentCreated for appointmentId: {}", event.getAppointmentId());
                notificationService.handleAppointmentCreated(event);
                break;
            case "CONFIRMED":
                log.info("Calling handleAppointmentConfirmed for appointmentId: {}", event.getAppointmentId());
                notificationService.handleAppointmentConfirmed(event);
                break;
            case "COMPLETED":
                log.info("Calling handleAppointmentCompleted for appointmentId: {}", event.getAppointmentId());
                notificationService.handleAppointmentCompleted(event);
                break;
            case "NO_SHOW":
            case "NOSHOW":
                log.info("Calling handleAppointmentNoShow for appointmentId: {}", event.getAppointmentId());
                notificationService.handleAppointmentNoShow(event);
                break;
            default:
                log.warn("Unknown appointment status: {}", status);
        }
    }

    private AppointmentEvent mapToAppointmentEvent(java.util.Map<String, Object> map) {
        try {
            AppointmentEvent event = AppointmentEvent.builder()
                    .appointmentId(getLongValue(map, "appointmentId"))
                    .patientId(getLongValue(map, "patientId"))
                    .doctorId(getLongValue(map, "doctorId"))
                    .appointmentDateTime(parseDateTime(map.get("appointmentDateTime")))
                    .status((String) map.get("status"))
                    .fee(parseBigDecimal(map.get("fee")))
                    .eventTime(parseDateTime(map.get("eventTime")))
                    .build();
            log.info("Successfully mapped to AppointmentEvent: appointmentId={}, patientId={}, status={}", 
                    event.getAppointmentId(), event.getPatientId(), event.getStatus());
            return event;
        } catch (Exception e) {
            log.error("Failed to map to AppointmentEvent: {}", e.getMessage(), e);
            log.error("Map content: {}", map);
            return null;
        }
    }

    private CancellationEvent mapToCancellationEvent(java.util.Map<String, Object> map) {
        return CancellationEvent.builder()
                .appointmentId(getLongValue(map, "appointmentId"))
                .patientId(getLongValue(map, "patientId"))
                .doctorId(getLongValue(map, "doctorId"))
                .appointmentDateTime(parseDateTime(map.get("appointmentDateTime")))
                .cancelledAt(parseDateTime(map.get("cancelledAt")))
                .hoursBeforeAppointment(getLongValue(map, "hoursBeforeAppointment"))
                .penaltyType((String) map.get("penaltyType"))
                .penaltyAmount(parseBigDecimal(map.get("penaltyAmount")))
                .appointmentFee(parseBigDecimal(map.get("appointmentFee")))
                .reason((String) map.get("reason"))
                .build();
    }

    private Long getLongValue(java.util.Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private java.time.LocalDateTime parseDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof java.time.LocalDateTime) {
            return (java.time.LocalDateTime) value;
        }
        if (value instanceof String) {
            try {
                return java.time.LocalDateTime.parse((String) value);
            } catch (Exception e) {
                log.warn("Failed to parse datetime string: {}", value);
                return null;
            }
        }
        // Handle array format: [2025,12,25,14,0] = [year, month, day, hour, minute]
        if (value instanceof java.util.List) {
            try {
                @SuppressWarnings("unchecked")
                java.util.List<Number> dateArray = (java.util.List<Number>) value;
                if (dateArray.size() >= 5) {
                    int year = dateArray.get(0).intValue();
                    int month = dateArray.get(1).intValue();
                    int day = dateArray.get(2).intValue();
                    int hour = dateArray.get(3).intValue();
                    int minute = dateArray.get(4).intValue();
                    int second = dateArray.size() > 5 ? dateArray.get(5).intValue() : 0;
                    int nano = dateArray.size() > 6 ? dateArray.get(6).intValue() : 0;
                    java.time.LocalDateTime dateTime = java.time.LocalDateTime.of(year, month, day, hour, minute, second, nano);
                    log.debug("Parsed datetime array to: {}", dateTime);
                    return dateTime;
                }
            } catch (Exception e) {
                log.warn("Failed to parse datetime array: {}", value, e);
                return null;
            }
        }
        return null;
    }

    private java.math.BigDecimal parseBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof java.math.BigDecimal) {
            return (java.math.BigDecimal) value;
        }
        if (value instanceof Number) {
            return java.math.BigDecimal.valueOf(((Number) value).doubleValue());
        }
        if (value instanceof String) {
            try {
                return new java.math.BigDecimal((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
