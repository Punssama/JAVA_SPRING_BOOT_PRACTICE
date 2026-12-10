package com.java.spring_boot_practice.DTOs.responses;

import java.math.BigDecimal;

import com.java.spring_boot_practice.models.ProductType;

import lombok.Data;

@Data
public class ProductResponseDTO {
    // private String prodType;
    private String prodCode;
    private String productTypeName;
    private String prodName;
    private int stock;
    private BigDecimal price;
}
