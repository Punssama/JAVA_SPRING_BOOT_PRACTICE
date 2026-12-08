package com.java.spring_boot_practice.services;

import java.util.List;

import com.java.spring_boot_practice.DTOs.requests.StaffRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.StaffResponseDTO;

public interface StaffServices {
    List<StaffResponseDTO> getAllStaffs();

    StaffResponseDTO getByStaffCode(String code);

    StaffResponseDTO createStaff(StaffRequestDTO staffRequestDto);

    void deleteStaff(String staffCode);

    void patchStaff(String staffCode, StaffRequestDTO staffRequestDto);

    void updateStaff(String staffCode, StaffRequestDTO staffRequestDto);

}
