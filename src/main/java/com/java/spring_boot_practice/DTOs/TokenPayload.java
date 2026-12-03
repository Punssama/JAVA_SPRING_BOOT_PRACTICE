package com.java.spring_boot_practice.DTOs;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenPayload {
    private String token;
    private String jwtId;
    private Date expiredTime;

}
