package com.java.spring_boot_practice.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.StaffRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.StaffResponseDTO;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.StaffMapper;
import com.java.spring_boot_practice.models.Department;
import com.java.spring_boot_practice.models.Staff;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.DepartmentRepo;
import com.java.spring_boot_practice.repositories.StaffRepo;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.StaffServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StaffServiceImpl implements StaffServices {
    private final UserRepo userRepo;
    private final DepartmentRepo departmentRepo;
    private final StaffRepo staffRepo;
    private final StaffMapper staffMapper;

    @Override
    public List<StaffResponseDTO> getAllStaffs() {
        return staffRepo.findAll().stream().map(staffMapper::toStaffResponseDTO).toList();
    }

    @Override
    public StaffResponseDTO getByStaffCode(String code) {
        Staff staff = staffRepo.findByStaffCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nhan vien " + code));
        if (!Boolean.TRUE.equals(staff.getIsActive())) {
            throw new ResourceNotFoundException("Staff not found");
        }
        return staffMapper.toStaffResponseDTO(staff);
    }

    @Override
    @Transactional
    public StaffResponseDTO createStaff(StaffRequestDTO staffRequestDto) {
        User user = userRepo.findById(staffRequestDto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
        Department department = departmentRepo.findByDepartmentId(staffRequestDto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Khong tim thay phong ban " + staffRequestDto.getDepartmentId()));

        Staff staffRequest = staffMapper.toStaff(staffRequestDto);
        staffRequest.setDepartment(department);
        staffRequest.setUser(user);
        Staff savedStaff = staffRepo.save(staffRequest);
        return staffMapper.toStaffResponseDTO(savedStaff);
    }

    @Override
    @Transactional
    public void patchStaff(String staffCode, StaffRequestDTO staffRequestDto) {
        Staff patchedStaff = staffRepo.findByStaffCode(staffCode)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nhan vien: " + staffCode));

        staffMapper.patchStaffFromDto(staffRequestDto, patchedStaff);

        if (staffRequestDto.getDepartmentId() != null) {
            Department department = departmentRepo.findByDepartmentId(staffRequestDto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Khong tim thay phong ban " + staffRequestDto.getDepartmentId()));
            patchedStaff.setDepartment(department);
        }
        if (staffRequestDto.getUserId() != null) {
            User user = userRepo.findById(staffRequestDto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
            patchedStaff.setUser(user);
        }
        staffRepo.save(patchedStaff);
    }

    @Override
    @Transactional
    public void updateStaff(String staffCode, StaffRequestDTO staffRequestDto) {
        Staff updatedStaff = staffRepo.findByStaffCode(staffCode)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nhan vien: " + staffCode));

        staffMapper.updateStaffFromDto(staffRequestDto, updatedStaff);

        if (staffRequestDto.getDepartmentId() != null) {
            Department department = departmentRepo.findByDepartmentId(staffRequestDto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Khong tim thay phong ban " + staffRequestDto.getDepartmentId()));
            updatedStaff.setDepartment(department);
        }
        if (staffRequestDto.getUserId() != null) {
            User user = userRepo.findById(staffRequestDto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User Not Found!"));
            updatedStaff.setUser(user);
        }
        staffRepo.save(updatedStaff);
    }

    @Override
    @Transactional
    public void deleteStaff(String staffCode) {
        Staff removedStaff = staffRepo.findByStaffCode(staffCode)
                .orElseThrow(() -> new ResourceNotFoundException("Khong tim thay nhan vien: " + staffCode));
        removedStaff.setIsActive(false);
        staffRepo.save(removedStaff);
    }
}