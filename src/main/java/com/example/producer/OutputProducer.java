package com.example.producer;

import com.example.config.KafkaConfig.TopicProperties;
import com.example.model.OutputMessage;
import com.example.util.JsonUtils;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class OutputProducer {

    private static final Logger log = LoggerFactory.getLogger(OutputProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TopicProperties topics;

    public OutputProducer(KafkaTemplate<String, String> kafkaTemplate,
                          TopicProperties topics) {
        this.kafkaTemplate = kafkaTemplate;
        this.topics = topics;
    }

    public CompletableFuture<RecordMetadata> send(String key, OutputMessage message) {
        log.debug("Sending to output topic: key={}", key);
        return kafkaTemplate.send(topics.getOutput(), key, JsonUtils.toJson(message))
                .thenApply(SendResult::getRecordMetadata)
                .whenComplete((meta, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send to output topic: key={}", key, ex);
                    } else {
                        log.info("Sent to output topic: partition={}, offset={}", meta.partition(), meta.offset());
                    }
                });
    }
}
