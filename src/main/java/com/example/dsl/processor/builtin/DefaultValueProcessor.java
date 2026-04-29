package com.example.dsl.processor.builtin;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Подставляет дефолтное значение если поле {@code null} или пустая строка.
 *
 * <pre>payload -> processedPayload | DefaultValueProcessor(default="N/A")</pre>
 */
@Component("DefaultValueProcessor")
public class DefaultValueProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        var fallback = params.getOrDefault("default", "");
        if (input == null) return fallback;
        if (input instanceof String s && s.isBlank()) return fallback;
        return input;
    }
}
