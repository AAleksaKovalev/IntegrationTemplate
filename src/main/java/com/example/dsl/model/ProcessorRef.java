package com.example.dsl.model;

import java.util.Map;

/**
 * Ссылка на процессор в правиле маппинга.
 *
 * <pre>
 *   payload -> field | TruncateProcessor(maxLength=200, suffix="...")
 *                       ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
 *                       name="TruncateProcessor"
 *                       params={maxLength="200", suffix="..."}
 * </pre>
 */
public record ProcessorRef(String name, Map<String, String> params) {

    public static ProcessorRef of(String name) {
        return new ProcessorRef(name, Map.of());
    }
}
