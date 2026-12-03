package com.java.spring_boot_practice.services;

import java.text.ParseException;
import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.JwtInfo;
import com.java.spring_boot_practice.DTOs.TokenPayload;
import com.java.spring_boot_practice.models.RedisToken;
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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtException;

@Service
@RequiredArgsConstructor
public class JwtServices {
    private final RedisRepo redisRepo;
    @Value("${jwt.secret-key}")
    private String secretKey;

    public TokenPayload generateToken(User user, Boolean isRefresh) {
        Date issueTime = new Date();
        Date expiredTime;
        String jwtId;
        JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);

        if (isRefresh) {
            Long refreshDuration = Duration.ofDays(7).toSeconds();
            Date refreshExpiredTime = Date.from(issueTime.toInstant().plusSeconds(refreshDuration));
            jwtId = "tl:" + UUID.randomUUID().toString();

            expiredTime = refreshExpiredTime;
        } else {
            Long accessDuration = Duration.ofMinutes(5).toSeconds();
            Date accessExpiredTime = Date.from(issueTime.toInstant().plusSeconds(accessDuration));
            jwtId = "bl:" + UUID.randomUUID().toString();

            expiredTime = accessExpiredTime;
        }

        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder().subject(user.getUserName().toString()).jwtID(jwtId)
                .issueTime(issueTime).expirationTime(expiredTime).claim("type", isRefresh ? "REFRESH" : "ACCESS")
                .claim("role", user.getUserRole().toUpperCase()).build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jwsObject = new JWSObject(jwsHeader, payload);
        try {
            jwsObject.sign(new MACSigner(secretKey));
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
        return TokenPayload.builder().token(jwsObject.serialize()).expiredTime(expiredTime).jwtId(jwtId).build();
    }

    public boolean verifyAccessToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            Date expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime();
            String signedJWTId = signedJWT.getJWTClaimsSet().getJWTID();
            String jwtType = signedJWT.getJWTClaimsSet().getClaimAsString("type");
            Optional<RedisToken> redisToken = redisRepo.findById(signedJWTId);

            // Kiểm tra xem access tokne đã hết hạn chưa hoặc đã tồn tại trong black list
            // chưa hay có phải Refresh Token không
            if ("REFRESH".equals(jwtType) || expirationTime.before(new Date()) || redisToken.isPresent()) {
                return false;
            }
            return signedJWT.verify(new MACVerifier(secretKey));

        } catch (ParseException | JOSEException e) {
            throw new RuntimeException(e);
        }
    }

    public JwtInfo parseToken(String token) throws ParseException {
        SignedJWT signedJWT = SignedJWT.parse(token);
        String jwtId = signedJWT.getJWTClaimsSet().getJWTID();
        String jwtType = signedJWT.getJWTClaimsSet().getClaimAsString("type");
        Date issueTime = signedJWT.getJWTClaimsSet().getIssueTime();
        Date expiredTime = signedJWT.getJWTClaimsSet().getExpirationTime();

        return JwtInfo.builder().jwtId(jwtId).type(jwtType).issueTime(issueTime).expiredTime(expiredTime).build();
    }

    public JwtInfo parseAndVerifyToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            String jwtId = signedJWT.getJWTClaimsSet().getJWTID();
            String userName = signedJWT.getJWTClaimsSet().getSubject();
            Date issueTime = signedJWT.getJWTClaimsSet().getIssueTime();
            Date expiredTime = signedJWT.getJWTClaimsSet().getExpirationTime();
            String jwtType = signedJWT.getJWTClaimsSet().getClaimAsString("type");

            if (expiredTime.before(new Date()) || !signedJWT.verify(new MACVerifier(secretKey))) {
                throw new JwtException("Invalid or expired token");
            }
            if ("ACCESS".equals(jwtType)) {
                throw new JwtException("Invalid token");
            }
            return JwtInfo.builder().type(jwtType).jwtId(jwtId).userName(userName).expiredTime(expiredTime)
                    .issueTime(issueTime).build();
        } catch (JOSEException | ParseException e) {
            // TODO: handle exception
            throw new RuntimeException(e);
        }

    }
}
