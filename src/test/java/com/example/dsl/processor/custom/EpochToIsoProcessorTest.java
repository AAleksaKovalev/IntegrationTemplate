package com.example.dsl.processor.custom;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class EpochToIsoProcessorTest {

    private final EpochToIsoProcessor processor = new EpochToIsoProcessor();

    @Test
    void convertsEpochToIso() {
        // 2024-04-17T10:00:00Z = 1713348000000
        var result = processor.process(1713348000000L, Map.of());
        assertThat(result).isEqualTo("2024-04-17T10:00:00Z");
    }

    @Test
    void respectsCustomPattern() {
        var result = processor.process(1713348000000L,
                Map.of("pattern", "dd.MM.yyyy", "zone", "UTC"));
        assertThat(result).isEqualTo("17.04.2024");
    }

    @Test
    void respectsTimezone() {
        var result = processor.process(1713348000000L,
                Map.of("zone", "Europe/Moscow", "pattern", "HH:mm"));
        assertThat(result).isEqualTo("13:00");
    }

    @Test
    void nullReturnsNull() {
        assertThat(processor.process(null, Map.of())).isNull();
    }
}
