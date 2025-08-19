package com.sportygroup.homeassesment.repository;

import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.entity.enums.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findBetsByEventIdAndBetStatus(String eventId, BetStatus betStatus);
}
