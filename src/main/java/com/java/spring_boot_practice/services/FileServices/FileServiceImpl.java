package com.java.spring_boot_practice.services.FileServices;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.apache.tika.Tika;
import org.apache.tika.io.TikaInputStream;
import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.DTOs.requests.file_request.SubmitFileRequest;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileDownloadResult;
import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;
import com.java.spring_boot_practice.exceptions.GeneralException;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.FileMapper;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.models.Files.StoredFile;
import com.java.spring_boot_practice.repositories.FileRepo;
import com.java.spring_boot_practice.repositories.UserRepo;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final FileRepo fileRepo;
    private final Tika tika;
    private final UserRepo userRepo;
    private final FileMapper fileMapper;
    private final List<PdfConverterStrategy> converterStrategies;
    private final HtmlToPdfConverter htmlToPdfConverter;
    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path rootLocation;

    public static final Set<String> SAFE_MIMES = Set.of("image/jpeg", "image/png", "image/gif", "image/jpg",
            "application/pdf", "text/plain", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation", "application/x-tika-ooxml",
            "application/x-tika-msoffice");

    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Cannot create stored file path");
        }
    }

    public String validateFile(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new GeneralException("Uploaded File must not be empty!");
        }
        try (TikaInputStream tikaInputStream = TikaInputStream.get(multipartFile.getInputStream())) {
            String detectedType = tika.detect(tikaInputStream);
            String normalizedMimeType = detectedType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            if (!SAFE_MIMES.contains(normalizedMimeType)) {
                throw new GeneralException("File type not supported");
            }
            return detectedType;
        } catch (IOException e) {
            throw new GeneralException("Cannot read file content to validat file type!");
        }
    }

    @Override
    @Transactional
    public FileUploadResponseDTO uploadFile(MultipartFile multipartFile, String username) {
        User user = userRepo.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot find user name"));
        String detectedFileType = validateFile(multipartFile);
        String originalName = multipartFile.getOriginalFilename();
        String fileType = StringUtils.getFilenameExtension(originalName);
        String cleanFileName = (originalName != null && !originalName.isBlank())
                ? Paths.get(originalName).getFileName().toString()
                : "untitled." + fileType;
        String storedName = UUID.randomUUID() + "." + fileType;
        Path targetPath = rootLocation.resolve(storedName).normalize();
        if (!targetPath.startsWith(this.rootLocation)) {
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
    public void deleteFile(UUID fileCode, String username) {
        StoredFile deletedFile = fileRepo.findByFileCode(fileCode)
                .orElseThrow(() -> new ResourceNotFoundException("File is not exist"));
        if (!deletedFile.getUploadedBy().getUserName().equals(username)) {
            throw new AccessDeniedException("Can't access this file");
        }
        if (deletedFile.getStatus().equalsIgnoreCase("TEMPORARY")) {
            try {
                Path deletedPath = rootLocation.resolve(deletedFile.getStoragePath()).normalize();
                Files.deleteIfExists(deletedPath);
            } catch (IOException e) {
                throw new GeneralException("Cant delete this file" + e);
            }
        }
        deletedFile.setIsActive(false);
        deletedFile.setStatus("DELETED");
        fileRepo.save(deletedFile);
    }

    @Override
    public FileDownloadResult downloadOrViewFile(UUID fileCode, String username) {
        StoredFile storedFile = fileRepo.findByFileCode(fileCode)
                .orElseThrow(() -> new ResourceNotFoundException("File is not excisted"));

        if (!storedFile.getUploadedBy().getUserName().equals(username)) {
            throw new AccessDeniedException("Cant access this file");
        }
        if (!storedFile.getIsActive()) {
            throw new AccessDeniedException("Cant access this file");
        }
        try {
            Path filePath = this.rootLocation.resolve(storedFile.getStoragePath()).normalize();
            if (!filePath.startsWith(rootLocation)) {
                throw new SecurityException("File destination is not true");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("File is not exist!");
            }
            String contentType = (storedFile.getContentType() != null && !storedFile.getContentType().isBlank()
                    ? storedFile.getContentType()
                    : MediaType.APPLICATION_OCTET_STREAM_VALUE);
            return new FileDownloadResult(resource, storedFile.getOriginalName(), contentType,
                    resource.contentLength());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional
    public void submitFile(SubmitFileRequest submitFileRequest, String username) {
        List<UUID> files = submitFileRequest.getFileCodes().stream().distinct().toList();
        int updatedCount = fileRepo.activeFilesBuilk(files, username, "UPLOADED", "TEMPORARY");
        if (updatedCount != files.size()) {
            throw new GeneralException("can not submit file");
        }
    }

    @Override
    public void updateFile(UUID fileId) {

    }

    @Override
    public void viewFile(UUID fileId, String username) {

    }

    @Override
    public Resource getFileAsPdf(UUID fileCode, Authentication authentication) {
        // 1. Tìm metadata và chặn file đã soft delete
        StoredFile storedFile = fileRepo.findByFileCode(fileCode).filter(file -> file.getIsActive() == true)
                .orElseThrow(() -> new GeneralException("File not found: " + fileCode));

        // 2. Kiểm tra quyền sở hữu
        if (authentication == null || !storedFile.getUploadedBy().getUserName().equals(authentication.getName())) {
            throw new AccessDeniedException("You do not have permission to access this file");
        }

        // 3. Xác định đường dẫn file gốc trên ổ đĩa
        Path sourceFile = rootLocation.resolve(storedFile.getStoredName()).normalize();
        if (!sourceFile.startsWith(rootLocation) || !Files.exists(sourceFile)) {
            throw new GeneralException("Source file not found on storage");
        }

        // 4. Nếu file gốc đã là PDF -> trả về luôn, không cần convert
        if ("application/pdf".equals(storedFile.getContentType())) {
            return toResource(sourceFile);
        }

        try {
            Path convertedDir = rootLocation.resolve("converted").normalize();
            Files.createDirectories(convertedDir);
            Path targetedFile = convertedDir.resolve(fileCode + ".pdf").normalize();

            // 5. Nếu đã có bản PDF cache trên đĩa -> trả về ngay
            if (Files.exists(targetedFile) && Files.size(targetedFile) > 0) {
                return toResource(targetedFile);
            }

            // 6. Chọn đúng @Component converter hỗ trợ MIME type của file
            PdfConverterStrategy strategy = converterStrategies.stream()
                    .filter(s -> s.supports(storedFile.getContentType())).findFirst()
                    .orElseThrow(() -> new GeneralException(
                            "Unsupported file type for PDF conversion: " + storedFile.getContentType()));

            // 7. Convert ra file tạm rồi đổi tên sang file đích
            Path tempFile = convertedDir.resolve(fileCode + "_" + UUID.randomUUID() + ".tmp").normalize();
            try {
                strategy.convert(sourceFile, tempFile);
                Files.move(tempFile, targetedFile, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                Files.deleteIfExists(tempFile);
                throw e;
            }

            return toResource(targetedFile);
        } catch (IOException e) {
            throw new GeneralException("Error while converting file to PDF: " + e.getMessage());
        }
    }

    private Resource toResource(Path filePath) {
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new GeneralException("PDF file is not readable on storage");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new GeneralException("Invalid file path: " + e.getMessage());
        }
    }

    @Override
    public FileDownloadResult getHtmlAsPdf(String html, String fileName) {
        try {
            ResponseEntity<byte[]> htmlEntity = htmlToPdfConverter.convert(html);
            Resource resource = new ByteArrayResource(htmlEntity.getBody());
            String contentType = (htmlEntity.getHeaders().getContentType() != null)
                    ? htmlEntity.getHeaders().getContentType().toString()
                    : MediaType.APPLICATION_PDF_VALUE;
            Long size = resource.contentLength();
            return new FileDownloadResult(resource, fileName, contentType, size);
        } catch (IOException e) {
            throw new GeneralException("Cant convert this file to pdf");
        }
    }

}
