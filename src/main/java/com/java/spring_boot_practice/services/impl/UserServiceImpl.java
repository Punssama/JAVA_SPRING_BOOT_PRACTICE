package com.java.spring_boot_practice.services.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.manager.AdminUserCreateRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.Enums.Role;
import com.java.spring_boot_practice.exceptions.DuplicateResourceException;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.UserMapper;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.UserServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserServices {
    private final UserRepo userRepo;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponseDTO createUser(UserRequestDTO userRequestDto) {
        String cleanUserName = userRequestDto.getUserName().trim();
        String cleanEmail = userRequestDto.getEmail().trim().toLowerCase();

        if (userRepo.findByUserName(cleanUserName).isPresent()) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (userRepo.findByEmail(cleanEmail).isPresent()) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User createdUser = userMapper.toUser(userRequestDto);
        createdUser.setUserName(cleanUserName);
        createdUser.setEmail(cleanEmail);
        createdUser.setUserPasswordHash(passwordEncoder.encode(userRequestDto.getUserPassword()));
        createdUser.setUserRole("CUSTOMER");
        userRepo.save(createdUser);
        return userMapper.toUserResponseDto(createdUser);
    }

    @Override
    @Transactional
    public UserResponseDTO createUserForAdmin(AdminUserCreateRequestDTO adminUserCreateRequestDTO) {
        String cleanUserName = adminUserCreateRequestDTO.getUserName().trim();
        String cleanEmail = adminUserCreateRequestDTO.getEmail().trim().toLowerCase();
        String roleName = adminUserCreateRequestDTO.getUserRole().trim().toUpperCase();

        try {
            Role.valueOf(roleName);
        } catch (IllegalArgumentException e) {
            throw new GeneralException("Invalid role: " + roleName);
        }

        if (userRepo.findByUserName(cleanUserName).isPresent()) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (userRepo.findByEmail(cleanEmail).isPresent()) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User createdUser = userMapper.toUserForAdmin(adminUserCreateRequestDTO);
        createdUser.setUserName(cleanUserName);
        createdUser.setEmail(cleanEmail);
        createdUser.setUserPasswordHash(passwordEncoder.encode(adminUserCreateRequestDTO.getUserPassword()));
        createdUser.setUserRole(roleName);
        userRepo.save(createdUser);
        return userMapper.toUserResponseDto(createdUser);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepo.findAll().stream().map(userMapper::toUserResponseDto).toList();
    }

    @Override
    public void deleteUserByUsername(String name) {
        User deletedUser = userRepo.findByUserName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot find User with username" + name));
        deletedUser.setUserStatus("DELETED");
        userRepo.save(deletedUser);
    }
}