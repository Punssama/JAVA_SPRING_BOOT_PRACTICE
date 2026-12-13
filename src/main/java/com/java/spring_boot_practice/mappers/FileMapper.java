package com.java.spring_boot_practice.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.java.spring_boot_practice.DTOs.responses.file_response.FileUploadResponseDTO;
import com.java.spring_boot_practice.models.Files.StoredFile;

@Mapper(componentModel = "spring")
public interface FileMapper {
    @Mapping(source = "uploadedBy.userName", target = "uploadedBy")
    FileUploadResponseDTO toFileUploadResponseDTO(StoredFile storedFile);

}
