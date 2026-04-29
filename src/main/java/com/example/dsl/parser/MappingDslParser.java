package com.example.dsl.parser;

import com.example.dsl.model.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

/**
 * Парсер DSL-файла маппинга (.mmap).
 *
 * <p>Грамматика (упрощённая):
 * <pre>
 * file            ::= mapping*
 * mapping         ::= "mapping" NAME "{" rule* "}"
 * rule            ::= ignore-rule | field-rule
 * ignore-rule     ::= "ignore" FIELD
 * field-rule      ::= source-expr "->" FIELD [processor-chain] [condition]
 * source-expr     ::= literal | multi-field | field-path
 * literal         ::= "$" (null|true|false|NUMBER|"STRING")
 * multi-field     ::= "(" field-path ("," field-path)* ")"
 * field-path      ::= [ALIAS "."] FIELD
 * processor-chain ::= ("|" processor)+
 * processor       ::= NAME ["(" params ")"]
 * params          ::= param ("," param)*
 * param           ::= KEY "=" VALUE
 * condition       ::= "when" field-path ("=="|"!=") literal-value
 * </pre>
 *
 * <p>Строки {@code from} и {@code to} игнорируются — маппинг работает
 * с {@code Map<String, Object>} и не привязан к конкретным классам.
 */
@Component
public class MappingDslParser {

    private static final Pattern PARAM_PATTERN =
            Pattern.compile("(\\w+)\\s*=\\s*(\"[^\"]*\"|[^,)]+)");

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    public List<MappingDefinition> parse(String content) {
        var lines = preprocess(content);
        var result  = new ArrayList<MappingDefinition>();
        var cursor  = new int[]{0};

        while (cursor[0] < lines.size()) {
            var line = lines.get(cursor[0]);
            if (line.startsWith("mapping ")) {
                result.add(parseMapping(lines, cursor));
            } else {
                cursor[0]++;
            }
        }
        return Collections.unmodifiableList(result);
    }

    // -----------------------------------------------------------------------
    // Preprocessing
    // -----------------------------------------------------------------------

