# Day 12 – Event-Driven Microservices using Apache Kafka

## Workflow
`Student Registration (POST :8081/api/students/register)` → `Kafka Producer` → `student-events` topic → `Kafka Consumer` → `Marks Service (:8083/api/marks/events)`

## Steps
1. Start Kafka broker (KRaft mode, no ZooKeeper needed):
   ```bash
   docker compose up -d
   ```
2. (Optional) Manually create topic `student-events`:
   ```bash
   docker exec -it wtn-kafka /opt/kafka/bin/kafka-topics.sh --create --topic student-events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
   ```
3. Run `student-producer` and `marks-consumer` via `mvn spring-boot:run`.
4. Send registration event:
   ```bash
   curl -X POST http://localhost:8081/api/students/register -H "Content-Type: application/json" \
     -d '{"studentId":"101","studentName":"Meera Nair","department":"CSE"}'
   ```
5. Verify consumed events:
   ```bash
   curl http://localhost:8083/api/marks/events
   ```

## Screenshots

![day12-kafka-flow](screenshots/day12-kafka-flow.png)
