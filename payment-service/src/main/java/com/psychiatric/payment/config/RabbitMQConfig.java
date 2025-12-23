package com.psychiatric.payment.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfig {

    // Queue
    public static final String PAYMENT_QUEUE = "payment.queue";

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

    // RabbitTemplate Bean
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}

