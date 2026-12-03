package com.java.spring_boot_practice.services.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.exceptions.DuplicateResourceException;
import com.java.spring_boot_practice.exceptions.UnauthorizedException;
import com.java.spring_boot_practice.mappers.UserMapper;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.AuthServices;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthServices {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserResponseDTO login(AuthRequestDTO authRequestDTO) {
        String errorMessage = "Invalid username or password";
        UserResponseDTO userResponseDTO = null;
        User user = userRepo.findByUserName(authRequestDTO.getUserName().trim())
                .orElseThrow(() -> new UnauthorizedException(errorMessage));
        if (!"ACTIVE".equalsIgnoreCase(user.getUserStatus())
                && passwordEncoder.matches(authRequestDTO.getUserPassword(), user.getUserPasswordHash())) {
            userResponseDTO = userMapper.toUserResponseDto(user);
        } else {
            throw new UnauthorizedException(errorMessage);
        }
        return userResponseDTO;
    }

    @Override
    public UserResponseDTO register(UserRequestDTO userRequestDTO) {
        String getCleanUserName = userRequestDTO.getUserName().trim();
        String getCleanEmail = userRequestDTO.getEmail().trim().toLowerCase();

        if (userRepo.findByUserName(getCleanUserName).isPresent()) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (userRepo.findByEmail(getCleanEmail).isPresent()) {
            throw new DuplicateResourceException("Email is already regitered");
        }
        String encodedPassword = passwordEncoder.encode(userRequestDTO.getUserPassword());
        User registerdUser = userMapper.toUser(userRequestDTO);
        registerdUser.setUserName(getCleanUserName);
        registerdUser.setEmail(getCleanEmail);
        registerdUser.setUserPasswordHash(encodedPassword);
        registerdUser.setUserRole("CUSTOMER");

        userRepo.save(registerdUser);
        return userMapper.toUserResponseDto(registerdUser);
    }

}
