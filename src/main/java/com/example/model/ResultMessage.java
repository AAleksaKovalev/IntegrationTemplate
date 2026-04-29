package com.example.model;

public record ResultMessage(
        String inputId,
        String outputTopic,
        int outputPartition,
        long outputOffset,
        boolean success,
        String errorMessage
) {}
