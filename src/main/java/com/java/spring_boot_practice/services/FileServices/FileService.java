package com.java.spring_boot_practice.services.FileServices;

import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.DTOs.requests.file_request.SubmitFileRequest;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileDownloadResult;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;

public interface FileService {
    FileUploadResponseDTO uploadFile(MultipartFile multipartFile, String username);

    void deleteFile(UUID fileCode, String username);

    void viewFile(UUID fileCode, String username);

    FileDownloadResult downloadOrViewFile(UUID fileCode, String username);

    void updateFile(UUID fileCode);

    void submitFile(SubmitFileRequest submitFileRequest, String username);

    Resource getFileAsPdf(UUID fileCode, Authentication authentication);

    FileDownloadResult getHtmlAsPdf(String html, String fileName);

}
