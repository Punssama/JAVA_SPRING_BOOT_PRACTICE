package com.java.spring_boot_practice.DTOs.requests;

import lombok.Data;

@Data
public class LogoutRequestDTO {
    private String refreshToken;
}
