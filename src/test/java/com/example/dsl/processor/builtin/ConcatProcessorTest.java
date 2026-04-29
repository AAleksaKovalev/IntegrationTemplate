package com.example.dsl.processor.builtin;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class ConcatProcessorTest {

    private final ConcatProcessor processor = new ConcatProcessor();

    @Test
    void joinsWithSeparator() {
        var result = processor.process(List.of("Иван", "Петров"), Map.of("separator", " "));
        assertThat(result).isEqualTo("Иван Петров");
    }

    @Test
    void joinsWithPrefixAndSuffix() {
        var result = processor.process(List.of("a", "b"),
                Map.of("separator", "-", "prefix", "[", "suffix", "]"));
        assertThat(result).isEqualTo("[a-b]");
    }

    @Test
    void skipsNullElements() {
        var result = processor.process(List.of("Иван", "Петров"), Map.of("separator", " "));
        assertThat(result).isEqualTo("Иван Петров");
    }

    @Test
    void nonListPassesThrough() {
        assertThat(processor.process("plain", Map.of())).isEqualTo("plain");
    }

    @Test
    void emptyListReturnsEmptyString() {
        assertThat(processor.process(List.of(), Map.of("separator", " "))).isEqualTo("");
    }
}
