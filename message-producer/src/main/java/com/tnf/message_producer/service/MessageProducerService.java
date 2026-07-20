package com.tnf.message_producer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.tnf.commondto.dto.MessageDto;
import com.tnf.message_producer.config.KafkaConfig;

/**
 * Publishes {@link MessageDto} messages to Kafka.
 */
@Service
public class MessageProducerService {

    private static final Logger log = LoggerFactory.getLogger(MessageProducerService.class);

    private final KafkaTemplate<String, MessageDto> kafkaTemplate;

    public MessageProducerService(KafkaTemplate<String, MessageDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Sends the given message to the message topic, keyed by receiver so that
     * messages for the same receiver preserve ordering.
     *
     * @param messageDto the message to publish
     */
    public void send(MessageDto messageDto) {
        kafkaTemplate.send(KafkaConfig.MESSAGE_TOPIC, messageDto.getReceiver(), messageDto);
        log.info("Published message from {} to {} on topic {}",
                messageDto.getSender(), messageDto.getReceiver(), KafkaConfig.MESSAGE_TOPIC);
    }
}
