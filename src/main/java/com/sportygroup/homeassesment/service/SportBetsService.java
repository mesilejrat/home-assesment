package com.sportygroup.homeassesment.service;

import com.sportygroup.homeassesment.dto.EventDto;
import com.sportygroup.homeassesment.kafka.producer.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Slf4j
@Service
public class SportBetsService {
    private final KafkaProducerService kafkaProducerService;
    @Value("${app.kafka.topic.bet-events}")
    private String topic;


    public void produceBetEvent(EventDto event) {
        log.info("Producing event to kafka topic: {}", event);
        kafkaProducerService.send(topic, event.getEventID(), event);
    }
}
