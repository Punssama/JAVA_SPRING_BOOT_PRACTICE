package com.java.spring_boot_practice.services.FileServices;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

import com.java.spring_boot_practice.exceptions.GeneralException;

@Component
public class ImageToPdfConverter implements PdfConverterStrategy {
    private static final Set<String> SUPPORTED_MIMES = Set.of("image/jpg", "image/png", "image/gif", "image/tiff",
            "image/jpeg");

    @Override
    public boolean supports(String mimeType) {
        return SUPPORTED_MIMES.contains(mimeType);
    }

    @Override
    public void convert(Path sourceFile, Path targetedFile) {
        try (PDDocument pdDocument = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            pdDocument.addPage(page);

            PDImageXObject image = PDImageXObject.createFromFileByContent(sourceFile.toFile(), pdDocument);

            // tinh ti le thu phong trang A4
            float margin = 20f;
            float maxWidth = page.getMediaBox().getWidth() - 2 * margin;
            float maxHeight = page.getMediaBox().getHeight() - 2 * margin;
            float scale = Math.min(maxWidth / image.getWidth(), maxHeight / image.getHeight());
            if (scale > 1.0f) {
                scale = 1.0f;
            }

            float drawWidth = image.getWidth() * scale;
            float drawHeight = image.getHeight() * scale;
            float x = (page.getMediaBox().getWidth() - drawWidth) / 2;
            float y = (page.getMediaBox().getHeight() - drawHeight) / 2;
            try (PDPageContentStream contentStream = new PDPageContentStream(pdDocument, page)) {
                contentStream.drawImage(image, x, y, drawWidth, drawHeight);
            }
            pdDocument.save(targetedFile.toFile());

        } catch (IOException e) {
            throw new GeneralException("Failed to convert image to PDF" + e.getMessage());
        }

    }

}
