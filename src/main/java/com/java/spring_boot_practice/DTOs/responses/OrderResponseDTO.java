package com.java.spring_boot_practice.DTOs.responses;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class OrderResponseDTO {
    private String orderCode;
    private String customerName;
    private String staffName;
    private List<OrderItemsResponseDTO> items = new ArrayList<>();
    private BigDecimal totalPriceOfOrder;
    private String status;

}
