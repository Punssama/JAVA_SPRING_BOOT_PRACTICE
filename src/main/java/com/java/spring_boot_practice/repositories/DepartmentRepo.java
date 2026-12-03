package com.java.spring_boot_practice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import com.java.spring_boot_practice.models.Department;
import java.util.Optional;

public interface DepartmentRepo extends JpaRepository<Department, Long> {
    Optional<Department> findByDepartmentId(Long id);
}
