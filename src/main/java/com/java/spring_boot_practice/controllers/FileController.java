package com.java.spring_boot_practice.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.DTOs.requests.file_request.SubmitFileRequest;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileDownloadResult;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;
import com.java.spring_boot_practice.services.FileServices.FileService;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
                FileUploadResponseDTO uploadedFileResponse = fileService.uploadFile(multipartFile, currentUsername);
                return ResponseEntity.status(HttpStatus.OK).body(uploadedFileResponse);
        }

        @PostMapping(value = "/submit")
        @PreAuthorize("hasAuthority('file:submit')")
        public ResponseEntity<?> submitFile(@Valid @RequestBody SubmitFileRequest submitFileRequest,
                        Authentication authentication) {
                String currentUsername = authentication.getName();
                fileService.submitFile(submitFileRequest, currentUsername);
                return ResponseEntity.ok(null);
        }

        @GetMapping(value = "/download/{fileCode}")
        @PreAuthorize("hasAuthority('file:download')")
        public ResponseEntity<Resource> downloadFile(@PathVariable UUID fileCode, Authentication authentication) {
                String currentUsername = authentication.getName();
                FileDownloadResult fileDownloadResult = fileService.downloadOrViewFile(fileCode, currentUsername);
                ContentDisposition contentDisposition = ContentDisposition.attachment()
                                .filename(fileDownloadResult.originalFilename(), StandardCharsets.UTF_8).build();
                return ResponseEntity.ok().contentType(MediaType.parseMediaType(fileDownloadResult.contentType()))
                                .contentLength(fileDownloadResult.size())
                                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                                .body(fileDownloadResult.resource());
        }

        @GetMapping(value = "/view/{fileCode}")
        @PreAuthorize("hasAuthority('file:download')")
        public ResponseEntity<Resource> viewFile(@PathVariable UUID fileCode, Authentication authentication) {
                String currentUsername = authentication.getName();
                FileDownloadResult fileDownloadResult = fileService.downloadOrViewFile(fileCode, currentUsername);
                ContentDisposition contentDisposition = ContentDisposition.inline()
                                .filename(fileDownloadResult.originalFilename(), StandardCharsets.UTF_8).build();
                return ResponseEntity.ok().contentType(MediaType.parseMediaType(fileDownloadResult.contentType()))
                                .contentLength(fileDownloadResult.size())
                                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                                .body(fileDownloadResult.resource());
        }

        @DeleteMapping(value = "/{fileCode}")
        @PreAuthorize("hasAuthority('file:delete')")
        public ResponseEntity<?> deleteFile(@PathVariable UUID fileCode, Authentication authentication) {
                String currentUsername = authentication.getName();
                fileService.deleteFile(fileCode, currentUsername);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        @GetMapping("/{fileCode}/pdf")
        @PreAuthorize("hasAuthority('file:view')")
        public ResponseEntity<Resource> viewFileAsPdf(@PathVariable UUID fileCode, Authentication authentication) {
                Resource resource = fileService.getFileAsPdf(fileCode, authentication);
                ContentDisposition disposition = ContentDisposition.attachment()
                                .filename(fileCode + ".pdf", StandardCharsets.UTF_8).build();

                return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString()).body(resource);
        }

        // tóm authen lại thành 1 hàm return theo nhu cầu,
}
