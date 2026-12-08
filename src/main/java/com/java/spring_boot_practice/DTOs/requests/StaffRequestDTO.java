package com.java.spring_boot_practice.DTOs.requests;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StaffRequestDTO implements Serializable {
    @NotBlank(message = "Staff code must not be blank")
    private String staffCode;
    @NotBlank(message = "Staff name must not be blank")
    private String staffName;
    @NotNull
    private Long departmentId;
    @NotNull
    private Long userId;
    private Long managerId;
}
