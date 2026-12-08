package com.java.spring_boot_practice.DTOs.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerRequestDTO {
    @NotBlank
    private String customerCode;
    @NotNull
    private Long userId;
    @NotBlank
    private String customerName;
    @NotBlank
    private String customerAddress;
}
