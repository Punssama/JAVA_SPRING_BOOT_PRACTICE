package com.java.spring_boot_practice.DTOs.requests;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductRequestDTO {

    @NotBlank
    private String prodCode;
    private Long prodTypeId;
    @NotBlank
    private String prodName;
    @NotNull
    @Min(1)
    private int stock;
    @NotNull
    private BigDecimal price;
    private Boolean isActive = true;
}
