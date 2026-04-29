package com.example.dsl.processor;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Реестр процессоров: собирает все Spring-бины {@link FieldProcessor}
 * и предоставляет доступ по имени бина.
 *
 * <p>Чтобы зарегистрировать свой процессор, достаточно:
 * <pre>
 * {@literal @}Component("MyProcessor")
 * public class MyProcessor implements FieldProcessor { ... }
 * </pre>
 * и использовать в DSL: {@code field -> target | MyProcessor(param=value)}
 */
@Component
public class ProcessorRegistry {

    private final Map<String, FieldProcessor> processors;

    public ProcessorRegistry(ApplicationContext ctx) {
        this.processors = ctx.getBeansOfType(FieldProcessor.class);
    }

    public FieldProcessor get(String name) {
        var proc = processors.get(name);
        if (proc == null) {
            throw new IllegalArgumentException(
                    "Processor '%s' not found. Available: %s".formatted(name, processors.keySet()));
        }
        return proc;
    }
}
