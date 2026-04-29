package com.example.dsl.processor.custom;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class PhoneNormalizerProcessorTest {

    private final PhoneNormalizerProcessor processor = new PhoneNormalizerProcessor();

    @ParameterizedTest
    @CsvSource({
        "+7 (999) 123-45-67, +79991234567",
        "8(999)1234567,      +79991234567",
        "+79991234567,       +79991234567",
        "79991234567,        +79991234567"
    })
    void normalizesPhoneFormats(String input, String expected) {
        assertThat(processor.process(input.trim(), Map.of())).isEqualTo(expected.trim());
    }

    @Test
    void emptyStringReturnsNull() {
        assertThat(processor.process("", Map.of())).isNull();
    }

    @Test
    void nonStringPassesThrough() {
        assertThat(processor.process(42, Map.of())).isEqualTo(42);
    }
}
