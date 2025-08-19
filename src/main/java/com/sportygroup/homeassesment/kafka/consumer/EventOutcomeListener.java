package com.sportygroup.homeassesment.kafka.consumer;

import com.sportygroup.homeassesment.dto.AbstractEventPayload;
import com.sportygroup.homeassesment.dto.EventDto;
import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.repository.BetRepository;
import com.sportygroup.homeassesment.service.RocketMqMockedService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.sportygroup.homeassesment.entity.enums.BetStatus.UNSETTLED;

@Component
@RequiredArgsConstructor
public class EventOutcomeListener {
    private final RocketMqMockedService rocketMqMockedService;
    private final BetRepository betRepository;

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeListener.class);

    @KafkaListener(topics = "${app.kafka.topic.bet-events}", groupId = "${spring.kafka.consumer.group-id}", autoStartup = "${spring.kafka.listener.auto-startup:true}")
    public void onMessage(@Payload AbstractEventPayload message) {
        log.info("Received message from event-outcomes: {}", message);
        handleMessages(message);
    }

    private void handleMessages(AbstractEventPayload message) {

        if(message instanceof EventDto eventDto) {
            List<Bet> bets = betRepository.findBetsByEventIdAndBetStatus(Long.valueOf(message.getEventID()), UNSETTLED);
            if(bets.isEmpty()){
                log.info("No unsettled bet found with event id {} ", eventDto.getEventID());
                return;
            }
            rocketMqMockedService.sendBetEvent(bets);
        }
    }
}
