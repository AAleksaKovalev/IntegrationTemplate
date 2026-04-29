package com.example.dsl.processor.builtin;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Переводит строку в верхний регистр: {@code payload -> field | UpperCaseProcessor} */
@Component("UpperCaseProcessor")
public class UpperCaseProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        return input instanceof String s ? s.toUpperCase() : input;
    }
}
