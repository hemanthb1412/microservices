package com.tnf.message_consumer.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.tnf.commondto.dto.MessageDto;

/**
 * Consumes {@link MessageDto} messages from Kafka and logs them.
 */
@Component
public class MessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(MessageConsumer.class);

    @KafkaListener(topics = "message-topic", groupId = "message-consumer-group")
    public void consume(MessageDto messageDto) {
        log.info("======");
        log.info("MESSAGE RECEIVED:");
        log.info("{}", messageDto);
        log.info("======");
    }
}
