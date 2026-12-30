# Day 13 – GenAI Backend Evaluation & Student Management Microservices Mini Project

## Exercise 1: Sample REST API Test Cases
| TC ID | Endpoint | Payload / Input | Expected Status | Expected Result |
|-------|----------|-----------------|-----------------|-----------------|
| TC-01 | `GET /api/students` | — | `200 OK` | Returns JSON array of students |
| TC-02 | `POST /api/students` | Valid student JSON | `201 Created` | Persists record and returns generated ID |
| TC-03 | `POST /api/students` | Empty `studentName` | `400 Bad Request` | Validation message `"Student name cannot be empty"` |
| TC-04 | `POST /api/students` | `marks: 120` | `400 Bad Request` | Validation message `"Marks must be between 0 and 100"` |
| TC-05 | `POST /api/students` | Duplicate `email` | `409 Conflict` | `DuplicateStudentException` payload |
| TC-06 | `GET /api/students/999` | Non-existent ID | `404 Not Found` | `StudentNotFoundException` payload |
| TC-07 | `DELETE /api/students/1` | Existing ID | `204 No Content` | Record removed from database |

## Exercise 2: Spring Boot Exception Debugging Guide
**Example Exception:** `org.springframework.web.client.ResourceAccessException: I/O error on GET request for "http://localhost:8082/api/courses": Connection refused`
1. **Meaning:** `student-service` attempted an HTTP call to `course-service` on port `8082`, but nothing accepted the TCP connection.
2. **Debugging Steps:**
   - Confirm `course-service` is running and listening on `8082`.
   - Check Eureka dashboard (`http://localhost:8761`) if using `lb://course-service`.
   - Verify port conflicts or firewall blocks.
   - Wrap outbound calls in Resilience4J `@CircuitBreaker` (see `Day-11-Resilience4J-CircuitBreaker`).

## Exercise 3: Generated & Verified SQL Queries
See `database/student_microservices_schema.sql` for schema creation and analytical verification queries (`GROUP BY`, `ORDER BY`, `HAVING`).

## Exercise 4: Spring Boot Service Class Code Review
Improvements identified when reviewing `StudentService`:
1. Use **constructor injection** (`private final`) instead of field `@Autowired` for testability and immutability.
2. Add `@Transactional` on write methods and `@Transactional(readOnly = true)` on read queries.
3. Return **DTOs** instead of exposing JPA entities directly over REST.
4. Validate business invariants (duplicate email, marks range `0–100`) before persisting.
5. Emit structured SLF4J logs rather than `System.out.println`.

## Exercise 5: Backend Mini Project Architecture
```mermaid
flowchart LR
    Client["Client / Postman / Frontend"] --> GW["API Gateway (:8080)"]
    GW --> SS["student-service (:8081)"]
    GW --> CS["course-service (:8082)"]
    GW --> MS["marks-service (:8083)"]
    SS & CS & MS & GW --> EU["Eureka Server (:8761)"]
    SS -- "OpenFeign + Resilience4J" --> CS
    SS -- "student-events" --> KF["Apache Kafka (:9092)"]
    KF --> MS
    SS --> DB1[("student_ms_db")]
    CS --> DB2[("course_ms_db")]
    MS --> DB3[("marks_ms_db")]
```

All components are implemented in `Day-01` through `Day-12` (and our full EventHub production capstone is in `Capstone-Project/`).

## Screenshots

![Verification queries run on MariaDB with sample rows (not MySQL Workbench)](screenshots/day13-sql-queries.png)
