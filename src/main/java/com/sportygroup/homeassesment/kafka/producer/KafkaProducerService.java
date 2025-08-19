package com.sportygroup.homeassesment.kafka.producer;

import com.sportygroup.homeassesment.dto.AbstractEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, AbstractEventPayload> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, AbstractEventPayload> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<Void> send(String topic, String key, AbstractEventPayload message) {
        return kafkaTemplate
                .send(topic, key, message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send message to topic={}, key={}, msg={}", topic, key, message, ex);
                    } else {
                        if (result != null && result.getRecordMetadata() != null) {
                            log.info("Sent message to topic={}, partition={}, offset={}, key={}, msg={}",
                                    result.getRecordMetadata().topic(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset(),
                                    key,
                                    message);
                        } else {
                            log.info("Sent message to topic={}, key={}, msg={} (no record metadata available)", topic, key, message);
                        }
                    }
                })
                .thenApply(sr -> null);
    }

    public CompletableFuture<Void> send(String topic, AbstractEventPayload message) {
        return send(topic, null, message);
    }
}
