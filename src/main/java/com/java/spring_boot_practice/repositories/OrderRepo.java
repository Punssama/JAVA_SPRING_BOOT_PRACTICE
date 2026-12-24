package com.java.spring_boot_practice.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.spring_boot_practice.models.Eorder;

public interface OrderRepo extends JpaRepository<Eorder, Long> {
        @Query("""
                        SELECT DISTINCT o FROM Eorder o
                        LEFT JOIN FETCH o.customer
                        LEFT JOIN FETCH o.staff
                        LEFT JOIN FETCH o.orderDetails od
                        LEFT JOIN FETCH od.product
                        WHERE o.orderId = :orderId
                        """)
        Optional<Eorder> findByIdWithDetails(@Param("orderId") Long orderId);

        @Override
        @Query("""
                        SELECT DISTINCT o FROM Eorder o
                        LEFT JOIN FETCH o.customer
                        LEFT JOIN FETCH o.staff
                        LEFT JOIN FETCH o.orderDetails od
                        LEFT JOIN FETCH od.product
                        """)
        List<Eorder> findAll();

        @Query("""
                        SELECT DISTINCT o FROM Eorder o
                        LEFT JOIN FETCH o.customer c
                        LEFT JOIN FETCH o.staff st
                        LEFT JOIN FETCH c.user
                        LEFT JOIN FETCH st.user
                        LEFT JOIN FETCH o.orderDetails od
                        LEFT JOIN FETCH od.product
                        WHERE o.orderCode = :orderCode
                        """)
        Optional<Eorder> findByOrderCodeWithDetails(@Param("orderCode") String orderCode);

}