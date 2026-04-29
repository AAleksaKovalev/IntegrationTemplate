# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build & test
mvn compile
mvn test
mvn clean package

# Run the application
mvn spring-boot:run

# Local Kafka (Docker Compose wrapper)
./kafka.sh up              # Start Kafka
./kafka.sh down            # Stop Kafka
./kafka.sh send-test       # Send a sample order message
./kafka.sh produce <topic> # Interactive producer
./kafka.sh consume <topic> # Consume from beginning
./kafka.sh topics          # List topics
./kafka.sh lag [group]     # Check consumer lag
```

## Architecture

This is a Spring Boot 4.0.0 / Java 21 Kafka processing application that implements a **declarative mapping DSL** for transforming order messages. Business logic lives in `src/main/resources/mapping-config.mmap` — a custom DSL file that defines field transformations without touching Java code.

### Data Flow

```
input-topic (JSON)
  → InputConsumer (@KafkaListener)
  → ProcessingService (deserializes JSON → InputMessage)
  → MessageMapper (coordinates 3 mappings via MappingExecutor)
  → OutputProducer → output-topic (OutputMessage JSON)
  → ResultProducer → result-topic (success/failure metadata)
```

On failure, `ProcessingService` catches the exception, maps to a failure `ResultMessage`, and sends it to `result-topic` instead of crashing.

### DSL Framework (`dsl/`)

The core of the project. Three collaborating classes:

- **`MappingDslParser`** — parses `mapping-config.mmap` into `List<MappingDefinition>` (AST)
- **`MappingRegistry`** — loads and caches mappings by name at startup
- **`MappingExecutor`** — runtime engine: resolves source fields, evaluates conditions, runs processor chains, returns `Map<String, Object>`

**The DSL is fully generic — no Java class names.** Input and output are always `Map<String, Object>`.

**DSL syntax** (in `mapping-config.mmap`):
```
mapping InputToOutput {
    orderId -> orderId                                           # direct copy
    (firstName, lastName) -> fullName | ConcatProcessor(separator=" ")  # multi-field
    email -> email | TrimProcessor | LowerCaseProcessor          # processor chain
    status -> statusLabel | OrderStatusLabelProcessor when status != null
    $"UNKNOWN" -> statusLabel when status == null                # literal value
    ignore internalNote                                          # skip field
}
```

Literals: `$null`, `$true`, `$false`, `$123`, `$"string"`. Conditions: `when field == value` / `when field != value`. Legacy `from`/`to` lines are silently ignored by the parser.

**`MappingExecutor.execute(name, sources)`** — `sources` is `Map<String, Map<String, Object>>`:
- Single unnamed source: `Map.of("", inputMap)`
- Multi-source with aliases: `Map.of("input", inputMap, "meta", metaMap)` → access via `input.orderId`

The file defines 3 mappings: `InputToOutput`, `InputAndMetaToSuccessResult`, `InputToFailureResult`.

### Processor System

`FieldProcessor` is a functional interface: `Object process(Object input, Map<String, String> params)`.

Processors are Spring `@Component` beans — the bean name must match the name used in the DSL. `ProcessorRegistry` auto-discovers all `FieldProcessor` beans from the Spring context.

Built-in processors (`dsl/processor/builtin/`): `ConcatProcessor`, `TrimProcessor`, `LowerCaseProcessor`, `UpperCaseProcessor`, `TruncateProcessor`, `DefaultValueProcessor`.

Custom domain processors (`dsl/processor/custom/`): `PhoneNormalizerProcessor`, `EpochToIsoProcessor`, `KopecksToRublesProcessor`, `OrderStatusCodeProcessor`, `OrderStatusLabelProcessor`, `PriorityLabelProcessor`.

To add a new processor: create a `@Component` class implementing `FieldProcessor`, use the bean name in the DSL.

### Models

All three are Java records:
- **`InputMessage`** — 17-field order data (input contract)
- **`OutputMessage`** — 15-field enriched order (`internalNote` excluded intentionally)
- **`ResultMessage`** — execution metadata (success, topic, partition, offset, error)

**`MessageMapper`** bridges the typed model layer and the generic DSL engine: converts Java records to `Map<String, Object>` via `JsonUtils.convertValue()` before calling `MappingExecutor`, then converts the result map back to the target record. `RecordMetadata` is converted manually (only `topic`, `partition`, `offset` are extracted).

### Configuration

Key properties (`application.properties`):
- App port: `8090`, actuator/metrics port: `8091`
- Kafka bootstrap: `0.0.0.0:9092` (override via `KAFKA_BOOTSTRAP_SERVERS`)
- Consumer group: `my-app-group` (override via `KAFKA_CONSUMER_GROUP`)
- Topics: `input-topic`, `output-topic`, `result-topic`
- DSL file: `classpath:mapping-config.mmap` (override via `app.mapping.config`)

`KafkaConfig` defines topic beans and consumer/producer factories. `TopicProperties` is bound from `app.kafka.topics.*`.

### Testing

Tests use JUnit 5 + Mockito + Spring Kafka Test (embedded Kafka). Test JSON fixtures are in `src/test/resources/requests/`. Processor tests are unit tests; `ProcessingServiceTest` uses mocks.
