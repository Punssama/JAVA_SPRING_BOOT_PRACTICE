package com.java.spring_boot_practice.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.requests.CustomerRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.CustomerResponseDTO;
import com.java.spring_boot_practice.services.CustomerServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/customer")
public class CustomerController {
    private final CustomerServices customerServices;

    @GetMapping()
    @PreAuthorize("hasAuthority('customer:read')")
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {
        List<CustomerResponseDTO> listCustomers = customerServices.getAllCustomers();
        return ResponseEntity.status(HttpStatus.OK).body(listCustomers);
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('customer:create')")
    public ResponseEntity<CustomerResponseDTO> createCustomer(
            @Valid @RequestBody CustomerRequestDTO customerRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerServices.createCustomer(customerRequestDTO));
    }

    @DeleteMapping("/{customerCode}")
    @PreAuthorize("hasAuthority('customer:delete')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable String customerCode) {
        customerServices.deleteCustomer(customerCode);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping("/{customerCode}")
    @PreAuthorize("hasAuthority('customer:update')")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable String customerCode,
            @Valid @RequestBody CustomerRequestDTO customerRequestDTO) {
        CustomerResponseDTO customerResponseDTO = customerServices.updateCustomers(customerCode, customerRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(customerResponseDTO);
    }

    @PatchMapping("/{customerCode}")
    @PreAuthorize("hasAuthority('customer:update')")
    public ResponseEntity<CustomerResponseDTO> patchCustomer(
            @PathVariable String customerCode,
            @RequestBody CustomerRequestDTO customerRequestDTO) {
        CustomerResponseDTO customerResponseDTO = customerServices.patchCustomers(customerCode, customerRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body(customerResponseDTO);
    }
}