package com.example.mapper;

import com.example.dsl.engine.MappingExecutor;
import com.example.model.InputMessage;
import com.example.model.OutputMessage;
import com.example.model.ResultMessage;
import com.example.util.JsonUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Маппер между Kafka-эндпоинтами.
 *
 * <p>Все три метода используют единый блок {@code OrderMapping} из DSL-файла.
 * Поля, специфичные для {@link ResultMessage} (success, outputTopic, outputPartition,
 * outputOffset, errorMessage), добавляются в source-карту до вызова executor —
 * DSL просто прокидывает их в результат.
 *
 * <p>Jackson при конвертации {@code Map → record} игнорирует ключи, которых
 * нет в целевом типе, поэтому один общий результирующий Map безопасно
 * конвертируется в любой из выходных типов.
 */
@Component
public class MessageMapper {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final MappingExecutor executor;

    public MessageMapper(MappingExecutor executor) {
        this.executor = executor;
    }

    public OutputMessage toOutputMessage(InputMessage input) {
        Map<String, Object> result = executor.execute("OrderMapping",
                Map.of("", toMap(input)));
        return JsonUtils.convertValue(result, OutputMessage.class);
    }

    public ResultMessage toSuccessResult(InputMessage input, RecordMetadata metadata) {
        Map<String, Object> source = new HashMap<>(toMap(input));
        source.put("outputTopic",     metadata.topic());
        source.put("outputPartition", metadata.partition());
        source.put("outputOffset",    metadata.offset());
        source.put("success",         true);
        source.put("errorMessage",    null);

        Map<String, Object> result = executor.execute("OrderMapping", Map.of("", source));
        return JsonUtils.convertValue(result, ResultMessage.class);
    }

    public ResultMessage toFailureResult(InputMessage input, String errorMessage) {
        Map<String, Object> source = new HashMap<>(toMap(input));
        source.put("outputTopic",     null);
        source.put("outputPartition", -1);
        source.put("outputOffset",    -1L);
        source.put("success",         false);
        source.put("errorMessage",    errorMessage);

        Map<String, Object> result = executor.execute("OrderMapping", Map.of("", source));
        return JsonUtils.convertValue(result, ResultMessage.class);
    }

    private Map<String, Object> toMap(Object obj) {
        return JsonUtils.convertValue(obj, MAP_TYPE);
    }
}
