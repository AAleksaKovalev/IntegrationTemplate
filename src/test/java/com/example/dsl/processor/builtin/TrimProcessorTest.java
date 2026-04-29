package com.example.dsl.processor.builtin;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class TrimProcessorTest {

    private final TrimProcessor processor = new TrimProcessor();

    @Test
    void trimsWhitespace() {
        assertThat(processor.process("  hello  ", Map.of())).isEqualTo("hello");
    }

    @Test
    void emptyStringRemainsEmpty() {
        assertThat(processor.process("   ", Map.of())).isEqualTo("");
    }

    @Test
    void nonStringPassesThrough() {
        assertThat(processor.process(42, Map.of())).isEqualTo(42);
    }

    @Test
    void nullPassesThrough() {
        assertThat(processor.process(null, Map.of())).isNull();
    }
}
