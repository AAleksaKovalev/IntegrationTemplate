package com.example.dsl.processor.builtin;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Объединяет несколько полей в одну строку.
 *
 * <pre>(firstName, lastName) -> fullName | ConcatProcessor(separator=" ")</pre>
 */
@Component("ConcatProcessor")
public class ConcatProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        if (!(input instanceof List<?> list)) return input;

        var sep    = params.getOrDefault("separator", "");
        var prefix = params.getOrDefault("prefix", "");
        var suffix = params.getOrDefault("suffix", "");

        var joined = list.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.joining(sep));

        return prefix + joined + suffix;
    }
}
