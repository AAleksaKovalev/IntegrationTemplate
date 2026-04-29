package com.example.dsl.processor.custom;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Нормализует телефонный номер: оставляет только цифры, добавляет "+7".
 *
 * <pre>
 *   "+7 (999) 123-45-67" → "+79991234567"
 *   "8(999)1234567"      → "+79991234567"
 * </pre>
 *
 * DSL: {@code phoneRaw -> phone | PhoneNormalizerProcessor}
 */
@Component("PhoneNormalizerProcessor")
public class PhoneNormalizerProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        if (!(input instanceof String raw)) return input;

        var digits = raw.replaceAll("\\D", "");

        if (digits.startsWith("8") && digits.length() == 11)
            digits = "7" + digits.substring(1);

        return digits.isEmpty() ? null : "+" + digits;
    }
}
