package com.wtn.jpa.advanced.repository;

import com.wtn.jpa.advanced.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
