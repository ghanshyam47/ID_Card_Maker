package com.idcardmaker.design.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idcardmaker.design.model.TemplateModel;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * TemplateSerializer provides JSON serialization and deserialization of TemplateModel objects.
 * 
 * Features:
 * - Serialize TemplateModel to JSON file
 * - Deserialize JSON file back to TemplateModel
 * - Pretty-printed JSON output for readability
 * - Error handling and validation
 * 
 * Usage:
 *   TemplateSerializer serializer = new TemplateSerializer();
 *   serializer.saveTemplate(template, "School_Template.json");
 *   TemplateModel loaded = serializer.loadTemplate("School_Template.json");
 */
public class TemplateSerializer {

    private final ObjectMapper objectMapper;

    /**
     * Constructor initializes the Jackson ObjectMapper with sensible defaults.
     */
    public TemplateSerializer() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Saves a TemplateModel to a JSON file.
     * Creates the file if it doesn't exist.
     * Overwrites the file if it already exists.
     * 
     * @param template   The TemplateModel to serialize
     * @param filePath   The destination file path (e.g., "templates/School_Template.json")
     * @throws IOException If an I/O error occurs during writing
     */
    public void saveTemplate(TemplateModel template, String filePath) throws IOException {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        // Create parent directories if they don't exist
        File file = new File(filePath);
        Files.createDirectories(Paths.get(file.getParent()));

        // Write JSON with pretty formatting
        this.objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, template);
    }

    /**
     * Loads a TemplateModel from a JSON file.
     * 
     * @param filePath The source file path (e.g., "templates/School_Template.json")
     * @return The deserialized TemplateModel
     * @throws IOException If an I/O error occurs during reading
     */
    public TemplateModel loadTemplate(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("Template file not found: " + filePath);
        }

        // Read JSON and deserialize
        return this.objectMapper.readValue(file, TemplateModel.class);
    }

    /**
     * Converts a TemplateModel to a JSON string.
     * Useful for debugging, logging, or API responses.
     * 
     * @param template The TemplateModel to convert
     * @return JSON string representation
     * @throws com.fasterxml.jackson.core.JsonProcessingException If serialization fails
     */
    public String templateToJson(TemplateModel template) throws com.fasterxml.jackson.core.JsonProcessingException {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }
        return this.objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(template);
    }

    /**
     * Converts a JSON string to a TemplateModel.
     * 
     * @param jsonString The JSON string
     * @return The deserialized TemplateModel
     * @throws com.fasterxml.jackson.core.JsonProcessingException If deserialization fails
     */
    public TemplateModel jsonToTemplate(String jsonString) throws com.fasterxml.jackson.core.JsonProcessingException {
        if (jsonString == null || jsonString.isBlank()) {
            throw new IllegalArgumentException("JSON string cannot be null or empty");
        }
        return this.objectMapper.readValue(jsonString, TemplateModel.class);
    }

    /**
     * Checks if a file is a valid TemplateModel JSON.
     * 
     * @param filePath The file path to validate
     * @return true if file exists and is valid JSON; false otherwise
     */
    public boolean isValidTemplateFile(String filePath) {
        try {
            loadTemplate(filePath);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
