package com.java.spring_boot_practice.services;

import java.util.List;

import org.springframework.security.core.Authentication;

import com.java.spring_boot_practice.DTOs.requests.OrderRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.OrderResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileDownloadResult;

public interface OrderServices {
    OrderResponseDTO getOrderById(Long orderId);

    OrderResponseDTO placeOrder(OrderRequestDTO orderRequestDTO);

    List<OrderResponseDTO> getAllOrders();

    FileDownloadResult exportInvoice(String orderCode, Authentication authentication);

}
