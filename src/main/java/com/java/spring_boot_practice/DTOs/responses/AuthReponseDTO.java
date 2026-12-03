package com.java.spring_boot_practice.DTOs.responses;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthReponseDTO {
    private String accessToken;
    private String refreshToken;

}
