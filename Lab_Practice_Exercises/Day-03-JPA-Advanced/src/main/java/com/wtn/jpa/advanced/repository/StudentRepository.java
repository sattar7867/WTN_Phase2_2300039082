package com.wtn.jpa.advanced.repository;

import com.wtn.jpa.advanced.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Pagination + filter by department name
    Page<Student> findByDepartment_NameIgnoreCase(String deptName, Pageable pageable);

    // Custom JPQL Queries
    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopPerformers(@Param("minMarks") double minMarks);

    @Query("SELECT s FROM Student s JOIN s.department d WHERE UPPER(d.name) = UPPER(:dept) AND s.marks BETWEEN :min AND :max")
    List<Student> findByDepartmentAndMarksRange(@Param("dept") String dept, @Param("min") double min, @Param("max") double max);

    @Query("SELECT AVG(s.marks) FROM Student s WHERE UPPER(s.department.name) = UPPER(:dept)")
    Double findAverageMarksByDepartment(@Param("dept") String dept);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.code = :courseCode")
    List<Student> findStudentsEnrolledInCourse(@Param("courseCode") String courseCode);
}
