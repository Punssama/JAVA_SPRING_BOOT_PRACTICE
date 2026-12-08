package com.java.spring_boot_practice.services;

import java.util.List;

import com.java.spring_boot_practice.DTOs.requests.CustomerRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.CustomerResponseDTO;

public interface CustomerServices {
    CustomerResponseDTO createCustomer(CustomerRequestDTO customerRequestDTO);

    List<CustomerResponseDTO> getAllCustomers();

    CustomerResponseDTO updateCustomers(String customerCode, CustomerRequestDTO customerRequestDTO);

    CustomerResponseDTO findCustomer(String customerCode);

    CustomerResponseDTO patchCustomers(String customerCode, CustomerRequestDTO customerRequestDTO);

    void deleteCustomer(String customerCode);

}