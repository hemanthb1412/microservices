package com.tnf.message_consumer.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.tnf.commondto.dto.MessageDto;
import com.tnf.message_consumer.config.RabbitConfig;

/**
 * Consumes {@link MessageDto} messages from RabbitMQ and logs them. This is the
 * RabbitMQ counterpart to {@link MessageConsumer}; it listens on the queue
 * declared in {@link RabbitConfig}. The queue/exchange/binding topology and the
 * JSON message converter are owned by {@link RabbitConfig}.
 */
@Component
public class RabbitMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMessageConsumer.class);

    @RabbitListener(queues = RabbitConfig.MESSAGE_QUEUE)
    public void consume(MessageDto messageDto) {
        log.info("======");
        log.info("RABBIT MESSAGE RECEIVED:");
        log.info("{}", messageDto);
        log.info("======");
    }
}
