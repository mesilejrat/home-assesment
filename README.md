# Sporty Backend Project: Sports Betting Settlement Service

Last updated: 2025-08-19

This repository implements a small, event-driven backend for settling sports bets based on event outcomes. It accepts event outcome requests via HTTP, publishes them to Kafka, simulates a downstream RocketMQ forwarding, and settles matching bets in an H2 database using Liquibase migrations.
---

## Contents
- What you get
- Architecture in a nutshell
- Quick start with Docker Compose
- Running locally without Docker
- Configuration
- API reference and examples
- Messaging (Kafka) details
- Database (H2 + Liquibase)
- Observability
- Testing
- Troubleshooting
- Project structure
- Notes

---

## What you get
- Spring Boot 3 service (Java 21)
- REST endpoints for:
  - Posting event outcomes (```/event-outcomes```)
  - Basic CRUD for bets (```/bets```)
- Kafka producer and consumer using JSON serialization
- RocketMQ mocked service to simulate downstream processing
- H2 in-memory DB with Liquibase changelogs
- Docker Compose for Zookeeper, Kafka, Kafka UI, and the app
- Unit tests for controllers, services, producer, and consumer
- Includes a Liquibase script that pre-populates the database with 10 sample bets (event IDs 1101–1110).  
  Among these, only the bet associated with event ID 1110 is marked as **SETTLED** by default, while all others remain unsettled.
---

## Architecture in a nutshell
- HTTP call POST ```/event-outcomes``` receives an EventDto (eventID, eventName, eventWinnerID).
- Service publishes the event to a Kafka topic configured via ```app.kafka.topic.bet-events``` (default: event-outcomes) with key = eventID.
- Kafka listener consumes the message and forwards it to a mocked RocketMQ service.
- Mocked RocketMQ service settles matching UNSETTLED bets in the DB by setting status to SETTLED when eventID matches the bet.

---

## Quick start with Docker Compose
Prerequisites: Docker and Docker Compose.

1) Clone and run

```bash
git clone https://github.com/mesilejrat/home-assessment
cd home-assessment
docker compose up --build
```

2) Services and ports
- App: http://localhost:8088
- Swagger: http://localhost:8088/swagger-ui/index.html
- Kafka (external listener): localhost:9094
- Kafka UI: http://localhost:8081
- Database UI: http://localhost:8088/h2-console
    * JDBC URL: jdbc:h2:mem:testdb
    * username:sa
    * password: (leave it empty)

3) Health check (app should start quickly)

```bash
curl -i http://localhost:8088/actuator/health || true
```

4) Post an event outcome

```bash
curl -X POST http://localhost:8088/event-outcomes \
  -H 'Content-Type: application/json' \
  -d '{
        "eventID": "1101",
        "eventName": "Team A vs Team B",
        "eventWinnerID": "42"
      }'
```
Response: "Event outcome now it's being processed..."

5) Inspect Kafka
- Open Kafka UI at ```http://localhost:8081```
- Topic: event-outcomes (auto-created)
- You should see records with key = eventID and JSON value.
- You could use Swagger to see that the bet with that event ID is settled, or you can use the h2-console ui to do a query.

---

## Running locally without Docker
Prerequisites: Java 21, Gradle Wrapper (provided). You still need Kafka running; the easiest is to start only Zookeeper + Kafka using Compose.

1) Start infra only
```bash
docker compose up -d zookeeper kafka kafka-ui
```

2) Run the app locally
```bash
./gradlew bootRun
```
- App will be on http://localhost:8080
- Kafka bootstrap servers should be set to localhost:9094 (see Configuration below)

---

## Configuration
Main properties (see src/main/resources/application.properties):
- spring.kafka.bootstrap-servers: default localhost:9094
- spring.kafka.consumer.group-id: homeassessment-group
- app.kafka.topic.bet-events: event-outcomes
- H2: jdbc:h2:mem:testdb

Overriding via environment variables (examples):
- SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 (used in docker-compose)
- SPRING_PROFILES_ACTIVE=docker

Kafka topic is created on startup via a NewTopic bean with the name from app.kafka.topic.bet-events.

---

## API reference and examples
Base URL
- Docker: http://localhost:8088
- Local bootRun: http://localhost:8080

1) POST /event-outcomes
- Body
```json
{
  "eventID": "1101",
  "eventName": "Team A vs Team B",
  "eventWinnerID": "42"
}
```
- Response: 200 OK with a text message

2) Bets CRUD
- Create
```bash
curl -X POST http://localhost:8088/bets \
  -H 'Content-Type: application/json' \
  -d '{
        "userId": 1,
        "eventId": 101,
        "eventMarketId": 555,
        "eventWinnerId": 42,
        "betAmount": 12.50,
        "betStatus": "UNSETTLED"
      }'
```
- Get by ID
```bash
curl http://localhost:8088/bets/1
```
- List
```bash
curl http://localhost:8088/bets
```
- Update
```bash
curl -X PUT http://localhost:8088/bets/1 \
  -H 'Content-Type: application/json' \
  -d '{
        "userId": 1,
        "eventId": 101,
        "eventMarketId": 555,
        "eventWinnerId": 42,
        "betAmount": 20.00,
        "betStatus": "UNSETTLED"
      }'
```
- Delete
```bash
curl -X DELETE http://localhost:8088/bets/1 -i
```

---

## Messaging (Kafka) details
- Topic: event-outcomes (configurable via app.kafka.topic.bet-events)
- Producer key: eventID (string)
- Value: JSON serialization of AbstractEventPayload/EventDto
- Producer configs: acks=all, enable.idempotence=true
- Consumer: @KafkaListener on app.kafka.topic.bet-events, forwards EventDto to mocked RocketMQ
- Kafka UI is available at http://localhost:8081 for inspecting topics and messages

---

## Database (H2 + Liquibase)
- In-memory H2 DB for simplicity
- Liquibase changelogs under src/main/resources/db/changelog
- H2 console (Docker run): http://localhost:8088/h2-console
  - JDBC URL: jdbc:h2:mem:testdb
  - User: sa, Password: (empty)

When an event outcome is processed, bets with matching eventId and UNSETTLED status are updated to SETTLED.

---

## Observability
- Logging via SLF4J. Kafka producer logs send results. Consumer logs received messages.
---

## Testing
Run all tests
```bash
./gradlew test
```

Tests include unit coverage for controllers, services, producers, and consumers.

---

## Troubleshooting
- Port 9094 already in use: stop other Kafka instances or change the mapped port in docker-compose.yml.
- App not connecting to Kafka: ensure Docker Compose logs show Kafka is ready; verify bootstrap servers (localhost:9094 when running locally; kafka:9092 inside Docker).
- No messages in Kafka: check app logs, verify POST /event-outcomes request body; inspect Kafka UI topic event-outcomes.
- H2 console not accessible: ensure app container is up and mapped on 8088.

---

## Project structure (high-level)
- Dockerfile, docker-compose.yml
- docs/
  - Home Assignment Backend Engineer - Kafka & RocketMQ..pdf
- src/main/java/com/sportygroup/homeassessment
  - controller/ (BetController, EventOutcomeController)
  - service/ (SportBetsService, RocketMqMockedService)
  - kafka/ (producer, consumer, config)
  - entity/, repository/
- src/main/resources
  - application.properties
  - db/changelog
- src/test/java/... (unit tests)

---

## Notes
- Default topic: event-outcomes
- Default consumer group: homeassessment-group
