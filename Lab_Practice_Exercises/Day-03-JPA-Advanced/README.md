# Day 03 – Spring Data JPA Advanced Operations

## Exercises Covered
- **Exercise 1 (Pagination & Sorting):** `/students/page?page=0&size=5&sortBy=marks&dir=desc`, `/students/sorted/by-name`, `/students/sorted/by-marks`, `/students/department/{dept}`.
- **Exercise 2 (Entity Relationships):**
  - `Student` ↔ `Address` (`@OneToOne` with foreign key `address_id`)
  - `Department` ↔ `Student` (`@OneToMany` / `@ManyToOne`)
  - `Student` ↔ `Course` (`@ManyToMany` with join table `student_courses`)
- **Exercise 3 (Custom JPQL Queries):**
  - `findTopPerformers(minMarks)`
  - `findByDepartmentAndMarksRange(dept, min, max)`
  - `findAverageMarksByDepartment(dept)`
  - `findStudentsEnrolledInCourse(courseCode)`

## Run
Configure MySQL password in `src/main/resources/application.properties` and run:
```bash
mvn spring-boot:run
```

## Screenshots

![day03-paging-jpql](screenshots/day03-paging-jpql.png)
