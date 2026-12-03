package com.java.spring_boot_practice.services.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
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
        User createdUser = userMapper.toUser(userRequestDto);
        createdUser.setEmail(userRequestDto.getEmail().trim().toLowerCase());
        String hashedPassword = passwordEncoder.encode(userRequestDto.getUserPassword());
        createdUser.setUserPasswordHash(hashedPassword);
        userRepo.save(createdUser);
        return userMapper.toUserResponseDto(createdUser);
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {
        List<UserResponseDTO> listUserDTO = userRepo.findAll().stream().map(userMapper::toUserResponseDto).toList();
        return listUserDTO;
    }

}
