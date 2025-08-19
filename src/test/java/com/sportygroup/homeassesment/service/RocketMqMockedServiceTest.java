package com.sportygroup.homeassesment.service;

import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.entity.enums.BetStatus;
import com.sportygroup.homeassesment.repository.BetRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.anyList;

class RocketMqMockedServiceTest {

    @Test
    void onMessageReceived_setsBetsToSettled() {
        BetRepository repo = mock(BetRepository.class);
        Bet b1 = new Bet();
        b1.setBetStatus(BetStatus.UNSETTLED);

        RocketMqMockedService service = new RocketMqMockedService(repo);

        service.onMessageReceived(List.of(b1));
        assertEquals(BetStatus.SETTLED, b1.getBetStatus());
    }

    @Test
    void onMessageReceived_whenEmptyList_doesNothing() {
        BetRepository repo = mock(BetRepository.class);
        RocketMqMockedService service = new RocketMqMockedService(repo);
        assertDoesNotThrow(() -> service.onMessageReceived(List.of()));
    }

    @Test
    void sendBetEvent_delegatesToOnMessageReceived() {
        BetRepository repo = mock(BetRepository.class);
        RocketMqMockedService real = new RocketMqMockedService(repo);
        RocketMqMockedService spy = spy(real);
        List<Bet> bets = List.of(new Bet());
        spy.sendBetEvent(bets);
        verify(spy, times(1)).onMessageReceived(bets);
    }
}
