package com.java.spring_boot_practice.services;

import java.util.List;

import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.manager.AdminUserCreateRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;

public interface UserServices {
    UserResponseDTO createUser(UserRequestDTO userRequestDto);

    UserResponseDTO createUserForAdmin(AdminUserCreateRequestDTO adminUserCreateRequestDTO);

    List<UserResponseDTO> getAllUsers();

    void deleteUserByUsername(String name);
}