package com.java.spring_boot_practice.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.java.spring_boot_practice.DTOs.requests.ProductRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.PageResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.ProductResponseDTO;
import com.java.spring_boot_practice.services.ProductServices;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/product")
public class ProductController {
    private final ProductServices productServices;

    @GetMapping()
    @PreAuthorize("hasAuthority('product:read')")
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        List<ProductResponseDTO> listProducts = productServices.getAllProducts();
        return ResponseEntity.status(HttpStatus.OK).body(listProducts);
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('product:create')")
    public ResponseEntity<ProductResponseDTO> createProduct(@Valid @RequestBody ProductRequestDTO productRequestDTO) {
        ProductResponseDTO createdProductResponse = productServices.createProduct(productRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProductResponse);
    }

    @PutMapping("/{code}")
    @PreAuthorize("hasAuthority('product:update')")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable String code,
            @Valid @RequestBody ProductRequestDTO productRequestDTO) {
        return ResponseEntity.ok(productServices.updateProduct(code, productRequestDTO));
    }

    @DeleteMapping("/{code}")
    @PreAuthorize("hasAuthority('product:delete')")
    public ResponseEntity<Void> deleteProduct(@PathVariable String code) {
        productServices.deleteProduct(code);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAuthority('product:read')")
    public ResponseEntity<PageResponseDTO<ProductResponseDTO>> getProductsPaged(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "prodId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String keyword) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(productServices.getProductPaged(page, size, sortBy, sortDir, keyword));
    }
}