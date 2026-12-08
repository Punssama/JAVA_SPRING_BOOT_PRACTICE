package com.java.spring_boot_practice.DTOs.responses;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PageResponseDTO<T> {
    private List<T> items;
    private int page; // Current Page
    private int size;// Elements per page
    private long totalElements;
    private int totalPages;
    private Boolean hasNext;
    private Boolean hasPrevious;

}
