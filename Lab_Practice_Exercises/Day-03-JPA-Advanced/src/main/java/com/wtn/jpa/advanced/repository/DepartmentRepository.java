package com.wtn.jpa.advanced.repository;

import com.wtn.jpa.advanced.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
