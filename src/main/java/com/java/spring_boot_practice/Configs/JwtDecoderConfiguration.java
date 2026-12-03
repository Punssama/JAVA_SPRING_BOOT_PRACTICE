package com.java.spring_boot_practice.Configs;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import com.java.spring_boot_practice.services.JwtServices;
import java.util.Objects;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtDecoderConfiguration implements JwtDecoder {

    private final JwtServices jwtServices;
    private NimbusJwtDecoder nimbusJwtDecoder = null;
    @Value("${jwt.secret-key}")
    private String secretKey;

    @Override
    public Jwt decode(String token) throws JwtException {
        // TODO Auto-generated method stub
        log.info("Decoding JWT Token");
        if (!jwtServices.verifyAccessToken(token)) {
            throw new JwtException("Invalid or expired token");
        }
        if (Objects.isNull(nimbusJwtDecoder)) { //
            SecretKey secretKeySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HS512");
            nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec).macAlgorithm(MacAlgorithm.HS512).build();
        }

        return nimbusJwtDecoder.decode(token);
    }

}
