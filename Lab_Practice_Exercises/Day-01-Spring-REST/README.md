# Day 01 – Spring REST API Fundamentals

## Exercises Covered
- **Exercise 1:** Spring Boot Student Management REST application with `Student` (`studentId`, `studentName`, `department`, `email`, `marks`) and `StudentController` exposing:
  - `GET /students`
  - `GET /students/{id}`
  - `POST /students`
  - `PUT /students/{id}`
  - `DELETE /students/{id}`
- **Exercise 2:** Postman collection provided in `postman/Day01-Student-REST.postman_collection.json`.

## Run
```bash
mvn spring-boot:run
```
Base URL: `http://localhost:8080/students`

## Quick Test (`curl`)
```bash
curl http://localhost:8080/students
curl -X POST http://localhost:8080/students -H "Content-Type: application/json" \
  -d '{"studentName":"Kiran Nair","department":"CSE","email":"kiran@example.com","marks":87}'
```

## Viva Notes
- `@RestController` combines `@Controller` + `@ResponseBody` so return values serialize to JSON.
- HTTP methods map cleanly to CRUD: `POST` (Create), `GET` (Read), `PUT` (Update), `DELETE` (Delete).
- `ResponseEntity` controls HTTP status codes (`200 OK`, `201 Created`, `404 Not Found`).

## Screenshots

![day01-get-post](screenshots/day01-get-post.png)
