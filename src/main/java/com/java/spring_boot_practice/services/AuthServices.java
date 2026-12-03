
package com.java.spring_boot_practice.services;

import com.java.spring_boot_practice.DTOs.requests.AuthRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;

public interface AuthServices {

    UserResponseDTO login(AuthRequestDTO authRequestDTO);

    UserResponseDTO register(UserRequestDTO userRequestDTO);

}
