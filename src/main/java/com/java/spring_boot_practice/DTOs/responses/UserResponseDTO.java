package com.java.spring_boot_practice.DTOs.responses;

import java.time.Instant;
import lombok.Data;

@Data
public class UserResponseDTO {

    private String userName;
    private String fullName;
    private String userRole;
    private String userStatus;
    private Instant createdAt;
}
