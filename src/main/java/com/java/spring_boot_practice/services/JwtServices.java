package com.java.spring_boot_practice.services;

import java.text.ParseException;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.JwtInfo;
import com.java.spring_boot_practice.DTOs.TokenPayload;
import com.java.spring_boot_practice.exceptions.UnauthorizedException;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.RedisRepo;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtServices {
    private final RedisRepo redisRepo;

    @Value("${jwt.secret-key}")
    private String secretKey;

    public TokenPayload generateToken(User user, Boolean isRefresh) {
        Date issueTime = new Date();
        long durationSeconds = Boolean.TRUE.equals(isRefresh) ? Duration.ofMinutes(10).toSeconds()
                : Duration.ofMinutes(5).toSeconds();
        Date expiredTime = Date.from(issueTime.toInstant().plusSeconds(durationSeconds));
        String jwtId = (Boolean.TRUE.equals(isRefresh) ? "rt:" : "at:") + UUID.randomUUID();

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder().subject(user.getUserName()).jwtID(jwtId)
                .issueTime(issueTime).expirationTime(expiredTime)
                .claim("type", Boolean.TRUE.equals(isRefresh) ? "REFRESH" : "ACCESS")
                .claim("role", user.getUserRole().toUpperCase()).build();

        JWSObject jwsObject = new JWSObject(new JWSHeader(JWSAlgorithm.HS512),
                new Payload(jwtClaimsSet.toJSONObject()));
        try {
            jwsObject.sign(new MACSigner(secretKey));
        } catch (JOSEException e) {
            throw new RuntimeException("Failed to sign JWT", e);
        }

        return TokenPayload.builder().token(jwsObject.serialize()).expiredTime(expiredTime).jwtId(jwtId).build();
    }

    public boolean verifyAccessToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!signedJWT.verify(new MACVerifier(secretKey))) {
                return false;
            }
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            Date expirationTime = claims.getExpirationTime();
            String jwtId = claims.getJWTID();
            String jwtType = claims.getClaimAsString("type");

            if (!"ACCESS".equals(jwtType) || expirationTime == null || expirationTime.before(new Date())
                    || jwtId == null) {
                return false;
            }
            return redisRepo.findById(jwtId).isEmpty();
        } catch (ParseException | JOSEException e) {
            return false;
        }
    }

    public JwtInfo parseAndVerifySignatureAllowExpired(String token, String expectedType) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!signedJWT.verify(new MACVerifier(secretKey))) {
                throw new UnauthorizedException("Invalid token signature");
            }
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            String jwtType = claims.getClaimAsString("type");
            if (!expectedType.equals(jwtType)) {
                throw new UnauthorizedException("Invalid token type");
            }
            return JwtInfo.builder().jwtId(claims.getJWTID()).type(jwtType).userName(claims.getSubject())
                    .issueTime(claims.getIssueTime()).expiredTime(claims.getExpirationTime()).build();
        } catch (ParseException | JOSEException e) {
            throw new UnauthorizedException("Malformed token");
        }
    }

    public JwtInfo parseAndVerifyRefreshToken(String token) {
        JwtInfo jwtInfo = parseAndVerifySignatureAllowExpired(token, "REFRESH");
        if (jwtInfo.getExpiredTime() == null || jwtInfo.getExpiredTime().before(new Date())) {
            throw new UnauthorizedException("Refresh token expired");
        }
        return jwtInfo;
    }
}