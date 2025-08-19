package com.sportygroup.homeassesment.controller;

import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.repository.BetRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/bets")
public class BetController {

    private final BetRepository betRepository;

    public BetController(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    @PostMapping
    public ResponseEntity<Bet> create(@RequestBody Bet bet) {
        bet.setId(null);
        Bet saved = betRepository.save(bet);
        return ResponseEntity.created(URI.create("/bets/" + saved.getId())).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bet> getById(@PathVariable Long id) {
        Optional<Bet> bet = betRepository.findById(id);
        return bet.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Bet> list() {
        return betRepository.findAll();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bet> update(@PathVariable Long id, @RequestBody Bet bet) {
        if (!betRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        bet.setId(id);
        Bet saved = betRepository.save(bet);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!betRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        betRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
