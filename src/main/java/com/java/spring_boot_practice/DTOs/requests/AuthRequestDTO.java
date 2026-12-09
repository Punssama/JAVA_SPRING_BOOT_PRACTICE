package com.java.spring_boot_practice.DTOs.requests;

import com.java.spring_boot_practice.validators.StrongPassword;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthRequestDTO {
    @NotBlank
    private String userName;
    @NotBlank
    private String userPassword;

}
