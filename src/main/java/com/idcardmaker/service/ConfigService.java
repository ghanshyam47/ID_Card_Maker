package com.idcardmaker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.idcardmaker.model.AppSettings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigService {

    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final Path configPath = Path.of(System.getProperty("user.home"), ".idcardmaker", "settings.json");

    public AppSettings loadSettings() {
        try {
            if (!Files.exists(configPath)) {
                return new AppSettings();
            }
            return mapper.readValue(configPath.toFile(), AppSettings.class);
        } catch (Exception ex) {
            return new AppSettings();
        }
    }

    public void saveSettings(AppSettings settings) {
        try {
            Files.createDirectories(configPath.getParent());
            Path temp = configPath.resolveSibling(configPath.getFileName() + ".tmp");
            mapper.writeValue(temp.toFile(), settings);
            Files.move(temp, configPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save application settings", ex);
        }
    }

    public void updateLastLicenseKey(String key) {
        AppSettings settings = loadSettings();
        settings.setLastLicenseKey(key);
        saveSettings(settings);
    }

    public Path getConfigPath() {
        return configPath;
    }
}
