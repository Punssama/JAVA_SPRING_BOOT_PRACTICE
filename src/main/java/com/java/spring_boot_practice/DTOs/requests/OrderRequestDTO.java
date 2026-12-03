package com.java.spring_boot_practice.DTOs.requests;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequestDTO {
    @NotNull(message = "Customer ID must not be null")
    private Long customerId;

    @NotEmpty(message = "Order items must be be empty")
    @Valid
    private List<OrderItemRequestDTO> items = new ArrayList<>();
    private String staffCode;

}
