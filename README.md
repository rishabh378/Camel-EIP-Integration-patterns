## Camel EIP Integrations (Spring Boot + Apache Camel)

This project demonstrates multiple Apache Camel integrations and Enterprise Integration Patterns (EIP) using Spring Boot. It showcases end-to-end messaging across JMS (Artemis/ActiveMQ), Kafka, File (Excel), and MongoDB with reusable processors, endpoint builders, and clean configuration binding.

### Tech Stack
- **Java**: 17, **Spring Boot**: 3.5.x
- **Apache Camel**: 4.14.0 (Spring Boot starters)
- **Messaging**: Artemis/ActiveMQ JMS, Apache Kafka
- **Datastore**: MongoDB
- **File/Excel**: Apache POI
- **Serialization**: Jackson (JSON)

### How to Run
1) **Prerequisites**
   - **Kafka**: `localhost:29092` (configurable in `application.yml`)
   - **Artemis/ActiveMQ**: `tcp://localhost:61616` (admin/admin)
   - **MongoDB**: `mongodb://localhost:27017`

2) **Build and start**
   - `mvn clean spring-boot:run`

3) **Configuration**
   - See `src/main/resources/application.yml` for ports, topics, queues, Mongo, and file locations.

### High-level Architecture
```mermaid
flowchart LR
  subgraph Input
    JMS[Artemis JMS Queue]
    FILE[File .xlsx Directory]
    KAFKA_IN[Kafka Input Topic]
    API[REST API]
  end

  subgraph Camel Routes
    R1[FlightRoute\nJMS -> Kafka]
    R2[FlightFileToKafkaRoute\nFile(Excel) -> Kafka]
    R3[KafkaFlightRoute\nKafka -> direct(Stateful, Transform)]
    R4[StatefulFlightRoute\nStateful aggregation]
    R5[TransformFlightRoute\nTransform + to Kafka]
    R6[MongoToExcelRoute\nMongo -> Excel via direct]
  end

  subgraph Output
    KAFKA_OUT[Kafka Success/Transformed Topics]
    EXCEL_FILE[Generated Excel]
  end

  JMS --> R1 --> KAFKA_OUT
  FILE --> R2 --> KAFKA_OUT
  KAFKA_IN --> R3 --> R4
  R3 --> R5 --> KAFKA_OUT
  API --> R6 --> EXCEL_FILE
```

### Implemented Integrations
#### 1) JMS (Artemis/ActiveMQ) -> Kafka
- **Route**: `com.camel.apache.learning.routes.FlightRoute`
- **Config**: `AppProperties`, `EndpointUriBuilder`, `ActiveMQConfig`
- **Flow**:
  - **Consume**: `jms:${app.artemis.queue-name}`
  - **Process**: `FlightProcessor`
  - **Produce**: `kafka:${app.kafka.topic.success}`

- **Example message flow**:
  - Put a JSON message on Artemis queue `flight.queue`.
  - Route logs, processes, and publishes to Kafka `flight-data-topic`.

#### 2) File (Excel .xlsx) -> Kafka
- **Route**: `com.camel.apache.learning.routes.FlightFileToKafkaRoute`
- **Utilities**: `FlightEndpoints`, `KafkaFileProperties`
- **Flow**:
  - **Consume**: `.xlsx` from `app.file.source-directory` and move to `processed-directory`
  - **Process**: `FlightExcelProcessor` parses Excel to `List<Flight>`
  - **Produce**: Split, marshal to JSON, set `kafka.KEY`, publish to Kafka topic `app.kafkaFile.topic`

- **How to test**:
  - Drop an `.xlsx` file into `app.file.source-directory` (see `application.yml`).
  - Messages are published to Kafka after processing; originals are moved to `processed`.

#### 3) Kafka -> Processing -> Kafka (Transform + Stateful)
- **Routes**: `KafkaFlightRoute`, `StatefulFlightRoute`, `TransformFlightRoute`
- **Utilities**: `KafkaEndpointBuilder`
- **Flow**:
  - **Consume**: Batch JSON from `app.kafka.input-topic`
  - **Deserialize**: to `List<Flight>`
  - **Fan-out**: via `direct:` to two routes
    - **Stateful**: `StatefulFlightRoute` enriches headers (e.g., counts by departure)
    - **Transform**: `TransformFlightProcessor` derives fields (e.g., duration) and publishes to `app.kafka.output-topic`

