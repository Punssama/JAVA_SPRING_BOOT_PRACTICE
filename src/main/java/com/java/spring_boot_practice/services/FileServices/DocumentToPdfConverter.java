package com.java.spring_boot_practice.services.FileServices;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.java.spring_boot_practice.exceptions.GeneralException;

@Component
public class DocumentToPdfConverter implements PdfConverterStrategy {

    private static final Set<String> DOCUMENT_MIMES = Set.of("application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation", "text/plain",
            "application/x-tika-ooxml", "application/x-tika-msoffice");

    private final RestClient restClient;

    public DocumentToPdfConverter(@Value("${app.gotenberg.url}") String gotenbergUrl,
            @Value("${app.gotenberg.connect-timeout-seconds}") int connectTimeout,
            @Value("${app.gotenberg.read-timeout-seconds}") int readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(connectTimeout));
        factory.setReadTimeout(Duration.ofSeconds(readTimeout));
        this.restClient = RestClient.builder().baseUrl(gotenbergUrl).requestFactory(factory).build();
    }

    @Override
    public void convert(Path sourceFile, Path targetedFile) {
        Path sourceFileDestination = sourceFile.toAbsolutePath();
        MultiValueMap<String, Object> multiValueMap = new LinkedMultiValueMap<>();
        multiValueMap.set("files", new FileSystemResource(sourceFileDestination));
        byte[] pdfBytes = restClient.post().uri("/forms/libreoffice/convert").body(multiValueMap)
                .contentType(MediaType.MULTIPART_FORM_DATA).retrieve().body(byte[].class);
        try {
            if (pdfBytes != null) {
                if (targetedFile.getParent() != null) {
                    Files.createDirectories(targetedFile.getParent());
                }
                Files.write(targetedFile, pdfBytes);
            }
        } catch (IOException e) {
            throw new GeneralException("Failed to write converted PDF file" + e.getMessage());
        }
    }

    @Override
    public boolean supports(String mimeType) {
        return DOCUMENT_MIMES.contains(mimeType);
    }

}
