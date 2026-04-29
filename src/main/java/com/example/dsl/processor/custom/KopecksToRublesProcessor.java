package com.example.dsl.processor.custom;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Конвертирует сумму в копейках (Long) в рубли (Double).
 *
 * DSL: {@code totalAmountKopecks -> totalAmountRubles | KopecksToRublesProcessor}
 */
@Component("KopecksToRublesProcessor")
public class KopecksToRublesProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        if (input == null) return null;
        var kopecks = ((Number) input).longValue();
        return kopecks / 100.0;
    }
}
