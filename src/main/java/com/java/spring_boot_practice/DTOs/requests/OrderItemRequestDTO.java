package com.java.spring_boot_practice.DTOs.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderItemRequestDTO {
    @NotNull
    private Long productId;
    @NotNull
    @Min(1)
    private Integer quantity;

}
