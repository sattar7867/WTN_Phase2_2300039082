# Day 04 – Exception Handling and REST API Validation

## Exercises Covered
- **Exercise 1:** Custom exceptions — `StudentNotFoundException`, `DuplicateStudentException`, `InvalidMarksException`.
- **Exercise 2:** Global handling using `@ControllerAdvice` and `@ExceptionHandler` (`GlobalExceptionHandler`).
- **Exercise 3:** Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Min(0)`, `@Max(100)`).

## Run
```bash
mvn spring-boot:run
```
Test validation by posting empty `studentName`, invalid `email`, or `marks: 150`.

## Screenshots

![day04-errors](screenshots/day04-errors.png)
