package com.example.model;

/**
 * Обогащённое событие заказа в выходной Kafka-топик.
 */
public record OutputMessage(
        String  orderId,
        String  customerId,
        String  fullName,           // firstName + " " + lastName
        String  email,              // нижний регистр
        String  phone,              // нормализованный номер
        Integer statusCode,         // CREATED=1, PROCESSING=2, DONE=3, FAILED=4
        String  statusLabel,        // человекочитаемый статус
        Double  totalAmountRubles,  // конвертация из копеек
        String  currency,           // верхний регистр
        Integer itemCount,
        String  description,        // обрезанное до 500 символов
        String  source,             // "web" | "mobile" | "api" | "unknown"
        String  priority,           // "LOW" | "NORMAL" | "HIGH"
        String  createdAt,          // ISO-8601 строка
        String  schemaVersion       // всегда "v2" — константа
) {}
