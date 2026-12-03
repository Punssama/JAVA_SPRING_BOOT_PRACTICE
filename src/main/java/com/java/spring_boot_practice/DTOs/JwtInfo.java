package com.java.spring_boot_practice.DTOs;

import java.io.Serializable;
import java.util.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JwtInfo implements Serializable {
    private String jwtId;
    private String type;
    private String userName;
    private Date issueTime;
    private Date expiredTime;

}
