package com.java.spring_boot_practice.DTOs.responses;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class OrderItemsResponseDTO {
    private String prodName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal total;

}
