package com.idcardmaker.engine;

import com.idcardmaker.model.CardRecord;
import com.idcardmaker.model.GenerationSummary;
import com.idcardmaker.model.TemplateBundle;
import com.idcardmaker.model.TemplateDocument;
import com.idcardmaker.service.TemplateBinder;
import com.idcardmaker.service.TemplateBinder.PhotoStyle;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BatchGenerationTask extends Task<GenerationSummary> {

    private final TemplateDocument template;
    private final TemplateDocument backTemplate;
    private final List<CardRecord> records;
    private final Path photoDirectory;
    private final Path outputDirectory;
    private final PhotoStyle photoStyle;
    private final SnapshotRenderer renderer;
    private final PdfCompilationService pdfService = new PdfCompilationService();

    public BatchGenerationTask(TemplateDocument template, List<CardRecord> records, Path photoDirectory,
                               Path outputDirectory, PhotoStyle photoStyle, TemplateBinder binder) {
        this(template, null, records, photoDirectory, outputDirectory, photoStyle, binder);
    }

    public BatchGenerationTask(TemplateBundle bundle, List<CardRecord> records, Path photoDirectory,
                               Path outputDirectory, PhotoStyle photoStyle, TemplateBinder binder) {
        this(bundle == null ? null : bundle.front(), bundle == null ? null : bundle.back(),
                records, photoDirectory, outputDirectory, photoStyle, binder);
    }

    private BatchGenerationTask(TemplateDocument template, TemplateDocument backTemplate, List<CardRecord> records,
                                Path photoDirectory, Path outputDirectory, PhotoStyle photoStyle, TemplateBinder binder) {
        this.template = template;
        this.backTemplate = backTemplate;
        this.records = records == null ? List.of() : records;
        this.photoDirectory = photoDirectory;
        this.outputDirectory = outputDirectory;
        this.photoStyle = photoStyle == null ? PhotoStyle.ROUNDED_RECTANGLE : photoStyle;
        this.renderer = new SnapshotRenderer(binder);
    }

    @Override
    protected GenerationSummary call() throws Exception {
        int total = Math.min(records.size(), 500);
        updateMessage("Starting batch generation for " + total + " record(s).");
        Files.createDirectories(outputDirectory);

        List<Path> pngFiles = new ArrayList<>();
        int failed = 0;

        for (int index = 0; index < total; index++) {
            if (isCancelled()) break;
            CardRecord record = records.get(index);
            updateMessage("Rendering record " + (index + 1) + " of " + total + ": " + record.getIdValue());
            updateProgress(index + 1, total);

            try {
                Image image = renderer.render(template, record, photoDirectory, photoStyle, 3.0);
                Path outputFile = outputDirectory.resolve(safeFileName(record.getIdValue()) + ".png");
                writePng(image, outputFile);
                pngFiles.add(outputFile);

                if (backTemplate != null) {
                    Image backImage = renderer.render(backTemplate, record, photoDirectory, photoStyle, 3.0);
                    Path backOutputFile = outputDirectory.resolve(safeFileName(record.getIdValue()) + "_back.png");
                    writePng(backImage, backOutputFile);
                    pngFiles.add(backOutputFile);
                }
            } catch (Exception ex) {
                failed++;
                updateMessage("Skipped record " + record.getIdValue() + ": " + ex.getMessage());
            }
        }

        updateProgress(total, total);
        Path pdfFile = outputDirectory.resolve("bulk-id-cards.pdf");
        pdfService.compile(pngFiles, pdfFile);
        updateMessage("PDF stitched to: " + pdfFile.getFileName());
        return new GenerationSummary(total, pngFiles.size(), failed, List.copyOf(pngFiles), pdfFile);
    }

    private void writePng(Image image, Path outputFile) throws IOException {
        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);
        ImageIO.write(bufferedImage, "png", outputFile.toFile());
    }

    private String safeFileName(String value) {
        if (value == null || value.isBlank()) return "record";
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
