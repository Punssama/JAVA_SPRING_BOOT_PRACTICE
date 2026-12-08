package com.java.spring_boot_practice.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.java.spring_boot_practice.models.Customer;

public interface CustomerRepo extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCustomerId(Long customerId);

    Optional<Customer> findByCustomerCode(String customerCode);

    @Override
    @EntityGraph(attributePaths = { "user" })
    List<Customer> findAll();
}