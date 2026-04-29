package com.example.util;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class JsonUtilsTest {

    record Point(int x, int y) {}

    @Test
    void toJson_serializesRecord() {
        var json = JsonUtils.toJson(new Point(1, 2));
        assertThat(json).isEqualTo("{\"x\":1,\"y\":2}");
    }

    @Test
    void fromJson_deserializesRecord() {
        var point = JsonUtils.fromJson("{\"x\":3,\"y\":4}", Point.class);
        assertThat(point).isEqualTo(new Point(3, 4));
    }

    @Test
    void fromJson_typeReference_deserializesList() {
        var list = JsonUtils.fromJson("[1,2,3]", new TypeReference<List<Integer>>() {});
        assertThat(list).containsExactly(1, 2, 3);
    }

    @Test
    void toJson_null_serializesNullLiteral() {
        assertThat(JsonUtils.toJson(null)).isEqualTo("null");
    }

    @Test
    void fromJson_invalidJson_throwsJsonException() {
        assertThatThrownBy(() -> JsonUtils.fromJson("not json", Point.class))
                .isInstanceOf(JsonUtils.JsonException.class);
    }

    @Test
    void toJson_map_serializesCorrectly() {
        var json = JsonUtils.toJson(Map.of("key", "value"));
        assertThat(json).contains("\"key\"").contains("\"value\"");
    }
}
