package com.psychiatric.appointment.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchange
    public static final String APPOINTMENT_EXCHANGE = "appointment.exchange";

    // Queues
    public static final String NOTIFICATION_QUEUE = "notification.queue";
    public static final String PAYMENT_QUEUE = "payment.queue";
    public static final String APPOINTMENT_CREATED_QUEUE = "appointment.created.queue";
    public static final String APPOINTMENT_CANCELLED_QUEUE = "appointment.cancelled.queue";

    // Routing Keys
    public static final String ROUTING_KEY_APPOINTMENT_CREATED = "appointment.created";
    public static final String ROUTING_KEY_APPOINTMENT_CONFIRMED = "appointment.confirmed";
    public static final String ROUTING_KEY_APPOINTMENT_CANCELLED = "appointment.cancelled";
    public static final String ROUTING_KEY_APPOINTMENT_COMPLETED = "appointment.completed";
    public static final String ROUTING_KEY_APPOINTMENT_NOSHOW = "appointment.noshow";

    // Exchange Bean
    @Bean
    public TopicExchange appointmentExchange() {
        return ExchangeBuilder.topicExchange(APPOINTMENT_EXCHANGE)
                .durable(true)
                .build();
    }

    // Queue Beans
    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(NOTIFICATION_QUEUE)
                .build();
    }

    @Bean
    public Queue paymentQueue() {
        return QueueBuilder.durable(PAYMENT_QUEUE)
                .build();
    }

    @Bean
    public Queue appointmentCreatedQueue() {
        return QueueBuilder.durable(APPOINTMENT_CREATED_QUEUE)
                .build();
    }

    @Bean
    public Queue appointmentCancelledQueue() {
        return QueueBuilder.durable(APPOINTMENT_CANCELLED_QUEUE)
                .build();
    }

    // Binding Beans - Route messages from exchange to queues
    @Bean
    public Binding notificationBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(appointmentExchange())
                .with("appointment.*"); // All appointment events go to notification queue
    }

    @Bean
    public Binding paymentBinding() {
        return BindingBuilder
                .bind(paymentQueue())
                .to(appointmentExchange())
                .with("appointment.cancelled"); // Only cancelled appointments go to payment queue
    }

    @Bean
    public Binding appointmentCreatedBinding() {
        return BindingBuilder
                .bind(appointmentCreatedQueue())
                .to(appointmentExchange())
                .with(ROUTING_KEY_APPOINTMENT_CREATED);
    }

    @Bean
    public Binding appointmentCancelledBinding() {
        return BindingBuilder
                .bind(appointmentCancelledQueue())
                .to(appointmentExchange())
                .with(ROUTING_KEY_APPOINTMENT_CANCELLED);
    }

    // RabbitTemplate Bean with JSON message converter
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    // Message Converter Bean (JSON support)
    // 
    // NOTE: Jackson2JsonMessageConverter is deprecated in Spring AMQP 4.0 but still functional.
    // No replacement is available yet. This will be migrated when Spring AMQP 5.0 provides an alternative.
    // The deprecation warning is expected and can be ignored until migration.
    @Bean
    public MessageConverter messageConverter() {
        ObjectMapper objectMapper = JsonMapper.builder()
                .findAndAddModules()
                .build();
        // Using ObjectMapper constructor (recommended) instead of deprecated no-arg constructor
        return new org.springframework.amqp.support.converter.Jackson2JsonMessageConverter(objectMapper);
    }
}

