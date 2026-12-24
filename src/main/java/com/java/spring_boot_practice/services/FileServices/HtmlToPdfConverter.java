package com.java.spring_boot_practice.services.FileServices;

import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.java.spring_boot_practice.exceptions.GeneralException;

@Component
public class HtmlToPdfConverter {
    private final RestClient restClient;

    public HtmlToPdfConverter(@Value("${app.gotenberg.url}") String gotenbergUrl,
            @Value("${app.gotenberg.connect-timeout-seconds}") int connectTimeout,
            @Value("${app.gotenberg.read-timeout-seconds}") int readTimeout) {
        this.restClient = RestClient.builder().baseUrl(gotenbergUrl).build();
    }

    public ResponseEntity<byte[]> convert(String htmlFile) {
        ByteArrayResource htmlResources = new ByteArrayResource(htmlFile.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public @Nullable String getFilename() {
                return "index.html";
            }
        };
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.set("files", htmlResources);

        ResponseEntity<byte[]> pdfEntity = restClient.post().uri("/forms/chromium/convert/html")
                .contentType(MediaType.MULTIPART_FORM_DATA).body(body).retrieve().toEntity(byte[].class);
        if (pdfEntity == null) {
            throw new GeneralException("Cant convert file to pdf");
        }

        return pdfEntity;
    }

}
