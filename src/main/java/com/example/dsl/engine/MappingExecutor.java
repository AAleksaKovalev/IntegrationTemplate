package com.example.dsl.engine;

import com.example.dsl.model.*;
import com.example.dsl.processor.ProcessorRegistry;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Исполняет маппинг по имени, принимая и возвращая {@code Map<String, Object>}.
 *
 * <h3>Использование</h3>
 * <pre>
 * // Один источник (без alias в правилах)
 * Map&lt;String, Object&gt; out = executor.execute("InputToOutput",
 *         Map.of("", inputMap));
 *
 * // Несколько источников с alias
 * Map&lt;String, Object&gt; res = executor.execute("InputAndMetaToSuccessResult",
 *         Map.of("input", inputMap, "meta", metaMap));
 * </pre>
 *
 * <h3>Разрешение источников</h3>
 * <ul>
 *   <li>Правила с alias {@code alias.field} ищут ключ alias в переданном sources</li>
 *   <li>Правила без alias ищут значение под ключом {@code ""} (пустая строка)</li>
 *   <li>Если имя поля совпадает с ключом в sources — возвращается вся вложенная Map</li>
 * </ul>
 */
@Component
public class MappingExecutor {

    private final MappingRegistry   mappingRegistry;
    private final ProcessorRegistry processorRegistry;

    public MappingExecutor(MappingRegistry mappingRegistry, ProcessorRegistry processorRegistry) {
        this.mappingRegistry   = mappingRegistry;
        this.processorRegistry = processorRegistry;
    }

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    /**
     * @param mappingName имя блока из DSL-файла
     * @param sources     alias → Map&lt;String, Object&gt;; для одного безымянного источника используйте ключ {@code ""}
     * @return результирующая Map со значениями полей по правилам DSL
     */
    public Map<String, Object> execute(String mappingName, Map<String, Map<String, Object>> sources) {
        var def = mappingRegistry.get(mappingName);

        var result = new LinkedHashMap<String, Object>();
        for (var rule : def.rules()) {
            if (rule.ignored())                         continue;
            if (!conditionMet(rule.condition(), sources)) continue;

            var value = resolveSource(rule.source(), sources);
            value = applyProcessors(value, rule.processors());
            result.put(rule.targetField(), value);
        }
        return result;
    }

    // -----------------------------------------------------------------------
    // Source resolution
    // -----------------------------------------------------------------------

    private Object resolveSource(SourceExpr expr, Map<String, Map<String, Object>> sources) {
        return switch (expr) {
            case SourceExpr.LiteralExpr   lit -> lit.value();
            case SourceExpr.FieldPathExpr fp  -> resolveFieldPath(fp, sources);
            case SourceExpr.MultiFieldExpr mf -> mf.fields().stream()
                    .map(f -> resolveFieldPath(f, sources))
                    .collect(Collectors.toList());
        };
    }

    private Object resolveFieldPath(SourceExpr.FieldPathExpr fp, Map<String, Map<String, Object>> sources) {
        if (fp.hasAlias()) {
            // alias.field — ищем в именованном источнике
            var sourceMap = sources.get(fp.alias());
            return sourceMap == null ? null : sourceMap.get(fp.field());
        }

        // Без alias: проверяем, не является ли имя поля ключом источника (возвращаем всю sub-map)
        if (sources.containsKey(fp.field())) {
            return sources.get(fp.field());
        }

        // Иначе — берём безымянный источник (ключ "")
        var sourceMap = sources.get("");
        return sourceMap == null ? null : sourceMap.get(fp.field());
    }

    // -----------------------------------------------------------------------
    // Condition evaluation
    // -----------------------------------------------------------------------

    private boolean conditionMet(Condition condition, Map<String, Map<String, Object>> sources) {
        if (condition == null) return true;
        var actual = resolveFieldPath(condition.field(), sources);
        var equals = Objects.equals(actual, condition.value());
        return condition.isEquality() ? equals : !equals;
    }

    // -----------------------------------------------------------------------
    // Processor chain
    // -----------------------------------------------------------------------

    private Object applyProcessors(Object value, List<ProcessorRef> refs) {
        for (var ref : refs) {
            value = processorRegistry.get(ref.name()).process(value, ref.params());
        }
        return value;
    }

    public static class MappingExecutionException extends RuntimeException {
        public MappingExecutionException(String message, Throwable cause) { super(message, cause); }
        public MappingExecutionException(String message) { super(message); }
    }
}
