package com.java.spring_boot_practice.DTOs.responses;

import lombok.Data;

@Data
public class StaffResponseDTO {
    private Long staffId;
    private Long userId;
    private String staffCode;
    private String departmentName;
    private String staffName;
    private Boolean isActive;
}