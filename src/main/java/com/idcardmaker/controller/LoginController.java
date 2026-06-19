package com.idcardmaker.controller;

import com.idcardmaker.service.ConfigService;
import com.idcardmaker.service.LicenseService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public final class LoginController {

    @FXML private TextField licenseField;
    @FXML private Button activateButton;

    private Stage primaryStage;
    private ConfigService configService;
    private final LicenseService licenseService = new LicenseService();

    public void initialize(Stage stage, ConfigService configService) {
        this.primaryStage = stage;
        this.configService = configService;
        String demoKey = licenseService.getDemoLicenseKey();
        licenseField.setPromptText("Enter license key");
        licenseField.setText(demoKey);

        String stored = configService.loadSettings().getLastLicenseKey();
        if (stored != null && !stored.isBlank() && licenseService.isValidLicenseKey(stored)) {
            licenseField.setText(stored);
        } else if (stored != null && !stored.isBlank()) {
            configService.updateLastLicenseKey(demoKey);
        }
    }

    @FXML
    private void onActivate() throws IOException {
        String key = licenseField.getText() == null ? "" : licenseField.getText().trim();
        if (key.isBlank()) {
            key = licenseService.getDemoLicenseKey();
        }
        if (!licenseService.isValidLicenseKey(key)) {
            showError("Invalid license key", "The activation token did not pass offline verification.");
            return;
        }

        configService.updateLastLicenseKey(key);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/idcardmaker/view/main.fxml"));
        Parent root = loader.load();
        MainController controller = loader.getController();
        controller.initialize(primaryStage, configService);

        primaryStage.getScene().setRoot(root);
        primaryStage.sizeToScene();
        primaryStage.setMinWidth(1280);
        primaryStage.setMinHeight(860);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(primaryStage);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
