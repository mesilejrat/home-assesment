package com.sportygroup.homeassesment.kafka;

import com.sportygroup.homeassesment.dto.AbstractEventPayload;
import com.sportygroup.homeassesment.kafka.producer.KafkaProducerService;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class KafkaProducerServiceTest {

    @Test
    void send_withKeyCompletesSuccessfully() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, AbstractEventPayload> template = mock(KafkaTemplate.class);
        KafkaProducerService service = new KafkaProducerService(template);
        @SuppressWarnings("unchecked")
        SendResult<String, AbstractEventPayload> sendResult = mock(SendResult.class);
        RecordMetadata metadata = mock(RecordMetadata.class);
        when(metadata.topic()).thenReturn("t");
        when(metadata.partition()).thenReturn(0);
        when(metadata.offset()).thenReturn(1L);
        when(sendResult.getRecordMetadata()).thenReturn(metadata);
        CompletableFuture<SendResult<String, AbstractEventPayload>> future = CompletableFuture.completedFuture(sendResult);
        when(template.send(eq("t"), eq("k"), any(AbstractEventPayload.class))).thenReturn(future);
        CompletableFuture<Void> result = service.send("t", "k", mock(AbstractEventPayload.class));
        assertDoesNotThrow(result::join);
        verify(template, times(1)).send(eq("t"), eq("k"), any(AbstractEventPayload.class));
    }

    @Test
    void send_withoutKeyDelegates() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, AbstractEventPayload> template = mock(KafkaTemplate.class);
        KafkaProducerService service = new KafkaProducerService(template);
        CompletableFuture<SendResult<String, AbstractEventPayload>> future = new CompletableFuture<>();
        when(template.send(eq("t"), isNull(), any(AbstractEventPayload.class))).thenReturn(future);
        CompletableFuture<Void> result = service.send("t", mock(AbstractEventPayload.class));
        future.complete(mock(SendResult.class));
        assertDoesNotThrow(result::join);
        verify(template, times(1)).send(eq("t"), isNull(), any(AbstractEventPayload.class));
    }
}
