# Day 02 – Spring Data JPA and Database Connectivity

## Exercises Covered
- **Exercise 1:** MySQL `studentdb` setup (`database/studentdb.sql`), `application.properties`, `Student` entity, `StudentRepository extends JpaRepository<Student, Long>`, CRUD (`save`, `findAll`, `findById`, `deleteById`).
- **Exercise 2:** Derived query methods:
  - `findByDepartment(String department)`
  - `findByStudentName(String studentName)`
  - `findByMarksGreaterThan(double marks)`
- **Exercise 3:** Verification SQL queries included in `database/studentdb.sql`.

## Run
1. Update `spring.datasource.password` in `src/main/resources/application.properties`.
2. Run `database/studentdb.sql` in MySQL Workbench.
3. Run `mvn spring-boot:run`.

## Custom Endpoints
- `GET /students/department/{dept}`
- `GET /students/name/{name}`
- `GET /students/marks-above/{marks}`

## Screenshots

![day02-jpa-crud](screenshots/day02-jpa-crud.png)

![day02-sql-queries](screenshots/day02-sql-queries.png)
