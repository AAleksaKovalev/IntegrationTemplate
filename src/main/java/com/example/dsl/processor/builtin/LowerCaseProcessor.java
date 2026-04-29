package com.example.dsl.processor.builtin;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.util.Map;

/** {@code customerEmail -> email | LowerCaseProcessor} */
@Component("LowerCaseProcessor")
public class LowerCaseProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        return input instanceof String s ? s.toLowerCase() : input;
    }
}
