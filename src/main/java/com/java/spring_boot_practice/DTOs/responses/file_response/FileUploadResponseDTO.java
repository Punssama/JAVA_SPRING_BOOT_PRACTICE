package com.java.spring_boot_practice.DTOs.responses.file_response;

import java.time.Instant;

import lombok.Data;

@Data
public class FileUploadResponseDTO {
    private String fileCode;
    private String originalName;
    private String uploadedBy;
    private Instant createdAt;
    private String status;
}
