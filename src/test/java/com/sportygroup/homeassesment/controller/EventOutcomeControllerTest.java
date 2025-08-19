package com.sportygroup.homeassesment.controller;

import com.sportygroup.homeassesment.service.SportBetsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EventOutcomeControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SportBetsService sportBetsService;

    @BeforeEach
    void setup() {
        EventOutcomeController controller = new EventOutcomeController(sportBetsService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void create_returnsAcceptedAndCallsService() throws Exception {
        doNothing().when(sportBetsService).produceBetEvent(any());
        String body = "{\"eventID\":\"1\",\"eventName\":\"E\",\"eventWinnerID\":\"2\"}";
        mockMvc.perform(post("/event-outcomes").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Event outcome now it's being processed..."));
        verify(sportBetsService).produceBetEvent(any());
    }
}
