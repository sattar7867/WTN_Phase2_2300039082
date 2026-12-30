# Day 11 – Circuit Breaker using Resilience4J

## Configuration (`courseServiceCB`)
- `slidingWindowSize`: `5`
- `minimumNumberOfCalls`: `3`
- `failureRateThreshold`: `50%`
- `waitDurationInOpenState`: `15s`
- `permittedNumberOfCallsInHalfOpenState`: `2`

## Observe States (`CLOSED` → `OPEN` → `HALF_OPEN`)
1. Call `GET http://localhost:8081/api/students/1/courses` with `course-service` **running** → state is `CLOSED`.
2. Stop `course-service` and hit the endpoint 3+ times → fallback returns immediately; circuit transitions to **`OPEN`**.
3. Wait 15 seconds → state transitions to **`HALF_OPEN`** and allows 2 trial calls.
4. Check live state at `http://localhost:8081/actuator/circuitbreakers` and `http://localhost:8081/actuator/health`.

## Screenshots

![day11-circuit-breaker](screenshots/day11-circuit-breaker.png)
