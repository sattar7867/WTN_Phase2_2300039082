# Day 07 – Introduction to Microservices (Monolith Baseline)

## Exercises Covered
- **Exercise 1:** Single Spring Boot monolith containing 4 modules: `Student`, `Course`, `Marks`, and `Department`.
- **Exercise 2 (Dependencies Between Modules):**
  - `Student` belongs to a `Department`.
  - `Marks` depends on both `Student` (`studentId`) and `Course` (`courseId`).
  - All four modules share one JVM process, one `pom.xml`, and one database (`monolithdb`).
- **Exercise 3 (Monolith Architecture Diagram):**
```mermaid
flowchart TB
    Client["Client (Postman / Browser)"] --> App["Single Spring Boot Monolith (:8080)"]
    subgraph App
        S["Student Module"]
        C["Course Module"]
        M["Marks Module"]
        D["Department Module"]
    end
    M --> S
    M --> C
    S --> D
    App --> DB[("Single Shared Database")]
```
- **Exercise 4 (Monolith vs Microservices):**
| Aspect | Monolith | Microservices |
|--------|----------|---------------|
| Deployment | Single JAR/WAR | Independent deployables |
| Database | Shared DB | Database-per-service |
| Scaling | Scale entire app | Scale hot services independently |
| Fault Isolation | One crash affects all | Isolated with circuit breakers |
| Complexity | Low initially | Higher (discovery, gateway, tracing) |

## Screenshots

![day07-monolith](screenshots/day07-monolith.png)
