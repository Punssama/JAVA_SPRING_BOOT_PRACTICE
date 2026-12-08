package com.java.spring_boot_practice.services.impl;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.java.spring_boot_practice.DTOs.requests.ProductRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.PageResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.ProductResponseDTO;
import com.java.spring_boot_practice.exceptions.DuplicateResourceException;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.ProductMapper;
import com.java.spring_boot_practice.models.Product;
import com.java.spring_boot_practice.models.ProductType;
import com.java.spring_boot_practice.repositories.ProductRepo;
import com.java.spring_boot_practice.repositories.ProductTypeRepo;
import com.java.spring_boot_practice.services.ProductServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductServices {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("prodId", "prodCode", "prodName", "price", "stock");

    private final ProductRepo productRepo;
    private final ProductTypeRepo productTypeRepo;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public void deleteProduct(String productCode) {
        Product product = productRepo.findByProductCodeWithLock(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product is not existed"));
        product.setIsActive(false);
        productRepo.save(product);
    }

    @Override
    public List<ProductResponseDTO> getAllProducts() {
        return productRepo.findAll().stream().map(productMapper::toProductResponseDTO).toList();
    }

    @Override
    @Transactional
    public ProductResponseDTO updateProduct(String productCode, ProductRequestDTO productRequestDTO) {
        Product updatedProduct = productRepo.findByProductCodeWithLock(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product is not existed"));

        updatedProduct.setProdName(productRequestDTO.getProdName());
        updatedProduct.setStock(productRequestDTO.getStock());
        updatedProduct.setPrice(productRequestDTO.getPrice());
        if (productRequestDTO.getIsActive() != null) {
            updatedProduct.setIsActive(productRequestDTO.getIsActive());
        }
        if (productRequestDTO.getProdTypeId() != null) {
            ProductType productType = productTypeRepo.findById(productRequestDTO.getProdTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product type is not existed"));
            updatedProduct.setProductType(productType);
        }

        productRepo.save(updatedProduct);
        return productMapper.toProductResponseDTO(updatedProduct);
    }

    @Override
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
        if (productRepo.existsByProdCode(productRequestDTO.getProdCode())) {
            throw new DuplicateResourceException("Product code already exists: " + productRequestDTO.getProdCode());
        }

        Product createdProduct = productMapper.toProduct(productRequestDTO);
        if (productRequestDTO.getProdTypeId() != null) {
            ProductType productType = productTypeRepo.findById(productRequestDTO.getProdTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product type is not existed"));
            createdProduct.setProductType(productType);
        } else {
            createdProduct.setProductType(null);
        }

        productRepo.save(createdProduct);
        return productMapper.toProductResponseDTO(createdProduct);
    }

    @Override
    public PageResponseDTO<ProductResponseDTO> getProductPaged(int page, int size, String sortBy, String sortDir,
            String keyword) {
        int pageIndex = Math.max(page - 1, 0);
        int pageSize = Math.min(Math.max(size, 1), 100);

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new GeneralException("Sap xep khong hop le: " + sortBy);
        }
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(direction, sortBy));

        Page<Product> productPage = (keyword != null && !keyword.isBlank())
                ? productRepo.findByIsActiveTrueAndProdNameContainingIgnoreCase(keyword.trim(), pageable)
                : productRepo.findByIsActiveTrue(pageable);

        List<ProductResponseDTO> items = productPage.getContent().stream()
                .map(productMapper::toProductResponseDTO)
                .toList();

        return PageResponseDTO.<ProductResponseDTO>builder()
                .items(items)
                .page(productPage.getNumber() + 1)
                .size(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .hasNext(productPage.hasNext())
                .hasPrevious(productPage.hasPrevious())
                .build();
    }
}