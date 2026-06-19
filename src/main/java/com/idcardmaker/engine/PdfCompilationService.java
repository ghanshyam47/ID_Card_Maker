package com.idcardmaker.engine;

import com.lowagie.text.Document;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class PdfCompilationService {

    public Path compile(List<Path> imageFiles, Path pdfFile) {
        if (imageFiles == null || imageFiles.isEmpty()) return pdfFile;
        try {
            Files.createDirectories(pdfFile.getParent());
            try (OutputStream outputStream = Files.newOutputStream(pdfFile)) {
                Document document = new Document();
                PdfWriter.getInstance(document, outputStream);
                document.open();

                for (Path imageFile : imageFiles) {
                    Image image = Image.getInstance(imageFile.toAbsolutePath().toString());
                    Rectangle pageSize = new Rectangle(image.getScaledWidth(), image.getScaledHeight());
                    document.setPageSize(pageSize);
                    document.newPage();
                    image.scaleToFit(pageSize.getWidth(), pageSize.getHeight());
                    image.setAbsolutePosition(0, 0);
                    document.add(image);
                }

                document.close();
            }
            return pdfFile;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to compile PDF output", ex);
        }
    }
}
