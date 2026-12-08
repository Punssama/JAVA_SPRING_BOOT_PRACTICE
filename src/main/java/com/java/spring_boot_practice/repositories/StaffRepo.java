package com.java.spring_boot_practice.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.java.spring_boot_practice.models.Staff;

public interface StaffRepo extends JpaRepository<Staff, Long> {
    @Override
    @EntityGraph(attributePaths = { "department", "user" })
    List<Staff> findAll();

    Optional<Staff> findByStaffCode(String staffCode);
}