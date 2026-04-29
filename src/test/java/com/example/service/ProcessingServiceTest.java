package com.example.service;

import com.example.mapper.MessageMapper;
import com.example.model.OutputMessage;
import com.example.model.ResultMessage;
import com.example.producer.OutputProducer;
import com.example.producer.ResultProducer;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessingServiceTest {

    @Mock MessageMapper    mapper;
    @Mock OutputProducer   outputProducer;
    @Mock ResultProducer   resultProducer;

    @InjectMocks ProcessingService service;

    private OutputMessage output;
    private RecordMetadata metadata;

    @BeforeEach
    void setUp() {
        output = new OutputMessage(
                "ORD-20240417-001", "CUST-9876", "Иван Петров", "ivan.petrov@example.com",
                "+79991234567", 1, "Создан", 3499.0, "RUB",
                3, "Заказ канцелярских товаров для офиса", "web", "NORMAL",
                "2024-04-17T10:00:00Z", "v2"
        );
        metadata = new RecordMetadata(new TopicPartition("output-topic", 0), 0L, 0, 0L, 0, 0);
    }

    @Test
    void process_success_sendsOutputAndSuccessResult() throws Exception {
        when(mapper.toOutputMessage(any())).thenReturn(output);
        when(mapper.toSuccessResult(any(), any())).thenReturn(
                new ResultMessage("ORD-20240417-001", "output-topic", 0, 0L, true, null));
        when(outputProducer.send(anyString(), any()))
                .thenReturn(CompletableFuture.completedFuture(metadata));

        service.process(readRequest("input-created.json"));

        verify(outputProducer).send(eq("ORD-20240417-001"), eq(output));
        verify(resultProducer).send(eq("ORD-20240417-001"),
                argThat(r -> r.success() && r.inputId().equals("ORD-20240417-001")));
    }

    @Test
    void process_failedOrder_sendsFailureResult() throws Exception {
        var failedOutput = new OutputMessage(
                "ORD-20240417-002", "CUST-0001", "Мария Сидорова", "m.sidorova@example.com",
                "+74951234567", 4, "Ошибка", 0.0, "USD",
                1, "Оплата не прошла", "mobile", "LOW",
                "2024-04-17T10:00:00Z", "v2"
        );
        when(mapper.toOutputMessage(any())).thenReturn(failedOutput);
        when(mapper.toFailureResult(any(), anyString())).thenReturn(
                new ResultMessage("ORD-20240417-002", null, -1, -1L, false, "broker error"));
        when(outputProducer.send(anyString(), any()))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker error")));

        service.process(readRequest("input-failed.json"));

        verify(resultProducer).send(eq("ORD-20240417-002"),
                argThat(r -> !r.success() && "broker error".equals(r.errorMessage())));
    }

    @Test
    void process_nullFields_doesNotThrow() throws Exception {
        when(mapper.toOutputMessage(any())).thenReturn(output);
        when(mapper.toSuccessResult(any(), any())).thenReturn(
                new ResultMessage("ORD-20240417-003", "output-topic", 0, 0L, true, null));
        when(outputProducer.send(anyString(), any()))
                .thenReturn(CompletableFuture.completedFuture(metadata));

        service.process(readRequest("input-null-fields.json"));

        verify(outputProducer).send(eq("ORD-20240417-003"), any());
    }

    @Test
    void process_invalidJson_throwsException() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.process("not json"))
                .isInstanceOf(com.example.util.JsonUtils.JsonException.class);

        verifyNoInteractions(outputProducer, resultProducer);
    }

    private String readRequest(String filename) throws IOException, URISyntaxException {
        var url = Objects.requireNonNull(
                getClass().getClassLoader().getResource("requests/" + filename),
                "Test resource not found: requests/" + filename
        );
        return Files.readString(Path.of(url.toURI()));
    }
}
