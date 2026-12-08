package com.java.spring_boot_practice.mappers;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.java.spring_boot_practice.DTOs.requests.CustomerRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.CustomerResponseDTO;
import com.java.spring_boot_practice.models.Customer;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    @Mapping(source = "user.userId", target = "userId")
    CustomerResponseDTO toCustomerResponseDTO(Customer customer);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "customerId", ignore = true)
    Customer toCustomer(CustomerRequestDTO customerRequestDTO);

    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    Customer updateCustomerFromDTO(CustomerRequestDTO customerRequestDTO, @MappingTarget Customer customer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    Customer patchCustomerFromDTO(CustomerRequestDTO customerRequestDTO, @MappingTarget Customer customer);
}