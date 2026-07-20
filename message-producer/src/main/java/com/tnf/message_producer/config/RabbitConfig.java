package com.tnf.message_producer.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tnf.commondto.dto.MessageDto;

/**
 * RabbitMQ producer configuration. Declares the exchange, queue, and binding,
 * plus a JSON message converter so {@link MessageDto} (including its
 * {@code LocalDateTime}) is published as JSON.
 */
@Configuration
public class RabbitConfig {

    public static final String MESSAGE_QUEUE = "message-queue";
    public static final String MESSAGE_EXCHANGE = "message-exchange";
    public static final String ROUTING_KEY = "message-routing-key";

    @Bean
    public Queue messageQueue() {
        // durable queue so messages survive a broker restart
        return new Queue(MESSAGE_QUEUE, true);
    }

    @Bean
    public DirectExchange messageExchange() {
        return new DirectExchange(MESSAGE_EXCHANGE);
    }

    @Bean
    public Binding messageBinding(Queue messageQueue, DirectExchange messageExchange) {
        return BindingBuilder.bind(messageQueue).to(messageExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
