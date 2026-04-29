package com.example.dsl.model;

import java.util.List;

/**
 * Одно правило маппинга:
 * <pre>
 *   source-expr -> targetField | Processor1 | Processor2(p=v)  when field != null
 * </pre>
 */
public record FieldRule(
        SourceExpr        source,
        String            targetField,
        List<ProcessorRef> processors,
        Condition         condition,   // null → всегда применяется
        boolean           ignored      // true для директивы "ignore targetField"
) {
    public static FieldRule ignore(String targetField) {
        return new FieldRule(null, targetField, List.of(), null, true);
    }
}
