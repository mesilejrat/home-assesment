package com.sportygroup.homeassesment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportygroup.homeassesment.entity.Bet;
import com.sportygroup.homeassesment.entity.enums.BetStatus;
import com.sportygroup.homeassesment.repository.BetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


class BetControllerTest {

    private MockMvc mockMvc;
    private BetRepository betRepository;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        betRepository = mock(BetRepository.class);
        BetController controller = new BetController(betRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    private Bet sampleBet(Long id) {
        Bet b = new Bet();
        b.setId(id);
        b.setUserId(1L);
        b.setEventId(2L);
        b.setEventMarketId(3L);
        b.setEventWinnerId(4L);
        b.setBetAmount(new BigDecimal("10.00"));
        b.setBetStatus(BetStatus.UNSETTLED);
        return b;
    }

    @Test
    void create_returnsCreatedWithLocation() throws Exception {
        Bet toSave = sampleBet(null);
        Bet saved = sampleBet(10L);
        when(betRepository.save(any(Bet.class))).thenReturn(saved);
        mockMvc.perform(post("/bets").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(toSave)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/bets/10"))
                .andExpect(jsonPath("$.id").value(10));
        verify(betRepository, times(1)).save(any(Bet.class));
    }

    @Test
    void getById_foundReturnsOk() throws Exception {
        when(betRepository.findById(5L)).thenReturn(Optional.of(sampleBet(5L)));
        mockMvc.perform(get("/bets/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void getById_notFoundReturns404() throws Exception {
        when(betRepository.findById(6L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/bets/6"))
                .andExpect(status().isNotFound());
    }

    @Test
    void list_returnsAll() throws Exception {
        when(betRepository.findAll()).thenReturn(Arrays.asList(sampleBet(1L), sampleBet(2L)));
        mockMvc.perform(get("/bets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void update_whenExistsReturnsOk() throws Exception {
        when(betRepository.existsById(7L)).thenReturn(true);
        Bet incoming = sampleBet(7L);
        when(betRepository.save(any(Bet.class))).thenReturn(incoming);
        mockMvc.perform(put("/bets/7").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(incoming)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
        verify(betRepository).save(any(Bet.class));
    }

    @Test
    void update_whenNotExistsReturns404() throws Exception {
        when(betRepository.existsById(8L)).thenReturn(false);
        Bet incoming = sampleBet(8L);
        mockMvc.perform(put("/bets/8").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(incoming)))
                .andExpect(status().isNotFound());
        verify(betRepository, never()).save(any(Bet.class));
    }

    @Test
    void delete_whenExistsReturns204() throws Exception {
        when(betRepository.existsById(9L)).thenReturn(true);
        doNothing().when(betRepository).deleteById(9L);
        mockMvc.perform(delete("/bets/9"))
                .andExpect(status().isNoContent());
        verify(betRepository).deleteById(9L);
    }

    @Test
    void delete_whenNotExistsReturns404() throws Exception {
        when(betRepository.existsById(11L)).thenReturn(false);
        mockMvc.perform(delete("/bets/11"))
                .andExpect(status().isNotFound());
        verify(betRepository, never()).deleteById(anyLong());
    }
}
