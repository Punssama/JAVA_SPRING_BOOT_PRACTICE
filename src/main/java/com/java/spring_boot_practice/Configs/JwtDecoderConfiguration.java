package com.java.spring_boot_practice.Configs;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import com.java.spring_boot_practice.services.JwtServices;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtDecoderConfiguration implements JwtDecoder {

    private final JwtServices jwtServices;
    private NimbusJwtDecoder nimbusJwtDecoder;

    @Value("${jwt.secret-key}")
    private String secretKey;

    @PostConstruct
    public void init() {
        SecretKey secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HS512");
        this.nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        if (!jwtServices.verifyAccessToken(token)) {
            throw new JwtException("Invalid or expired token");
        }
        return nimbusJwtDecoder.decode(token);
    }
}