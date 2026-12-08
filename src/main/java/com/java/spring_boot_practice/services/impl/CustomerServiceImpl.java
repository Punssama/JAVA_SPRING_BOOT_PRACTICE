package com.java.spring_boot_practice.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.CustomerRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.CustomerResponseDTO;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.CustomerMapper;
import com.java.spring_boot_practice.models.Customer;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.CustomerRepo;
import com.java.spring_boot_practice.repositories.UserRepo;
import com.java.spring_boot_practice.services.CustomerServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerServices {
    private final CustomerRepo customerRepo;
    private final UserRepo userRepo;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional
    public CustomerResponseDTO createCustomer(CustomerRequestDTO customerRequestDTO) {
        Customer customer = customerMapper.toCustomer(customerRequestDTO);
        if (customerRequestDTO.getUserId() != null) {
            User user = userRepo.findByUserId(customerRequestDTO.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User is not existed"));
            customer.setUser(user);
        }
        customerRepo.save(customer);
        return customerMapper.toCustomerResponseDTO(customer);
    }

    @Override
    public CustomerResponseDTO findCustomer(String customerCode) {
        Customer customer = customerRepo.findByCustomerCode(customerCode)
                .orElseThrow(() -> new ResourceNotFoundException("Customer is not existed"));
        return customerMapper.toCustomerResponseDTO(customer);
    }

    @Override
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepo.findAll().stream().map(customerMapper::toCustomerResponseDTO).toList();
    }

    @Override
    @Transactional
    public CustomerResponseDTO updateCustomers(String customerCode, CustomerRequestDTO customerRequestDTO) {
        Customer customer = customerRepo.findByCustomerCode(customerCode)
                .orElseThrow(() -> new ResourceNotFoundException("Customer is not existed"));
        Customer updatedCustomer = customerMapper.updateCustomerFromDTO(customerRequestDTO, customer);
        if (customerRequestDTO.getUserId() != null) {
            User user = userRepo.findByUserId(customerRequestDTO.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User is not existed"));
            updatedCustomer.setUser(user);
        }
        customerRepo.save(updatedCustomer);
        return customerMapper.toCustomerResponseDTO(updatedCustomer);
    }

    @Override
    @Transactional
    public CustomerResponseDTO patchCustomers(String customerCode, CustomerRequestDTO customerRequestDTO) {
        Customer customer = customerRepo.findByCustomerCode(customerCode)
                .orElseThrow(() -> new ResourceNotFoundException("Customer is not existed"));
        Customer patchedCustomer = customerMapper.patchCustomerFromDTO(customerRequestDTO, customer);
        if (customerRequestDTO.getUserId() != null) {
            User user = userRepo.findByUserId(customerRequestDTO.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User is not existed"));
            patchedCustomer.setUser(user);
        }
        customerRepo.save(patchedCustomer);
        return customerMapper.toCustomerResponseDTO(patchedCustomer);
    }

    @Override
    @Transactional
    public void deleteCustomer(String customerCode) {
        Customer deletedCustomer = customerRepo.findByCustomerCode(customerCode)
                .orElseThrow(() -> new ResourceNotFoundException("Customer is not existed"));
        deletedCustomer.setIsActive(false);
        customerRepo.save(deletedCustomer);
    }
}