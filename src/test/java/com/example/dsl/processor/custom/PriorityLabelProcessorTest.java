package com.example.dsl.processor.custom;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class PriorityLabelProcessorTest {

    private final PriorityLabelProcessor processor = new PriorityLabelProcessor();

    @ParameterizedTest
    @CsvSource({
        "1, LOW",
        "2, NORMAL",
        "3, HIGH",
        "5, NORMAL"
    })
    void mapsCodeToLabel(int code, String expected) {
        assertThat(processor.process(code, Map.of())).isEqualTo(expected);
    }

    @Test
    void nullReturnsDefaultNormal() {
        assertThat(processor.process(null, Map.of())).isEqualTo("NORMAL");
    }

    @Test
    void nullUsesCustomDefault() {
        assertThat(processor.process(null, Map.of("default", "LOW"))).isEqualTo("LOW");
    }
}
