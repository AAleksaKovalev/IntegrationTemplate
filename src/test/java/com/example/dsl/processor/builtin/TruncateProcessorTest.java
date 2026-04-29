package com.example.dsl.processor.builtin;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class TruncateProcessorTest {

    private final TruncateProcessor processor = new TruncateProcessor();

    @Test
    void shortStringPassesThrough() {
        assertThat(processor.process("hello", Map.of("maxLength", "10"))).isEqualTo("hello");
    }

    @Test
    void longStringIsTruncatedWithSuffix() {
        var result = processor.process("1234567890", Map.of("maxLength", "7", "suffix", "..."));
        assertThat(result).isEqualTo("1234...");
    }

    @Test
    void truncatesWithoutSuffixByDefault() {
        var result = processor.process("abcdef", Map.of("maxLength", "3"));
        assertThat(result).isEqualTo("abc");
    }

    @Test
    void exactLengthPassesThrough() {
        assertThat(processor.process("abc", Map.of("maxLength", "3"))).isEqualTo("abc");
    }

    @Test
    void nonStringPassesThrough() {
        assertThat(processor.process(99, Map.of("maxLength", "1"))).isEqualTo(99);
    }
}