    private List<String> preprocess(String content) {
        return content.lines()
                .map(l -> l.replaceFirst("#.*$", "").trim())
                .filter(l -> !l.isEmpty())
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Mapping block
    // -----------------------------------------------------------------------

    private MappingDefinition parseMapping(List<String> lines, int[] cursor) {
        var header = lines.get(cursor[0]++);
        var name   = header.substring("mapping ".length()).replace("{", "").trim();

        var rules = new ArrayList<FieldRule>();

        while (cursor[0] < lines.size()) {
            var line = lines.get(cursor[0]++);

            if (line.equals("}"))            break;
            if (line.startsWith("from "))    continue; // игнорируем — DSL теперь Map-based
            if (line.startsWith("to "))      continue; // игнорируем
            if (line.startsWith("ignore "))  rules.add(FieldRule.ignore(line.substring(7).trim()));
            else if (line.contains("->"))    rules.add(parseFieldRule(line));
        }

        return new MappingDefinition(name, Collections.unmodifiableList(rules));
    }

    // -----------------------------------------------------------------------
    // Field rule:  source-expr -> targetField [| Proc[(p=v)]]* [when cond]
    // -----------------------------------------------------------------------

    private FieldRule parseFieldRule(String line) {
        // 1) Отделяем условие "when ..."
        Condition condition = null;
        var rulePart = line;
        var whenIdx = line.indexOf(" when ");
        if (whenIdx != -1) {
            condition = parseCondition(line.substring(whenIdx + 6).trim());
            rulePart  = line.substring(0, whenIdx).trim();
        }

        // 2) Разделяем source и "target | processors"
        var arrowParts = rulePart.split("\\s*->\\s*", 2);
        var sourceStr  = arrowParts[0].trim();
        var rest       = arrowParts[1].trim();

        // 3) Разделяем по "|": первый токен — target, остальные — процессоры
        var pipeParts  = rest.split("\\s*\\|\\s*");
        var targetField = pipeParts[0].trim();

        var processors = new ArrayList<ProcessorRef>();
        for (int i = 1; i < pipeParts.length; i++) {
            processors.add(parseProcessorRef(pipeParts[i].trim()));
        }

        return new FieldRule(
                parseSourceExpr(sourceStr),
                targetField,
                Collections.unmodifiableList(processors),
                condition,
                false
        );
    }

    // -----------------------------------------------------------------------
    // Source expression
    // -----------------------------------------------------------------------

    private SourceExpr parseSourceExpr(String s) {
        if (s.startsWith("$")) {
            return new SourceExpr.LiteralExpr(parseLiteralValue(s.substring(1)));
        }
        if (s.startsWith("(") && s.endsWith(")")) {
            var inner  = s.substring(1, s.length() - 1);
            var fields = Arrays.stream(inner.split(","))
                    .map(f -> parseFieldPath(f.trim()))
                    .toList();
            return new SourceExpr.MultiFieldExpr(fields);
        }
        return parseFieldPath(s);
    }

    private SourceExpr.FieldPathExpr parseFieldPath(String s) {
        var parts = s.split("\\.", 2);
        return parts.length == 2
                ? new SourceExpr.FieldPathExpr(parts[0], parts[1])
                : new SourceExpr.FieldPathExpr(null, s);
    }

    // -----------------------------------------------------------------------
    // Processor:  TruncateProcessor(maxLength=200, suffix="...")
    // -----------------------------------------------------------------------

    private ProcessorRef parseProcessorRef(String s) {
        var parenIdx = s.indexOf('(');
        if (parenIdx == -1) return ProcessorRef.of(s.trim());

        var name      = s.substring(0, parenIdx).trim();
        var paramsStr = s.substring(parenIdx + 1, s.lastIndexOf(')')).trim();
        return new ProcessorRef(name, parseParams(paramsStr));
    }

    private Map<String, String> parseParams(String s) {
        var params  = new LinkedHashMap<String, String>();
        var matcher = PARAM_PATTERN.matcher(s);
        while (matcher.find()) {
            var val = matcher.group(2).trim();
            if (val.startsWith("\"") && val.endsWith("\""))
                val = val.substring(1, val.length() - 1);
            params.put(matcher.group(1), val);
        }
        return Collections.unmodifiableMap(params);
    }

    // -----------------------------------------------------------------------
    // Condition:  field == null  |  alias.field != "value"
    // -----------------------------------------------------------------------

    private Condition parseCondition(String s) {
        String op;
        int    opIdx;
        if ((opIdx = s.indexOf("!=")) != -1) {
            op = "!=";
        } else if ((opIdx = s.indexOf("==")) != -1) {
            op = "==";
        } else {
            throw new MappingParseException("Invalid condition (expected == or !=): " + s);
        }

        var fieldStr = s.substring(0, opIdx).trim();
        var valueStr = s.substring(opIdx + 2).trim();

        // Значение может быть $null или просто null / "string"
        var rawValue = valueStr.startsWith("$") ? valueStr.substring(1) : valueStr;
        return new Condition(parseFieldPath(fieldStr), op, parseLiteralValue(rawValue));
    }

    // -----------------------------------------------------------------------
    // Literal values: null, true, false, "string", 42, 42L, 3.14
    // -----------------------------------------------------------------------

    private Object parseLiteralValue(String s) {
        if (s.equals("null"))  return null;
        if (s.equals("true"))  return Boolean.TRUE;
        if (s.equals("false")) return Boolean.FALSE;
        if (s.startsWith("\"") && s.endsWith("\""))
            return s.substring(1, s.length() - 1);
        if (s.endsWith("L") || s.endsWith("l"))
            return Long.parseLong(s.substring(0, s.length() - 1));
        if (s.contains(".")) {
            try { return Double.parseDouble(s); } catch (NumberFormatException ignored) {}
        }
        try { return Integer.parseInt(s); } catch (NumberFormatException ignored) {}
        return s; // fallback — трактуем как строку
    }

    // -----------------------------------------------------------------------

    public static class MappingParseException extends RuntimeException {
        public MappingParseException(String message) { super(message); }
    }
}
