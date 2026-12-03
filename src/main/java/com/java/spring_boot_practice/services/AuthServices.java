
package com.java.spring_boot_practice.services;

import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.LogoutRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.RefreshTokenDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.AuthReponseDTO;

public interface AuthServices {

    AuthReponseDTO login(AuthRequestDTO authRequestDTO);

    UserResponseDTO register(UserRequestDTO userRequestDTO);

    void logout(String accessToken, LogoutRequestDTO logoutRequestDTO);

    AuthReponseDTO refreshToken(RefreshTokenDTO refreshTokenDTO);
}
