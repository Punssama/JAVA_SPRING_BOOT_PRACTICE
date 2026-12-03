package com.java.spring_boot_practice.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import com.java.spring_boot_practice.DTOs.requests.StaffRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.StaffResponseDTO;
import com.java.spring_boot_practice.models.Staff;

@Mapper(componentModel = "spring")
// @Component
public interface StaffMapper {

    StaffMapper INSTANCE = Mappers.getMapper(StaffMapper.class);

    @Mapping(source = "department.departmentName", target = "departmentName")
    @Mapping(source = "user.userId", target = "userId")
    StaffResponseDTO toStaffResponseDTO(Staff staff);

    @Mapping(source = "userId", target = "user.userId")
    @Mapping(target = "staffId", ignore = true)
    @Mapping(source = "departmentId", target = "department.departmentId")
    Staff toStaff(StaffRequestDTO staffDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "staffId", ignore = true)
    @Mapping(target = "staffCode", ignore = true)
    @Mapping(target = "user.userId", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    void updateStaffFromDto(StaffRequestDTO staffRequestDto, @MappingTarget Staff staff);

    // public StaffResponseDTO toStaffResponseDTO(Staff staff) {
    // return new StaffResponseDTO(staff.getStaffId(), staff.getStaffCode(),
    // staff.getStaffName(),
    // staff.getDepartment().getDepartmentName());
    // }

    // mapping thu cong
}
