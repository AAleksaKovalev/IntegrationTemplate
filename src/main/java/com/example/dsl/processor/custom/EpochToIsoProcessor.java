package com.example.dsl.processor.custom;

import com.example.dsl.processor.FieldProcessor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Конвертирует Unix timestamp (мс) в строку ISO-8601.
 *
 * <pre>
 *   1713350400000L → "2024-04-17T10:00:00Z"
 * </pre>
 *
 * DSL: {@code createdAtEpoch -> createdAt | EpochToIsoProcessor}
 * DSL: {@code createdAtEpoch -> createdAt | EpochToIsoProcessor(zone="Europe/Moscow", pattern="dd.MM.yyyy HH:mm")}
 */
@Component("EpochToIsoProcessor")
public class EpochToIsoProcessor implements FieldProcessor {

    @Override
    public Object process(Object input, Map<String, String> params) {
        if (input == null) return null;

        var instant = Instant.ofEpochMilli(((Number) input).longValue());
        var zone    = ZoneId.of(params.getOrDefault("zone", "UTC"));
        var pattern = params.getOrDefault("pattern", "yyyy-MM-dd'T'HH:mm:ss'Z'");

        return DateTimeFormatter.ofPattern(pattern)
                .withZone(zone)
                .format(instant);
    }
}
