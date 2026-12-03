package com.java.spring_boot_practice.DTOs.requests;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StaffRequestDTO implements Serializable {
    @NotBlank(message = "Staff code must not be blank")
    @Size(max = 25, message = "Staff code must not exceed 25 characters")
    private String staffCode;
    @NotBlank(message = "Staff name must not be blank")
    @Size(max = 250, message = "Staff name must not exceed 25 characters")
    private String staffName;
    @NotNull
    private Long departmentId;
    @NotNull
    private Long userId;
    @Positive(message = "Manager id must be posivitve")
    private Long managerId;
    private Boolean isActive;
}
