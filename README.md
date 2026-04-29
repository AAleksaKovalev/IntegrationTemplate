# integrationKafkaTemplate

Шаблон Spring Boot-приложения для обработки Kafka-событий с декларативным DSL-маппингом полей. Принимает сообщения о заказах, трансформирует их через конфигурируемый DSL и публикует результат в выходные топики.

## Стек

- Java 21, Spring Boot 4.0.0
- Spring Kafka, Spring Web, Spring Actuator
- Jackson (JSON + JSR-310)
- Micrometer + Prometheus
- JUnit 5, Mockito, Spring Kafka Test (embedded Kafka)

## Поток данных

```
input-topic (JSON)
  → InputConsumer (@KafkaListener)
  → ProcessingService (десериализация → InputMessage)
  → MessageMapper (DSL-маппинг через MappingExecutor)
  → OutputProducer → output-topic (OutputMessage JSON)
  → ResultProducer → result-topic (метаданные: успех / ошибка)
```

При ошибке обработки `ProcessingService` перехватывает исключение и отправляет `ResultMessage` с флагом `success=false` в `result-topic` вместо краша.

## Модели

**`InputMessage`** — входное событие заказа:

| Поле | Тип | Описание |
|------|-----|----------|
| `orderId` | String | Идентификатор заказа |
| `customerId` | String | Идентификатор клиента |
| `customerFirstName` / `customerLastName` | String | Имя и фамилия |
| `customerEmail` | String | Email (с возможными пробелами) |
| `phoneRaw` | String | Телефон в произвольном формате |
| `status` | String | `CREATED` / `PROCESSING` / `DONE` / `FAILED` |
| `totalAmountKopecks` | Long | Сумма в копейках |
| `currency` | String | `rub` / `usd` |
| `itemCount` | Integer | Количество позиций |
| `description` | String | Описание (может быть длинным) |
| `createdAtEpoch` | Long | Unix timestamp в мс |
| `sourceSystem` | String | `web` / `mobile` / `api` |
| `priorityCode` | Integer | `1`=LOW, `2`=NORMAL, `3`=HIGH |
| `internalNote` | String | Внутренняя заметка (не попадает в output) |

**`OutputMessage`** — обогащённое событие: нормализованные контакты, статус в двух представлениях (код + метка), сумма в рублях, ISO-8601 дата, фиксированная версия схемы `v2`.

**`ResultMessage`** — метаданные выполнения: `success`, топик/партиция/смещение output-сообщения или `errorMessage` при сбое.

## DSL-маппинг

Бизнес-логика трансформации живёт в `src/main/resources/mapping-config.mmap`. Java-код трогать не нужно.

### Синтаксис

```
mapping MappingName {
    sourceField -> targetField                              # прямое копирование
    sourceField -> targetField | Processor1 | Processor2   # цепочка обработчиков
    (field1, field2) -> target | ConcatProcessor(sep=" ")  # несколько источников
    sourceField -> target | Processor when field != null   # условие
    $"literal" -> target when field == null                # литеральное значение
    ignore fieldName                                        # пропустить поле
}
```

Литералы: `$null`, `$true`, `$false`, `$123`, `$"string"`.

### Текущий маппинг (`OrderMapping`)

```
orderId    -> orderId / inputId
customerId -> customerId
(customerFirstName, customerLastName) -> fullName | ConcatProcessor(separator=" ")
customerEmail -> email | TrimProcessor | LowerCaseProcessor
phoneRaw      -> phone | PhoneNormalizerProcessor
status -> statusCode  | OrderStatusCodeProcessor
status -> statusLabel | OrderStatusLabelProcessor  when status != null
$"UNKNOWN" -> statusLabel                          when status == null
totalAmountKopecks -> totalAmountRubles | KopecksToRublesProcessor
currency -> currency | TrimProcessor | UpperCaseProcessor | DefaultValueProcessor(default="RUB")
description  -> description | TruncateProcessor(maxLength=500, suffix="...")
sourceSystem -> source | TrimProcessor | LowerCaseProcessor | DefaultValueProcessor(default="unknown")
priorityCode -> priority | PriorityLabelProcessor
createdAtEpoch -> createdAt | EpochToIsoProcessor
$"v2"          -> schemaVersion
ignore internalNote
```

### Встроенные процессоры

