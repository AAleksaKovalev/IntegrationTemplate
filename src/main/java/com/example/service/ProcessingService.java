package com.example.service;

import com.example.mapper.MessageMapper;
import com.example.model.InputMessage;
import com.example.model.OutputMessage;
import com.example.model.ResultMessage;
import com.example.producer.OutputProducer;
import com.example.producer.ResultProducer;
import com.example.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProcessingService {

    private static final Logger log = LoggerFactory.getLogger(ProcessingService.class);

    private final MessageMapper mapper;
    private final OutputProducer outputProducer;
    private final ResultProducer resultProducer;

    public ProcessingService(MessageMapper mapper,
                             OutputProducer outputProducer,
                             ResultProducer resultProducer) {
        this.mapper = mapper;
        this.outputProducer = outputProducer;
        this.resultProducer = resultProducer;
    }

    public void process(String raw) {
        InputMessage input = JsonUtils.fromJson(raw, InputMessage.class);
        log.info("Processing message: id={}", input.orderId());

        OutputMessage output = mapper.toOutputMessage(input);

        outputProducer.send(input.orderId(), output)
                .thenAccept(metadata -> {
                    ResultMessage result = mapper.toSuccessResult(input, metadata);
                    resultProducer.send(input.orderId(), result);
                    log.info("Successfully processed: id={}", input.orderId());
                })
                .exceptionally(ex -> {
                    ResultMessage result = mapper.toFailureResult(input, ex.getMessage());
                    resultProducer.send(input.orderId(), result);
                    log.error("Failed to process: id={}", input.orderId(), ex);
                    return null;
                });
    }
}
