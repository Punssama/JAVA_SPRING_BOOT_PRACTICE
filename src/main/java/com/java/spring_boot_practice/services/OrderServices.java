package com.java.spring_boot_practice.services;

import java.util.List;

import com.java.spring_boot_practice.DTOs.requests.OrderRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.models.Eorder;

public interface OrderServices {
    OrderResponseDTO getOrderById(Long orderId);

    OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO);

    List<OrderResponseDTO> getAllOrders();
}
