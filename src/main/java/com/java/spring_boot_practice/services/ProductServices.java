package com.java.spring_boot_practice.services;

import java.util.List;

import com.java.spring_boot_practice.DTOs.requests.ProductRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.PageResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.ProductResponseDTO;

public interface ProductServices {
    List<ProductResponseDTO> getAllProducts();

    ProductResponseDTO updateProduct(String productCode, ProductRequestDTO productRequestDTO);

    void deleteProduct(String productCode);

    ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO);

    PageResponseDTO<ProductResponseDTO> getProductPaged(int page, int size, String sortBy, String sortDir,
            String keyword);
}