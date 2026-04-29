package com.example.dsl.engine;

import com.example.dsl.model.MappingDefinition;
import com.example.dsl.parser.MappingDslParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Загружает и хранит все маппинги из DSL-файла.
 *
 * <p>Путь к файлу задаётся через {@code app.mapping.config} (по умолчанию
 * {@code classpath:mapping-config.mmap}).
 */
@Component
public class MappingRegistry {

    private final Map<String, MappingDefinition> mappings;

    public MappingRegistry(
            @Value("${app.mapping.config:classpath:mapping-config.mmap}") Resource configFile,
            MappingDslParser parser) throws IOException {

        var content = configFile.getContentAsString(StandardCharsets.UTF_8);
        this.mappings = parser.parse(content).stream()
                .collect(Collectors.toUnmodifiableMap(MappingDefinition::name, Function.identity()));
    }

    public MappingDefinition get(String name) {
        var def = mappings.get(name);
        if (def == null)
            throw new IllegalArgumentException(
                    "Mapping '%s' not found. Available: %s".formatted(name, mappings.keySet()));
        return def;
    }
}
