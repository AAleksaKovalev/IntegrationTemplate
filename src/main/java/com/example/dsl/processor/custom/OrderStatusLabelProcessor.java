package com.example.dsl.processor.custom;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Преобразует строковый статус в человекочитаемую метку (локализованную).
 *
 * DSL: {@code status -> statusLabel | OrderStatusLabelProcessor  when status != null}
 */
@Component("OrderStatusLabelProcessor")
public class OrderStatusLabelProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        var locale = params.getOrDefault("locale", "ru");
        return switch (String.valueOf(input).toUpperCase()) {
            case "CREATED"    -> "ru".equals(locale) ? "Создан"      : "Created";
            case "PROCESSING" -> "ru".equals(locale) ? "В обработке" : "Processing";
            case "DONE"       -> "ru".equals(locale) ? "Выполнен"    : "Done";
            case "FAILED"     -> "ru".equals(locale) ? "Ошибка"      : "Failed";
            default           -> "ru".equals(locale) ? "Неизвестно"  : "Unknown";
        };
    }
}
