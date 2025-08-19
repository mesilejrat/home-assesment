package com.sportygroup.homeassesment.kafka;

import com.sportygroup.homeassesment.dto.EventDto;
import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.kafka.consumer.EventOutcomeListener;
import com.sportygroup.homeassesment.repository.BetRepository;
import com.sportygroup.homeassesment.service.RocketMqMockedService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class EventOutcomeListenerTest {

    @Test
    void onMessage_whenNoBetsFound_doesNotCallRocketMqService() {
        RocketMqMockedService rocket = mock(RocketMqMockedService.class);
        BetRepository repository = mock(BetRepository.class);
        EventOutcomeListener listener = new EventOutcomeListener(rocket, repository);

        // Arrange
        EventDto dto = new EventDto();
        dto.setEventID("5");
        when(repository.findBetsByEventIdAndBetStatus(eq("5"), any())).thenReturn(List.of());

        // Act
        listener.onMessage(dto);

        // Assert
        verify(rocket, never()).sendBetEvent(anyList());
    }

    @Test
    void onMessage_whenBetsFound_callsRocketMqServiceWithBets() {
        RocketMqMockedService rocket = mock(RocketMqMockedService.class);
        BetRepository repository = mock(BetRepository.class);
        EventOutcomeListener listener = new EventOutcomeListener(rocket, repository);

        // Arrange
        EventDto dto = new EventDto();
        dto.setEventID("5");
        List<Bet> bets = List.of(new Bet());
        when(repository.findBetsByEventIdAndBetStatus(eq("5"), any())).thenReturn(bets);

        // Act
        listener.onMessage(dto);

        // Assert
        verify(rocket, times(1)).sendBetEvent(bets);
    }
}