- **How to test**:
  - Produce a batch JSON array of flights to `flight-input-topic`.
  - Observe logs for stateful counts and transformed records on `transformed-flights`.

#### 4) MongoDB -> Excel (triggered by REST)
- **Route**: `MongoToExcelRoute`
- **Controller/Service**: `FlightController` (`POST /api/v1/flights/generate-excel`), `FlightExcelService`
- **Processors**: `MongoQueryProcessor`, `ExcelGeneratorProcessor`
- **Flow**:
  - **Request**: HTTP POST receives filter map
  - **Invoke**: `direct:generateExcel`
  - **Mongo**: Set `CamelMongoDbOperation` from `mongo.operation` (aggregate/find)
  - **Query**: `mongo.database`, `mongo.collection`
  - **Generate**: Apache POI Excel at `app.excel.output-path`
  - **Respond**: Return file bytes as a download

- **Example**:
  - `curl -X POST http://localhost:8081/api/v1/flights/generate-excel -H "Content-Type: application/json" -d '{"status":"ON_TIME"}' -OJ`

### Configuration Reference (application.yml)
- **Server**: `server.port: 8081`
- **Kafka**: `spring.kafka.bootstrap-servers`, `camel.component.kafka.brokers`, `app.kafka.*`
- **Artemis**: `spring.artemis.*`, `app.artemis.queue-name`
- **MongoDB**: `spring.data.mongodb.uri`, `mongo.database`, `mongo.collection`, `mongo.operation`
- **File/Excel**: `app.file.*`, `app.excel.output-path`, `app.kafkaFile.*`

### Key Classes and Responsibilities
- **Routes**
  - `FlightRoute`: JMS -> Kafka pipeline
  - `FlightFileToKafkaRoute`: Excel file ingestion and publish to Kafka
  - `KafkaFlightRoute`: Kafka consumer, split, fan-out
  - `StatefulFlightRoute`: Stateful enrichment using headers
  - `TransformFlightRoute`: Transformation + publish to Kafka
  - `MongoToExcelRoute`: Mongo query -> Excel file generation

- **Processors**
  - `FlightProcessor`: Normalizes/validates incoming JMS payloads
  - `FlightExcelProcessor`: Reads `.xlsx`, maps rows to `Flight`
  - `TransformFlightProcessor`: Computes derived fields (e.g., duration)
  - `StatefulFlightProcessor`: Maintains per-key counts in headers
  - `MongoQueryProcessor`: Builds Mongo query/aggregation from filter
  - `ExcelGeneratorProcessor`: Writes POI workbook to disk, returns `File`

- **Configuration/Utils**
  - `AppProperties`, `KafkaRouteProperties`, `MongoProperties`, `ExcelProperties`, `KafkaFileProperties`: typed property binding
  - `EndpointUriBuilder`, `KafkaEndpointBuilder`, `FlightEndpoints`: compose safe endpoint URIs
  - `ActiveMQConfig`, `QueueInitializer`, `MongodbClient`, `JacksonConfig`: infra wiring

### Error Handling
- **Mongo**: `onException(MongoException.class)` returns HTTP 500 with a friendly message.
- **Global**: Route configuration hooks (`routeConfigurationId`) where needed.
- **Next steps**: Consider DLQ/Retry policies for JMS/Kafka.

### Running Examples
- **JMS -> Kafka**: Place a message on `flight.queue`, observe on `flight-data-topic`.
- **File -> Kafka**: Drop `.xlsx` into `app.file.source-directory`, observe publishes.
- **Kafka fan-out**: Produce JSON array to `flight-input-topic`, observe transformed output.
- **Mongo -> Excel**: Call REST endpoint to download generated Excel.

### Notes
- **Lombok** reduces boilerplate (getters/setters/constructors).
- **Endpoint builders** centralize broker addresses, topics, and options.

        