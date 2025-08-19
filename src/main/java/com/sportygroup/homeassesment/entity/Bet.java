package com.sportygroup.homeassesment.entity;

import com.sportygroup.homeassesment.entity.enums.BetStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.math.BigDecimal;

@Entity
@Table(name = "bet")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "event_market_id")
    private Long eventMarketId;

    @Column(name = "event_winner_id")
    private Long eventWinnerId;

    @Column(name = "bet_amount")
    private BigDecimal betAmount;

    @Column(name = "bet_status")
    @Enumerated(EnumType.STRING)
    private BetStatus betStatus;
}
