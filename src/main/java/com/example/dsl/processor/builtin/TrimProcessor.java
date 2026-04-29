package com.example.dsl.processor.builtin;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Обрезает пробелы у строки: {@code payload -> field | TrimProcessor} */
@Component("TrimProcessor")
public class TrimProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        return input instanceof String s ? s.strip() : input;
    }
}
