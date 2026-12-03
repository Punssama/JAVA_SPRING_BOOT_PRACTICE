package com.java.spring_boot_practice.DTOs.requests;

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
    private String userPassword;
    @Email
    private String email;

}
