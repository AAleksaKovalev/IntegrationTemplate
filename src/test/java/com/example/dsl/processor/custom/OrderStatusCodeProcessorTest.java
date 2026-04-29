package com.example.dsl.processor.custom;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class OrderStatusCodeProcessorTest {

    private final OrderStatusCodeProcessor processor = new OrderStatusCodeProcessor();

    @ParameterizedTest
    @CsvSource({
        "CREATED,    1",
        "PROCESSING, 2",
        "DONE,       3",
        "FAILED,     4",
        "created,    1",
        "UNKNOWN,    0",
        "null,       0"
    })
    void mapsStatusToCode(String input, int expected) {
        assertThat(processor.process(input.trim(), Map.of())).isEqualTo(expected);
    }
}
