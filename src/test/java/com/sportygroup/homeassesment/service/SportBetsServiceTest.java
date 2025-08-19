package com.sportygroup.homeassesment.service;

import com.sportygroup.homeassesment.dto.EventDto;
import com.sportygroup.homeassesment.kafka.producer.KafkaProducerService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class SportBetsServiceTest {

    @Test
    void produceBetEvent_callsKafkaProducerWithTopicAndKey() {
        KafkaProducerService producer = mock(KafkaProducerService.class);
        when(producer.send(any(), any(), any())).thenReturn(java.util.concurrent.CompletableFuture.completedFuture(null));
        SportBetsService service = new SportBetsService(producer);
        ReflectionTestUtils.setField(service, "topic", "event-outcomes");
        EventDto dto = new EventDto();
        dto.setEventID("99");
        service.produceBetEvent(dto);
        verify(producer, times(1)).send(eq("event-outcomes"), eq("99"), any());
    }
}
