package com.java.spring_boot_practice.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.multipart.MultipartFile;

import com.java.spring_boot_practice.models.Files.StoredFile;

public interface FileRepo extends JpaRepository<StoredFile, Long> {
    Optional<StoredFile> findByFileCode(String fileCode);

}
