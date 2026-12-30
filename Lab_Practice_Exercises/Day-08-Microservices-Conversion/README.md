# Day 08 – Convert Monolith into Microservices

| Service | Port | Database Schema | Base Endpoint |
|---------|------|-----------------|---------------|
| `student-service` | `8081` | `student_ms_db` | `/api/students` |
| `course-service` | `8082` | `course_ms_db` | `/api/courses` |
| `marks-service` | `8083` | `marks_ms_db` | `/api/marks` |

Each service is an independent Spring Boot Maven project with its own controller, service layer, repository, and MySQL database schema.

## Screenshots

![day08-three-services](screenshots/day08-three-services.png)
