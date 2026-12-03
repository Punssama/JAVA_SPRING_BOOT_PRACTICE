package com.java.spring_boot_practice.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.requests.manager.AdminUserCreateRequestDTO;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.services.UserServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserServices userServices;

    @PostMapping()
    public ResponseEntity<User> createUser(@Valid @RequestBody AdminUserCreateRequestDTO adminUserCreateRequestDTO) {
        // TODO: process POST request
        User user = userServices.createUserForAdmin(adminUserCreateRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

}
