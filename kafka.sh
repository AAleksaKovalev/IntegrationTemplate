#!/usr/bin/env bash
# Удобные команды для локальной работы с Kafka
# Использование: ./kafka.sh <команда>

COMPOSE="docker compose"
KAFKA="$COMPOSE exec kafka /opt/kafka/bin"
BS="--bootstrap-server localhost:9092"

case "$1" in

  # ── Управление ────────────────────────────────────────────────────────────────
  up)       $COMPOSE up -d ;;
  down)     $COMPOSE down ;;
  restart)  $COMPOSE restart kafka ;;
  logs)     $COMPOSE logs -f kafka ;;

  # ── Топики ───────────────────────────────────────────────────────────────────
  topics)
    docker exec kafka /opt/kafka/bin/kafka-topics.sh $BS --list
    ;;
  describe)
    docker exec kafka /opt/kafka/bin/kafka-topics.sh $BS --describe --topic "$2"
    ;;

  # ── Продюсер (интерактивный ввод сообщений) ───────────────────────────────────
  produce)
    # Использование: ./kafka.sh produce input-topic
    echo "Введите JSON-сообщения (Ctrl+C для выхода):"
    docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh \
      $BS --topic "${2:-input-topic}"
    ;;

  # ── Консьюмер (читаем с начала) ───────────────────────────────────────────────
  consume)
    # Использование: ./kafka.sh consume output-topic
    docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh \
      $BS --topic "${2:-output-topic}" --from-beginning
    ;;

  # ── Отправить тестовое сообщение ──────────────────────────────────────────────
  send-test)
    MSG='{"orderId":"ORD-001","customerId":"C-42","customerFirstName":"Иван","customerLastName":"Петров","customerEmail":"  Ivan@Example.COM  ","phoneRaw":"+7 (999) 123-45-67","status":"CREATED","totalAmountKopecks":150000,"currency":"rub","itemCount":3,"description":"Тестовый заказ","createdAtEpoch":1713350400000,"sourceSystem":"web","priorityCode":2,"internalNote":"секрет"}'
    echo "$MSG" | docker exec -i kafka /opt/kafka/bin/kafka-console-producer.sh \
      $BS --topic input-topic
    echo "Отправлено в input-topic"
    ;;

  # ── Смещения групп ────────────────────────────────────────────────────────────
  lag)
    docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh \
      $BS --describe --group "${2:-my-app-group}"
    ;;

  *)
    echo "Команды: up | down | restart | logs | topics | describe <topic>"
    echo "         produce <topic> | consume <topic> | send-test | lag [group]"
    ;;
esac
