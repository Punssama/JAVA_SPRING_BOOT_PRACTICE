package com.java.spring_boot_practice.services.FileServices;

import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;

public interface FileService {
    FileUploadResponseDTO uploadPdf(MultipartFile multipartFile, String username);

    void deletePdf(String fileId);

    void viewPdf(String fileId, String username);

    void downloadPdf(String fileId, String username);

    void updatePdf(String fileId);
}
