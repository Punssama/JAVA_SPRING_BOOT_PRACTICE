package com.java.spring_boot_practice.services.FileServices;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.apache.tika.Tika;
import org.apache.tika.io.TikaInputStream;
import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.DTOs.requests.file_request.FileUploadRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.FileMapper;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.models.Files.StoredFile;
import com.java.spring_boot_practice.repositories.FileRepo;
import com.java.spring_boot_practice.repositories.UserRepo;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final FileRepo fileRepo;
    private final Tika tika;
    private final UserRepo userRepo;
    private final FileMapper fileMapper;
    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create stored file path");
        }
    }

    public String validatePdf(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new GeneralException("Uploaded File must not be empty!");
        }
        try (TikaInputStream tikaInputStream = TikaInputStream.get(multipartFile.getInputStream())) {
            String detectedType = tika.detect(tikaInputStream);
            if (!MediaType.APPLICATION_PDF_VALUE.equals(detectedType)) {
                throw new GeneralException("Only PDF allowed");
            }
            return detectedType;
        } catch (IOException e) {
            throw new GeneralException("Cannot read file content to validat file type!");
        }
    }

    @Override
    @Transactional
    public FileUploadResponseDTO uploadPdf(MultipartFile multipartFile, String username) {
        User user = userRepo.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot find user name"));
        String detectedFileType = validatePdf(multipartFile);
        String originalName = multipartFile.getOriginalFilename();
        String cleanFileName = (originalName != null && !originalName.isBlank())
                ? Paths.get(originalName).getFileName().toString()
                : "untitled.pdf";
        String storedName = UUID.randomUUID() + ".pdf";
        Path rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path targetPath = rootLocation.resolve(storedName).normalize();
        if (!targetPath.startsWith(rootLocation)) {
            throw new GeneralException("Invalid stored file path");
        }

        try (InputStream inputStream = multipartFile.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Cannot copy file");
        }
        try {

            StoredFile storedFile = StoredFile.builder().originalName(cleanFileName).storagePath(storedName)
                    .contentType(detectedFileType).fileSize(multipartFile.getSize()).storedName(storedName)
                    .uploadedBy(user).build();
            fileRepo.save(storedFile);
            return fileMapper.toFileUploadResponseDTO(storedFile);
        } catch (Exception e) {
            try {
                Files.deleteIfExists(targetPath);
            } catch (IOException deletedEx) {
            }
            throw e;
        }

    }

    @Override
    @Transactional
    public void deletePdf(String fileCode) {
        StoredFile deletedFile = fileRepo.findByFileCode(fileCode)
                .orElseThrow(() -> new ResourceNotFoundException("Find is not exist"));
        deletedFile.setIsActive(false);
        fileRepo.save(deletedFile);
    }

    @Override
    public void downloadPdf(String fileId, String username) {
        // TODO Auto-generated method stub

    }

    @Override
    public void updatePdf(String fileId) {
        // TODO Auto-generated method stub

    }

    @Override
    public void viewPdf(String fileId, String username) {
        // TODO Auto-generated method stub

    }

}
