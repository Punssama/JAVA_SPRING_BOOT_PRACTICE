package com.java.spring_boot_practice.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.java.spring_boot_practice.DTOs.responses.PageResponseDTO;
import com.java.spring_boot_practice.DTOs.responses.ProductResponseDTO;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.ProductMapper;
import com.java.spring_boot_practice.models.Product;
import com.java.spring_boot_practice.repositories.ProductRepo;
import com.java.spring_boot_practice.repositories.ProductTypeRepo;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepo productRepo;
    @Mock
    private ProductTypeRepo productTypeRepo;
    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void getProductPaged_ReturnsOneBasedPageMetadata() {
        Product p = new Product();
        p.setProdId(1L);
        p.setProdCode("P01");
        p.setProdName("Laptop Dell XPS 13");
        p.setPrice(BigDecimal.valueOf(28_000_000));

        ProductResponseDTO dto = new ProductResponseDTO();
        dto.setProdCode("P01");
        dto.setProdName("Laptop Dell XPS 13");

        Page<Product> pageResult = new PageImpl<>(List.of(p), PageRequest.of(0, 10), 25);
        when(productRepo.findByIsActiveTrue(any(Pageable.class))).thenReturn(pageResult);
        when(productMapper.toProductResponseDTO(p)).thenReturn(dto);

        PageResponseDTO<ProductResponseDTO> res = productService.getProductPaged(1, 10, "price", "desc", null);

        assertThat(res.getPage()).isEqualTo(1);
        assertThat(res.getSize()).isEqualTo(10);
        assertThat(res.getTotalElements()).isEqualTo(25);
        assertThat(res.getTotalPages()).isEqualTo(3);
        assertThat(res.getHasNext()).isTrue();
        assertThat(res.getHasPrevious()).isFalse();
        assertThat(res.getItems()).hasSize(1);
    }

    @Test
    void getProductPaged_WithKeyword_CallsSearchMethod() {
        Page<Product> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 5), 0);
        when(productRepo.findByIsActiveTrueAndProdNameContainingIgnoreCase(eq("macbook"), any(Pageable.class)))
                .thenReturn(emptyPage);

        PageResponseDTO<ProductResponseDTO> res = productService.getProductPaged(1, 5, "prodName", "asc", " macbook ");

        assertThat(res.getItems()).isEmpty();
        verify(productRepo).findByIsActiveTrueAndProdNameContainingIgnoreCase(eq("macbook"), any(Pageable.class));
    }

    @Test
    void getProductPaged_ThrowsGeneralException_WhenSortByInvalid() {
        assertThatThrownBy(() -> productService.getProductPaged(1, 10, "invalidColumn", "asc", null))
                .isInstanceOf(GeneralException.class);
    }

    @Test
    void deleteProduct_SoftDeletesActiveProduct() {
        Product p = new Product();
        p.setProdCode("P01");
        p.setIsActive(true);

        when(productRepo.findByProductCodeWithLock("P01")).thenReturn(Optional.of(p));

        productService.deleteProduct("P01");

        assertThat(p.getIsActive()).isFalse();
        verify(productRepo).save(p);
    }

    @Test
    void deleteProduct_ThrowsNotFound_WhenCodeMissing() {
        when(productRepo.findByProductCodeWithLock("P99")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct("P99"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}