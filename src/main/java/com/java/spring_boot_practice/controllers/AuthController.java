package com.java.spring_boot_practice.controllers;

import com.java.spring_boot_practice.services.JwtServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.JwtInfo;
import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.LogoutRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.RefreshTokenDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.AuthReponseDTO;
import com.java.spring_boot_practice.services.AuthServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthServices authServices;

    @PostMapping("/login")
    public ResponseEntity<AuthReponseDTO> login(@Valid @RequestBody AuthRequestDTO authRequestDTO) {
        AuthReponseDTO logged = authServices.login(authRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(logged);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        // TODO: process POST request
        UserResponseDTO registered = authServices.register(userRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody LogoutRequestDTO logoutRequestDTO) {
        // TODO: process POST request
        authHeader = authHeader.replace("Bearer", "").trim();
        authServices.logout(authHeader, logoutRequestDTO);
        // log.info("token:{}", authHeader);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthReponseDTO> refreshToken(@Valid @RequestBody RefreshTokenDTO refreshTokenDTO) {
        // TODO: process POST request
        return ResponseEntity.status(HttpStatus.OK).body(authServices.refreshToken(refreshTokenDTO));

    }

}
