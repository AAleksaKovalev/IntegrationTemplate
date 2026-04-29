package com.example.producer;

import com.example.config.KafkaConfig.TopicProperties;
import com.example.model.ResultMessage;
import com.example.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
public class ResultProducer {

    private static final Logger log = LoggerFactory.getLogger(ResultProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TopicProperties topics;

    public ResultProducer(@Qualifier("resultKafkaTemplate") KafkaTemplate<String, String> kafkaTemplate,
                          TopicProperties topics) {
        this.kafkaTemplate = kafkaTemplate;
        this.topics = topics;
    }

    public void send(String key, ResultMessage result) {
        log.debug("Sending result: key={}, success={}", key, result.success());
        kafkaTemplate.send(topics.getResult(), key, JsonUtils.toJson(result))
                .thenApply(SendResult::getRecordMetadata)
                .whenComplete((meta, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send to result topic: key={}", key, ex);
                    } else {
                        log.info("Sent to result topic: partition={}, offset={}", meta.partition(), meta.offset());
                    }
                });
    }
}
