package com.example.dsl.parser;

import com.example.dsl.model.SourceExpr;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class MappingDslParserTest {

    private final MappingDslParser parser = new MappingDslParser();

    @Test
    void parsesSimpleMapping() {
        var dsl = """
                mapping TestMapping {
                    orderId -> orderId
                }
                """;
        var mappings = parser.parse(dsl);

        assertThat(mappings).hasSize(1);
        var m = mappings.get(0);
        assertThat(m.name()).isEqualTo("TestMapping");
        assertThat(m.rules()).hasSize(1);
        assertThat(m.rules().get(0).targetField()).isEqualTo("orderId");
    }

    @Test
    void ignoresFromAndToLines() {
        var dsl = """
                mapping M {
                    from com.example.model.InputMessage as input
                    to   com.example.model.OutputMessage
                    orderId -> orderId
                }
                """;
        var mappings = parser.parse(dsl);

        assertThat(mappings).hasSize(1);
        assertThat(mappings.get(0).rules()).hasSize(1);
    }

    @Test
    void parsesLiteralRule() {
        var dsl = """
                mapping M {
                    $"v2" -> schemaVersion
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);

        assertThat(rule.source()).isInstanceOf(SourceExpr.LiteralExpr.class);
        assertThat(((SourceExpr.LiteralExpr) rule.source()).value()).isEqualTo("v2");
        assertThat(rule.targetField()).isEqualTo("schemaVersion");
    }

    @Test
    void parsesProcessorChain() {
        var dsl = """
                mapping M {
                    customerEmail -> email | TrimProcessor | LowerCaseProcessor
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);

        assertThat(rule.processors()).hasSize(2);
        assertThat(rule.processors().get(0).name()).isEqualTo("TrimProcessor");
        assertThat(rule.processors().get(1).name()).isEqualTo("LowerCaseProcessor");
    }

    @Test
    void parsesProcessorWithParams() {
        var dsl = """
                mapping M {
                    description -> description | TruncateProcessor(maxLength=500, suffix="...")
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);
        var proc = rule.processors().get(0);

        assertThat(proc.name()).isEqualTo("TruncateProcessor");
        assertThat(proc.params()).containsEntry("maxLength", "500").containsEntry("suffix", "...");
    }

    @Test
    void parsesIgnoreRule() {
        var dsl = """
                mapping M {
                    ignore internalNote
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);
        assertThat(rule.ignored()).isTrue();
        assertThat(rule.targetField()).isEqualTo("internalNote");
    }

    @Test
    void parsesConditionEquals() {
        var dsl = """
                mapping M {
                    $"UNKNOWN" -> statusLabel when status == null
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);

        assertThat(rule.condition()).isNotNull();
        assertThat(rule.condition().isEquality()).isTrue();
        assertThat(rule.condition().value()).isNull();
    }

    @Test
    void parsesMultipleFieldExpr() {
        var dsl = """
                mapping M {
                    (customerFirstName, customerLastName) -> fullName | ConcatProcessor(separator=" ")
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);

        assertThat(rule.source()).isInstanceOf(SourceExpr.MultiFieldExpr.class);
        var fields = ((SourceExpr.MultiFieldExpr) rule.source()).fields();
        assertThat(fields).hasSize(2);
        assertThat(fields.get(0).field()).isEqualTo("customerFirstName");
        assertThat(fields.get(1).field()).isEqualTo("customerLastName");
    }

    @Test
    void ignoresComments() {
        var dsl = """
                mapping M {
                    # this is a comment
                    orderId -> orderId # inline comment
                }
                """;
        var mappings = parser.parse(dsl);
        assertThat(mappings).hasSize(1);
        assertThat(mappings.get(0).rules()).hasSize(1);
    }

    @Test
    void parsesAliasedFieldPath() {
        var dsl = """
                mapping M {
                    input.orderId -> inputId
                }
                """;
        var rule = parser.parse(dsl).get(0).rules().get(0);

        assertThat(rule.source()).isInstanceOf(SourceExpr.FieldPathExpr.class);
        var fp = (SourceExpr.FieldPathExpr) rule.source();
        assertThat(fp.alias()).isEqualTo("input");
        assertThat(fp.field()).isEqualTo("orderId");
    }

    @Test
    void parsesMultipleMappings() {
        var dsl = """
                mapping First {
                    orderId -> orderId
                }
                mapping Second {
                    status -> statusCode
                }
                """;
        var mappings = parser.parse(dsl);
        assertThat(mappings).hasSize(2);
        assertThat(mappings.get(0).name()).isEqualTo("First");
        assertThat(mappings.get(1).name()).isEqualTo("Second");
    }
}
