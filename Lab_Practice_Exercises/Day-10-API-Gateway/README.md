# Day 10 – Spring Cloud Gateway

## Routing Table
| Path Predicate | Target Service (Eureka) |
|----------------|-------------------------|
| `/api/students/**` | `lb://student-service` |
| `/api/courses/**` | `lb://course-service` |
| `/api/marks/**` | `lb://marks-service` |

## Direct Access vs Gateway Access
| Aspect | Direct Access (`:8081`, `:8082`, `:8083`) | API Gateway (`:8080`) |
|--------|-------------------------------------------|-----------------------|
| Entry Point | Multiple hosts/ports | Single unified entry point |
| Load Balancing | Client must handle manually | Automatic via `lb://` + Eureka |
| Cross-Cutting Concerns | Duplicated per service | Centralized (CORS, Auth, Rate Limiting) |
| Security | Internal ports exposed | Internal ports can stay private |

## Screenshots

![day10-gateway-routing](screenshots/day10-gateway-routing.png)
