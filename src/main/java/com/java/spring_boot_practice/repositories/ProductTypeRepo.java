package com.java.spring_boot_practice.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.java.spring_boot_practice.models.ProductType;

public interface ProductTypeRepo extends JpaRepository<ProductType, Long> {

}
