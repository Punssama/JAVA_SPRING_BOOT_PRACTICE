package com.java.spring_boot_practice.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.java.spring_boot_practice.DTOs.requests.UserRequestDTO;
import com.java.spring_boot_practice.DTOs.requests.manager.AdminUserCreateRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.UserResponseDTO;
import com.java.spring_boot_practice.models.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDTO toUserResponseDto(User user);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "userStatus", ignore = true)
    @Mapping(target = "userPasswordHash", ignore = true)
    @Mapping(target = "userCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "userRole", ignore = true)
    User toUser(UserRequestDTO userRequestDto);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "userPasswordHash", ignore = true)
    @Mapping(target = "userCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "userRole", ignore = true)
    @Mapping(target = "userStatus", ignore = true)
    User toUserForAdmin(AdminUserCreateRequestDTO adminUserCreateRequestDTO);

}
