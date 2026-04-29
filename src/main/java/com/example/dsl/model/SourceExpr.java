package com.example.dsl.model;

import java.util.List;

/**
 * Выражение-источник в правиле маппинга.
 *
 * <ul>
 *   <li>{@link LiteralExpr}   — константа: {@code $null}, {@code $true}, {@code $"text"}, {@code $42L}</li>
 *   <li>{@link FieldPathExpr} — путь к полю: {@code fieldName} или {@code alias.fieldName}</li>
 *   <li>{@link MultiFieldExpr}— несколько полей: {@code (f1, alias.f2)} → передаётся в процессор как {@code List}</li>
 * </ul>
 */
public sealed interface SourceExpr permits SourceExpr.LiteralExpr, SourceExpr.FieldPathExpr, SourceExpr.MultiFieldExpr {

    record LiteralExpr(Object value) implements SourceExpr {}

    record FieldPathExpr(String alias, String field) implements SourceExpr {
        /** @return true если путь вида {@code alias.field} */
        public boolean hasAlias() { return alias != null; }
    }

    record MultiFieldExpr(List<FieldPathExpr> fields) implements SourceExpr {}
}
