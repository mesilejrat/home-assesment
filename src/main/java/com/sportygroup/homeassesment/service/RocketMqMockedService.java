package com.sportygroup.homeassesment.service;

import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.entity.enums.BetStatus;
import com.sportygroup.homeassesment.repository.BetRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class RocketMqMockedService {
    private final BetRepository betRepository;

    @Transactional
    public void sendBetEvent(List<Bet> betList) {
       log.info("Sending event {} to this topic: bet-settlements" , betList);
       onMessageReceived(betList);
    }



    public void onMessageReceived(List<Bet> bets) {
        log.info("Received message from RocketMQ topic bet-settlements: {}" , bets);
        bets.forEach(bet -> bet.setBetStatus(BetStatus.SETTLED));
        betRepository.saveAll(bets);

    }
}
