1. Artemis Queue String JSON To Kafka JSON - Apache Camel
    Use case:- 
       An Apache Camel-based solution for transferring and 
       transforming JSON string messages from an Artemis Queue to a Kafka topic.
       The integration is robust, scalable, and designed for real-time message
       streaming and processing.

    Features:- 
    * Message Ingestion: Seamlessly consumes messages from an Artemis Queue.
    * Data Transformation: Converts String-based JSON to Kafka-compatible JSON format.
    * Kafka Integration: Publishes transformed messages to specified Kafka topics.
    * Apache Camel Routing: Flexible and easily customizable integration routes.
    * Error Handling: Basic logging and fault tolerance built-in.

    Configuration
        Edit the relevant configuration file (e.g., application.properties or camel-context.xml) to set:

        Artemis Queue connection URL
        Kafka broker URL
        Source queue and target topic names

   Customization
       Add processors or beans for custom transformation logic.
       Implement advanced error handling as needed.
       Extend to additional endpoints (e.g., REST, file, etc.) using Camel components.

   🧩 Camel Route Overview
   Below is a simplified Camel route example:

        from("artemis:queue:{{artemis.queue.name}}")
        .routeId("ArtemisToKafkaRoute")
        .unmarshal().json(JsonLibrary.Jackson)
        .to("kafka:{{kafka.topic.name}}?brokers={{kafka.bootstrap.servers}}");
        Input: Artemis Queue with String JSON messages
        Processing: Unmarshalling and (optional) transformation
        Output: Kafka Topic
   Dependencies & their Versions:-
        Java : 17+
        Apache Camel : 4.14.0
        Camle JMS Starter : 4.14.0
        Artemis JMS Client : 2.41.0
        