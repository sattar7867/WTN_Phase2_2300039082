# Day 09 – Netflix OSS (Eureka) and Spring Cloud OpenFeign

## Exercises Covered
- **Exercise 1:** `eureka-server` on port `8761` (`@EnableEurekaServer`).
- **Exercise 2–4:** Register `student-service` (`8081`), `course-service` (`8082`), and `marks-service` (`8083`) by adding `spring-cloud-starter-netflix-eureka-client` and `eureka.client.service-url.defaultZone=http://localhost:8761/eureka/`.
- **Exercise 5:** Verify registrations at `http://localhost:8761`.
- **Exercise 6:** Service-to-service communication using Spring Cloud LoadBalancer and OpenFeign (`@FeignClient(name = "course-service")`, `@FeignClient(name = "marks-service")`).

## Run order
Run `mvn spring-boot:run` in each folder: `eureka-server`, `course-service`, `marks-service`, then `student-feign-client`.
Set your MySQL password in the course and marks `application.properties`, then open `http://localhost:8081/api/students/1/summary`.

## Screenshots

![day09-eureka-dashboard](screenshots/day09-eureka-dashboard.png)

![day09-feign-summary](screenshots/day09-feign-summary.png)
