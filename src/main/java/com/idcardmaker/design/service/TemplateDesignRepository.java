package com.idcardmaker.design.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.idcardmaker.design.model.TemplateCanvasModel;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public final class TemplateDesignRepository {

    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final Path templateDirectory;

    public TemplateDesignRepository() {
        this(Path.of(System.getProperty("user.home"), ".idcardmaker", "templates"));
    }

    public TemplateDesignRepository(Path templateDirectory) {
        this.templateDirectory = templateDirectory;
    }

    public Path getTemplateDirectory() {
        return templateDirectory;
    }

    public Path save(TemplateCanvasModel template, Path file) {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            mapper.writeValue(temp.toFile(), template);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return file;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save template design", ex);
        }
    }

    public TemplateCanvasModel load(Path file) {
        try {
            return mapper.readValue(file.toFile(), TemplateCanvasModel.class);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load template design", ex);
        }
    }

    public List<Path> listTemplates() {
        try {
            Files.createDirectories(templateDirectory);
            try (Stream<Path> stream = Files.list(templateDirectory)) {
                return stream
                        .filter(path -> Files.isRegularFile(path) && path.getFileName().toString().toLowerCase().endsWith(".json"))
                        .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase()))
                        .toList();
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to enumerate templates", ex);
        }
    }

    public Path resolve(String templateName) {
        String safe = templateName == null || templateName.isBlank() ? "untitled_template" : templateName.trim();
        safe = safe.replaceAll("[^A-Za-z0-9._-]", "_");
        if (!safe.toLowerCase().endsWith(".json")) {
            safe = safe + ".json";
        }
        return templateDirectory.resolve(safe);
    }
}
