package com.example.dsl.processor.custom;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class KopecksToRublesProcessorTest {

    private final KopecksToRublesProcessor processor = new KopecksToRublesProcessor();

    @Test
    void convertsCopecksToRubles() {
        assertThat(processor.process(349900L, Map.of())).isEqualTo(3499.0);
    }

    @Test
    void zeroRemainsZero() {
        assertThat(processor.process(0L, Map.of())).isEqualTo(0.0);
    }

    @Test
    void nullReturnsNull() {
        assertThat(processor.process(null, Map.of())).isNull();
    }

    @Test
    void worksWithIntegerInput() {
        assertThat(processor.process(100, Map.of())).isEqualTo(1.0);
    }
}
