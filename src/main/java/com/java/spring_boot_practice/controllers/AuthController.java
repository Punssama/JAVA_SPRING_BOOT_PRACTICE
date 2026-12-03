package com.java.spring_boot_practice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.services.AuthServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthServices authServices;

    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody AuthRequestDTO authRequestDTO) {
        UserResponseDTO logged = authServices.login(authRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(logged);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        // TODO: process POST request
        UserResponseDTO registered = authServices.register(userRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }

}
