package com.java.spring_boot_practice.DTOs.requests.file_request;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class SubmitFileRequest {
    String description;
    @NotEmpty
    List<UUID> fileCodes = new ArrayList<>();

}
