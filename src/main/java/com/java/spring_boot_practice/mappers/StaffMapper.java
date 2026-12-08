package com.java.spring_boot_practice.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.java.spring_boot_practice.DTOs.requests.StaffRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.StaffResponseDTO;
import com.java.spring_boot_practice.models.Staff;

@Mapper(componentModel = "spring")
public interface StaffMapper {

    @Mapping(source = "department.departmentName", target = "departmentName")
    @Mapping(source = "user.userId", target = "userId")
    StaffResponseDTO toStaffResponseDTO(Staff staff);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "staffId", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    Staff toStaff(StaffRequestDTO staffDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "staffId", ignore = true)
    @Mapping(target = "staffCode", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    void patchStaffFromDto(StaffRequestDTO staffRequestDto, @MappingTarget Staff staff);

    @Mapping(target = "staffId", ignore = true)
    @Mapping(target = "staffCode", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    void updateStaffFromDto(StaffRequestDTO staffRequestDto, @MappingTarget Staff staff);
}