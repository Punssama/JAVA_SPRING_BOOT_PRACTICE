package com.java.spring_boot_practice.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.java.spring_boot_practice.DTOs.requests.ProductRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.ProductResponseDTO;
import com.java.spring_boot_practice.models.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(source = "prodTypeId", target = "productType.prodTypeId")
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "prodId", ignore = true)
    Product toProduct(ProductRequestDTO productRequestDTO);

    // @Mapping(source = "productType.prodType", target = "productType")
    @Mapping(source = "prodCode", target = "prodCode")
    @Mapping(source = "productType.prodType", target = "productTypeName")
    ProductResponseDTO toProductResponseDTO(Product product);

}
