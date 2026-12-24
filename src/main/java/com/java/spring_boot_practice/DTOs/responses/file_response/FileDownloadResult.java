package com.java.spring_boot_practice.DTOs.responses.file_response;

import org.springframework.core.io.Resource;

public record FileDownloadResult(Resource resource, String originalFilename, String contentType, Long size) {

}
