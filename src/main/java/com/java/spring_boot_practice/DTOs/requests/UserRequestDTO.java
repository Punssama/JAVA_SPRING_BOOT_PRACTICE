package com.java.spring_boot_practice.DTOs.requests;

import com.java.spring_boot_practice.validators.StrongPassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequestDTO {
    @NotBlank
    private String fullName;
    @NotBlank
    private String userName;
    @NotBlank
    @StrongPassword
    private String userPassword;
    @NotBlank
    @Email
    private String email;

}
