package com.tnf.message_producer.controller;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tnf.commondto.dto.MessageDto;
import com.tnf.message_producer.producer.RabbitMessagePRoducer;
import com.tnf.message_producer.service.MessageProducerService;

import jakarta.validation.Valid;

/**
 * REST endpoints used to publish messages onto Kafka and/or RabbitMQ.
 */
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageProducerService kafkaProducer;
    private final RabbitMessagePRoducer rabbitProducer;

    public MessageController(MessageProducerService kafkaProducer, RabbitMessagePRoducer rabbitProducer) {
        this.kafkaProducer = kafkaProducer;
        this.rabbitProducer = rabbitProducer;
    }

    /**
     * Publishes a message to both Kafka and RabbitMQ.
     *
     * @param messageDto the validated message payload
     * @return confirmation that the message was accepted for delivery
     */
    @PostMapping
    public ResponseEntity<String> publish(@Valid @RequestBody MessageDto messageDto) {
        messageDto.setCreatedAt(LocalDateTime.now());
        kafkaProducer.send(messageDto);
        rabbitProducer.sendMessage(messageDto);
        return ResponseEntity.ok("Message published to Kafka and RabbitMQ");
    }

    /**
     * Publishes a message to Kafka only.
     */
    @PostMapping("/kafka")
    public ResponseEntity<String> publishToKafka(@Valid @RequestBody MessageDto messageDto) {
        messageDto.setCreatedAt(LocalDateTime.now());
        kafkaProducer.send(messageDto);
        return ResponseEntity.ok("Message published to Kafka");
    }

    /**
     * Publishes a message to RabbitMQ only.
     */
    @PostMapping("/rabbit")
    public ResponseEntity<String> publishToRabbit(@Valid @RequestBody MessageDto messageDto) {
        messageDto.setCreatedAt(LocalDateTime.now());
        rabbitProducer.sendMessage(messageDto);
        return ResponseEntity.ok("Message published to RabbitMQ");
    }
}
