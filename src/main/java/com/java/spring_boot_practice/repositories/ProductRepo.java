package com.java.spring_boot_practice.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.spring_boot_practice.models.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepo extends JpaRepository<Product, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.prodId = :id")
    Optional<Product> findByProductIdWithLock(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.prodCode = :code")
    Optional<Product> findByProductCodeWithLock(@Param("code") String code);

    boolean existsByProdCode(String prodCode);

    @Override
    @EntityGraph(attributePaths = { "productType" })
    List<Product> findAll();

    @EntityGraph(attributePaths = { "productType" })
    Page<Product> findByIsActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = { "productType" })
    Page<Product> findByIsActiveTrueAndProdNameContainingIgnoreCase(String keyword, Pageable pageable);
}