| Процессор | Параметры | Действие |
|-----------|-----------|----------|
| `TrimProcessor` | — | Обрезает пробелы |
| `LowerCaseProcessor` | — | Переводит в нижний регистр |
| `UpperCaseProcessor` | — | Переводит в верхний регистр |
| `ConcatProcessor` | `separator` | Склеивает несколько полей |
| `TruncateProcessor` | `maxLength`, `suffix` | Обрезает строку до N символов |
| `DefaultValueProcessor` | `default` | Подставляет значение по умолчанию если пусто |

### Кастомные процессоры

| Процессор | Действие |
|-----------|----------|
| `PhoneNormalizerProcessor` | Нормализует телефонный номер |
| `EpochToIsoProcessor` | Unix timestamp (мс) → ISO-8601 строка |
| `KopecksToRublesProcessor` | Копейки → рубли (Long → Double) |
| `OrderStatusCodeProcessor` | Статус-строка → числовой код (CREATED=1, …) |
| `OrderStatusLabelProcessor` | Статус-строка → читаемая метка |
| `PriorityLabelProcessor` | Числовой код → LOW / NORMAL / HIGH |

### Добавление нового процессора

1. Создать `@Component`-класс, реализующий `FieldProcessor`:
   ```java
   @Component("MyProcessor")
   public class MyProcessor implements FieldProcessor {
       @Override
       public Object process(Object input, Map<String, String> params) {
           // логика
       }
   }
   ```
2. Использовать имя бина в DSL: `field -> target | MyProcessor`

## Быстрый старт

### Требования

- Java 21+, Maven 3.9+
- Docker & Docker Compose (для локальной Kafka)

### Запуск

```bash
# Поднять Kafka
./kafka.sh up

# Запустить приложение
mvn spring-boot:run

# Отправить тестовое сообщение
./kafka.sh send-test

# Посмотреть результат
./kafka.sh consume output-topic
./kafka.sh consume result-topic
```

### Сборка и тесты

```bash
mvn compile
mvn test
mvn clean package
```

## Утилиты Kafka (`kafka.sh`)

```bash
./kafka.sh up                    # Запустить Kafka (Docker Compose)
./kafka.sh down                  # Остановить
./kafka.sh restart               # Перезапустить брокер
./kafka.sh logs                  # Логи брокера (follow)
./kafka.sh topics                # Список топиков
./kafka.sh describe <topic>      # Подробности о топике
./kafka.sh produce <topic>       # Интерактивный продюсер
./kafka.sh consume <topic>       # Чтение с начала
./kafka.sh send-test             # Отправить тестовый заказ в input-topic
./kafka.sh lag [group]           # Consumer lag группы
```

## Конфигурация

| Переменная окружения | По умолчанию | Описание |
|----------------------|--------------|----------|
| `KAFKA_BOOTSTRAP_SERVERS` | `0.0.0.0:9092` | Адрес Kafka-брокера |
| `KAFKA_CONSUMER_GROUP` | `my-app-group` | Consumer group ID |

Ключевые свойства `application.properties`:

```properties
server.port=8090
management.server.port=8091                         # Actuator / метрики
app.kafka.topics.input=input-topic
app.kafka.topics.output=output-topic
app.kafka.topics.result=result-topic
app.mapping.config=classpath:mapping-config.mmap    # Путь к DSL-файлу
```

## Мониторинг

- **Health**: `http://localhost:8091/actuator/health`
- **Prometheus**: `http://localhost:8091/actuator/prometheus`

## Структура проекта

```
src/main/java/com/example/
├── config/              # KafkaConfig, TopicProperties
├── consumer/            # InputConsumer (@KafkaListener)
├── dsl/
│   ├── engine/          # MappingExecutor, MappingRegistry
│   ├── model/           # AST: MappingDefinition, FieldRule, Condition, …
│   ├── parser/          # MappingDslParser
│   └── processor/
│       ├── builtin/     # TrimProcessor, ConcatProcessor, …
│       └── custom/      # PhoneNormalizerProcessor, EpochToIsoProcessor, …
├── mapper/              # MessageMapper (typed ↔ Map<String,Object>)
├── model/               # InputMessage, OutputMessage, ResultMessage
└── service/             # ProcessingService
src/main/resources/
├── application.properties
└── mapping-config.mmap  # Декларативный DSL-маппинг
```
