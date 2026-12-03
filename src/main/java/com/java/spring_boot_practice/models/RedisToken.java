package com.java.spring_boot_practice.models;

import java.util.concurrent.TimeUnit;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.index.Indexed;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@RedisHash("jwt_token")
@Builder
public class RedisToken {
    @Id
    private String jwtId;
    // @Indexed
    // private String userCode;
    @TimeToLive(unit = TimeUnit.SECONDS)
    private Long ttl;
}
