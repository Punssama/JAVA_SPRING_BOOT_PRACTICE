package com.java.spring_boot_practice.services.FileServices;

import java.nio.file.Path;

public interface PdfConverterStrategy {
    boolean supports(String mimeType);

    void convert(Path sourceFile, Path targetedFile);
}
