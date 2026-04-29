package com.example.dsl.processor.builtin;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Обрезает строку до {@code maxLength} символов, добавляя суффикс.
 *
 * <pre>payload -> summary | TruncateProcessor(maxLength=200, suffix="...")</pre>
 */
@Component("TruncateProcessor")
public class TruncateProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        if (!(input instanceof String s)) return input;

        int    max    = Integer.parseInt(params.getOrDefault("maxLength", "255"));
        String suffix = params.getOrDefault("suffix", "");

        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - suffix.length())) + suffix;
    }
}
