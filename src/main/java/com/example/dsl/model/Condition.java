package com.example.dsl.model;

/**
 * Условие применения правила маппинга.
 *
 * <pre>
 *   payload -> processedPayload | TrimProcessor  when payload != null
 *                                                ^^^^^^^^^^^^^^^^^^^^
 *   field    = FieldPathExpr(alias=null, field="payload")
 *   operator = "!="
 *   value    = null
 * </pre>
 *
 * Поддерживаемые операторы: {@code ==}, {@code !=}
 * Поддерживаемые значения: {@code null}, строки, числа, булевы.
 */
public record Condition(SourceExpr.FieldPathExpr field, String operator, Object value) {

    public boolean isEquality() { return "==".equals(operator); }
}
