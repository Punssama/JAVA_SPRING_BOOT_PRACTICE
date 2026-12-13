package com.java.spring_boot_practice.DTOs.requests.file_request;

import org.springframework.web.multipart.MultipartFile;

import com.drew.lang.annotations.NotNull;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FileUploadRequestDTO {
    @NotBlank
    private String userName;
    @NotNull
    private MultipartFile multipartFile;
}
