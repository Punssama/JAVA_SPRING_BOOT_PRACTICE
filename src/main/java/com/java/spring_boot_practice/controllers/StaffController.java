package com.java.spring_boot_practice.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.requests.StaffRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.StaffResponseDTO;
import com.java.spring_boot_practice.services.StaffServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffController {
    private final StaffServices staffService;

    @GetMapping()
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<StaffResponseDTO>> getAllStaffs() {
        List<StaffResponseDTO> staffs = staffService.getAllStaffs();
        return ResponseEntity.ok(staffs);
    }

    @GetMapping("/{code}")
    @PreAuthorize("hasAuthority('staff:read')")
    public ResponseEntity<StaffResponseDTO> getByStaffCode(@PathVariable String code) {
        StaffResponseDTO staff = staffService.getByStaffCode(code);
        return ResponseEntity.ok(staff);
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('staff:create')")
    public ResponseEntity<StaffResponseDTO> createStaff(@Valid @RequestBody StaffRequestDTO request) {
        StaffResponseDTO createdStaff = staffService.createStaff(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdStaff);
    }

    @PatchMapping("/{code}")
    @PreAuthorize("hasAuthority('staff:update')")
    public ResponseEntity<?> patchStaff(@PathVariable String code, @RequestBody StaffRequestDTO request) {
        staffService.patchStaff(code, request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{code}")
    @PreAuthorize("hasAuthority('staff:update')")
    public ResponseEntity<?> updateStaff(@PathVariable String code, @RequestBody StaffRequestDTO request) {
        staffService.updateStaff(code, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{code}")
    @PreAuthorize("hasAuthority('staff:delete')")
    public ResponseEntity<?> deleteStaff(@PathVariable String code) {
        staffService.deleteStaff(code);
        return ResponseEntity.noContent().build();
    }

}
