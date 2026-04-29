package com.example.dsl.model;

import java.util.List;

/**
 * Полное описание одного блока маппинга из DSL-файла.
 *
 * <pre>
 *   mapping InputToOutput {
 *       id -> id
 *       payload -> processedPayload | TrimProcessor
 *   }
 * </pre>
 *
 * Источники и целевой тип не объявляются в DSL — маппинг принимает
 * {@code Map<String, Object>} и возвращает {@code Map<String, Object>}.
 */
public record MappingDefinition(
        String          name,
        List<FieldRule> rules
) {}
