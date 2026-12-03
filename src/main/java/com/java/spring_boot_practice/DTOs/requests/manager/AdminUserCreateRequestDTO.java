package com.java.spring_boot_practice.DTOs.requests.manager;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminUserCreateRequestDTO {
    @NotBlank
    private String fullName;
    @NotBlank
    private String userName;
    @NotBlank
    private String userPassword;
    @Email
    private String email;
    @NotBlank
    private String userRole;

}
