package com.java.spring_boot_practice.DTOs.responses;

import lombok.Data;

@Data
public class CustomerResponseDTO {
    private String customerCode;
    private Long userId;
    private String customerName;
    private String customerAddress;

}
