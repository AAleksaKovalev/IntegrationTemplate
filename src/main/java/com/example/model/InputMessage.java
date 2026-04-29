package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Сырое событие заказа из входного Kafka-топика.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InputMessage(
        String  orderId,
        String  customerId,
        String  customerFirstName,
        String  customerLastName,
        String  customerEmail,
        String  phoneRaw,           // "+7 (999) 123-45-67" — нужна нормализация
        String  status,             // "CREATED" | "PROCESSING" | "DONE" | "FAILED"
        Long    totalAmountKopecks, // сумма в копейках
        String  currency,           // "rub" | "usd" — нужен upper case
        Integer itemCount,
        String  description,        // может быть длинным
        Long    createdAtEpoch,     // unix timestamp ms
        String  sourceSystem,       // "web" | "mobile" | "api"
        Integer priorityCode,       // 1=LOW, 2=NORMAL, 3=HIGH
        String  internalNote        // не должно попасть в output
) {}
