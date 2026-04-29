package com.example.dsl.processor;

import java.util.Map;

/**
 * Трансформирует значение поля при маппинге.
 *
 * <p>Регистрируйте реализации как Spring-бины. Имя бина используется в DSL:
 * <pre>
 *   payload -> processedPayload | MyProcessor(param=value)
 * </pre>
 *
 * <p>Для мульти-поля {@code (f1, f2) -> target | MyProc} значение {@code input}
 * будет {@code List<Object>}.
 *
 * <p>Пример реализации:
 * <pre>
 * {@literal @}Component("StatusToCodeProcessor")
 * public class StatusToCodeProcessor implements FieldProcessor {
 *     {@literal @}Override
 *     public Object process(Object input, Map<String, String> params) {
 *         return switch (String.valueOf(input)) {
 *             case "ACTIVE"  -> 1;
 *             case "BLOCKED" -> 2;
 *             default        -> 0;
 *         };
 *     }
 * }
 * </pre>
 */
@FunctionalInterface
public interface FieldProcessor {
    Object process(Object input, Map<String, String> params);
}
