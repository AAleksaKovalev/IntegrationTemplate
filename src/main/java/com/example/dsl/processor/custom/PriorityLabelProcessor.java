package com.example.dsl.processor.custom;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Преобразует числовой код приоритета в строковую метку.
 *
 * <pre>
 *   1 → "LOW"
 *   2 → "NORMAL"
 *   3 → "HIGH"
 * </pre>
 *
 * DSL: {@code priorityCode -> priority | PriorityLabelProcessor}
 */
@Component("PriorityLabelProcessor")
public class PriorityLabelProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        if (input == null) return params.getOrDefault("default", "NORMAL");
        return switch (((Number) input).intValue()) {
            case 1  -> "LOW";
            case 3  -> "HIGH";
            default -> "NORMAL";
        };
    }
}
