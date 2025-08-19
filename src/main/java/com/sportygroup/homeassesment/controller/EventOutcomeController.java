package com.sportygroup.homeassesment.controller;

import com.sportygroup.homeassesment.dto.EventDto;
import com.sportygroup.homeassesment.service.SportBetsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/event-outcomes")
@RequiredArgsConstructor
public class EventOutcomeController {

    private final SportBetsService sportBetsService;

    @PostMapping
    public ResponseEntity<String> create(@Valid @RequestBody EventDto event) {
        sportBetsService.produceBetEvent(event);
        return ResponseEntity.accepted().body("Event outcome now it's being processed...");
    }
}
