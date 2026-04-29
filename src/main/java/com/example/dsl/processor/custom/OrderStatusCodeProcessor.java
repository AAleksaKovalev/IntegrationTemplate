package com.example.dsl.processor.custom;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Преобразует строковый статус заказа в числовой код.
 *
 * <pre>
 *   CREATED    → 1
 *   PROCESSING → 2
 *   DONE       → 3
 *   FAILED     → 4
 *   иное       → 0
 * </pre>
 *
 * DSL: {@code status -> statusCode | OrderStatusCodeProcessor}
 */
@Component("OrderStatusCodeProcessor")
public class OrderStatusCodeProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        return switch (String.valueOf(input).toUpperCase()) {
            case "CREATED"    -> 1;
            case "PROCESSING" -> 2;
            case "DONE"       -> 3;
            case "FAILED"     -> 4;
            default           -> 0;
        };
    }
}
