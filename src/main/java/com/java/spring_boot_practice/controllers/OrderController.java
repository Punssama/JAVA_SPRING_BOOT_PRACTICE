package com.java.spring_boot_practice.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.requests.OrderRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.services.OrderServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/order")
public class OrderController {
    private final OrderServices orderServices;

    @GetMapping()
    @PreAuthorize("hasAuthority('order:read')")
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        List<OrderResponseDTO> orders = orderServices.getAllOrders();
        return ResponseEntity.status(HttpStatus.OK).body(orders);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('order:read')")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(orderServices.getOrderById(id));
    }

    @PostMapping("/place")
    @PreAuthorize("hasAuthority('order:create')")
    public ResponseEntity<OrderResponseDTO> placeOrder(@Valid @RequestBody OrderRequestDTO orderRequestDTO) {
        // TODO: process POST request
        OrderResponseDTO placedOrder = orderServices.placeOrder(orderRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(placedOrder);

    }

}
