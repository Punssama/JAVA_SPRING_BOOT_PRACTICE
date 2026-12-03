package com.java.spring_boot_practice.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.*;

import com.java.spring_boot_practice.models.Customer;

public interface CustomerRepo extends JpaRepository<Customer, Long> {
    public Optional<Customer> findByCustomerId(Long customerId);
}
