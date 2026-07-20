package com.tnf.message_producer.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.tnf.commondto.dto.MessageDto;
import com.tnf.message_producer.config.RabbitConfig;

/**
 * Publishes {@link MessageDto} messages to RabbitMQ via the configured
 * exchange and routing key.
 */
@Component
public class RabbitMessagePRoducer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMessagePRoducer.class);

    private final RabbitTemplate rabbitTemplate;

    public RabbitMessagePRoducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessage(MessageDto messageDto) {
        rabbitTemplate.convertAndSend(RabbitConfig.MESSAGE_EXCHANGE, RabbitConfig.ROUTING_KEY, messageDto);
        log.info("Published message from {} to {} on exchange {}",
                messageDto.getSender(), messageDto.getReceiver(), RabbitConfig.MESSAGE_EXCHANGE);
    }
}
