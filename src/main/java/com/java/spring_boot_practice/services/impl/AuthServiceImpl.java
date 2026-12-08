package com.java.spring_boot_practice.services.impl;

import java.util.Date;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.JwtInfo;
import com.java.spring_boot_practice.DTOs.TokenPayload;
import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.LogoutRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.RefreshTokenDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.AuthReponseDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.exceptions.DuplicateResourceException;
import com.java.spring_boot_practice.exceptions.UnauthorizedException;
import com.java.spring_boot_practice.mappers.UserMapper;
import com.java.spring_boot_practice.models.RedisToken;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.RedisRepo;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.AuthServices;
import com.java.spring_boot_practice.services.JwtServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthServices {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtServices jwtServices;
    private final RedisRepo redisRepo;

    @Override
    public AuthReponseDTO login(AuthRequestDTO authRequestDTO) {
        String errorMessage = "Invalid username or password";
        User user = userRepo.findByUserName(authRequestDTO.getUserName().trim())
                .orElseThrow(() -> new UnauthorizedException(errorMessage));

        if (!passwordEncoder.matches(authRequestDTO.getUserPassword(), user.getUserPasswordHash())) {
            throw new UnauthorizedException(errorMessage);
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getUserStatus())) {
            throw new DisabledException("This account has been deactivated");
        }

        TokenPayload accessToken = jwtServices.generateToken(user, false);
        TokenPayload refreshToken = jwtServices.generateToken(user, true);
        long refreshTokenTtl = (refreshToken.getExpiredTime().getTime() - System.currentTimeMillis()) / 1000;
        redisRepo.save(RedisToken.builder().jwtId(refreshToken.getJwtId()).ttl(refreshTokenTtl).build());

        return AuthReponseDTO.builder()
                .accessToken(accessToken.getToken())
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public void logout(String accessToken, LogoutRequestDTO logoutRequestDTO) {
        JwtInfo refreshJwtInfo = jwtServices.parseAndVerifySignatureAllowExpired(
                logoutRequestDTO.getRefreshToken(), "REFRESH");
        redisRepo.deleteById(refreshJwtInfo.getJwtId());

        if (accessToken == null || accessToken.isBlank()) {
            return;
        }

        JwtInfo accessJwtInfo = jwtServices.parseAndVerifySignatureAllowExpired(accessToken, "ACCESS");
        Date expirationTime = accessJwtInfo.getExpiredTime();
        if (expirationTime != null && expirationTime.after(new Date())) {
            long ttl = (expirationTime.getTime() - System.currentTimeMillis()) / 1000;
            if (ttl > 0) {
                redisRepo.save(RedisToken.builder().jwtId(accessJwtInfo.getJwtId()).ttl(ttl).build());
            }
        }
    }

    @Override
    @Transactional
    public UserResponseDTO register(UserRequestDTO userRequestDTO) {
        String cleanUserName = userRequestDTO.getUserName().trim();
        String cleanEmail = userRequestDTO.getEmail().trim().toLowerCase();

        if (userRepo.findByUserName(cleanUserName).isPresent()) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (userRepo.findByEmail(cleanEmail).isPresent()) {
            throw new DuplicateResourceException("Email is already registered");
        }

        String encodedPassword = passwordEncoder.encode(userRequestDTO.getUserPassword());
        User registeredUser = userMapper.toUser(userRequestDTO);
        registeredUser.setUserName(cleanUserName);
        registeredUser.setEmail(cleanEmail);
        registeredUser.setUserPasswordHash(encodedPassword);
        registeredUser.setUserRole("CUSTOMER");

        userRepo.save(registeredUser);
        return userMapper.toUserResponseDto(registeredUser);
    }

    @Override
    public AuthReponseDTO refreshToken(RefreshTokenDTO refreshTokenDTO) {
        JwtInfo jwtInfo = jwtServices.parseAndVerifyRefreshToken(refreshTokenDTO.getRefreshToken());
        User user = userRepo.findByUserName(jwtInfo.getUserName())
                .orElseThrow(() -> new UnauthorizedException("Invalid token"));

        if (!"ACTIVE".equalsIgnoreCase(user.getUserStatus())) {
            throw new DisabledException("This account has been deactivated");
        }
        if (redisRepo.findById(jwtInfo.getJwtId()).isEmpty()) {
            throw new UnauthorizedException("Refresh token has been revoked");
        }

        TokenPayload newAccessToken = jwtServices.generateToken(user, false);
        return AuthReponseDTO.builder()
                .accessToken(newAccessToken.getToken())
                .refreshToken(refreshTokenDTO.getRefreshToken())
                .build();
    }
}