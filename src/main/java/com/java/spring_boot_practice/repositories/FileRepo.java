package com.java.spring_boot_practice.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;

import com.java.spring_boot_practice.models.Files.StoredFile;

public interface FileRepo extends JpaRepository<StoredFile, Long> {
        Optional<StoredFile> findByFileCode(UUID fileCode);

        @Modifying(clearAutomatically = true)
        @Query("""
                        UPDATE StoredFile f
                        SET f.status = :newStatus,
                        f.isActive = true,
                        f.updatedAt = CURRENT_TIMESTAMP
                        WHERE f.fileCode IN :fileCodes
                        AND f.uploadedBy.userName = :username
                        AND f.status = :expectedStatus
                        """)
        int activeFilesBuilk(@Param("fileCodes") List<UUID> fileCodes, @Param("username") String username,
                        @Param("newStatus") String newStatus, @Param("expectedStatus") String expectedStatus);

}
