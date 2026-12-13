package com.java.spring_boot_practice.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;
import com.java.spring_boot_practice.services.FileServices.FileService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('file:upload')")
    public ResponseEntity<FileUploadResponseDTO> uploadFile(@RequestParam("file") MultipartFile multipartFile,
            Authentication authentication) {

        String currentUsername = authentication.getName();
        FileUploadResponseDTO uploadedFileResponse = fileService.uploadPdf(multipartFile, currentUsername);
        return ResponseEntity.status(HttpStatus.OK).body(uploadedFileResponse);
    }

}
