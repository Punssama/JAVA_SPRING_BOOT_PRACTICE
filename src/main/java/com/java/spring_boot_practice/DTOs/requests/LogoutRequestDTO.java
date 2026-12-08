package com.java.spring_boot_practice.DTOs.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LogoutRequestDTO {
    @NotBlank(message = "Refresh token must not be blank")
    private String refreshToken;
}