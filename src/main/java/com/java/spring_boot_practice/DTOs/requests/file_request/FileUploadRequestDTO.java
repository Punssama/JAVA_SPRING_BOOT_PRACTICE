package com.java.spring_boot_practice.DTOs.requests.file_request;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FileUploadRequestDTO {
    @NotBlank
    private String userName;
    @NotNull
    private MultipartFile multipartFile;
}
