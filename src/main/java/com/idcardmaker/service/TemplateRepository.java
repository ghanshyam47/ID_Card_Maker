package com.idcardmaker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.idcardmaker.model.DesignTemplateModel;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TemplateRepository {

    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final Path templatesDir = Path.of(System.getProperty("user.home"), ".idcardmaker", "templates");

    public Path getTemplatesDirectory() {
        return templatesDir;
    }

    public Path resolveTemplatePath(String templateName) {
        String fileName = safeName(templateName) + ".json";
        return templatesDir.resolve(fileName);
    }

    public void save(DesignTemplateModel template) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }
        try {
            Files.createDirectories(templatesDir);
            Path file = resolveTemplatePath(template.getName());
            mapper.writeValue(file.toFile(), template);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save template", ex);
        }
    }

    public Path save(DesignTemplateModel template, Path outputFile) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }
        if (outputFile == null) {
            throw new IllegalArgumentException("Output file cannot be null");
        }
        try {
            Path parent = outputFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            mapper.writeValue(outputFile.toFile(), template);
            return outputFile;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save template", ex);
        }
    }

    public DesignTemplateModel load(Path templateFile) {
        try {
            return mapper.readValue(templateFile.toFile(), DesignTemplateModel.class);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load template", ex);
        }
    }

    public List<Path> listTemplates() {
        try {
            Files.createDirectories(templatesDir);
            List<Path> files = new ArrayList<>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(templatesDir, "*.json")) {
                for (Path file : stream) {
                    files.add(file);
                }
            }
            files.sort((a, b) -> a.getFileName().toString().compareToIgnoreCase(b.getFileName().toString()));
            return files;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to enumerate templates", ex);
        }
    }

    private String safeName(String value) {
        if (value == null || value.isBlank()) return "untitled-template";
        return value.trim().replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
