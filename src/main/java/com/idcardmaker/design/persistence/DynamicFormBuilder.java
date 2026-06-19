package com.idcardmaker.design.persistence;

import com.idcardmaker.design.model.CardLayer;
import com.idcardmaker.design.model.LayerType;
import com.idcardmaker.design.model.TemplateModel;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DynamicFormBuilder dynamically generates JavaFX UI forms based on TemplateModel layers.
 * 
 * This class iterates through all DYNAMIC_FIELD layers in a template and creates
 * corresponding TextField controls that bind to the canvas rendering in real-time.
 * 
 * Features:
 * - Auto-discover custom user-defined fields from TemplateModel
 * - Create TextField for each DYNAMIC_FIELD layer
 * - Bind TextFields to CardLayer models for real-time updates
 * - Support for field validation and formatting
 * 
 * Usage:
 *   DynamicFormBuilder formBuilder = new DynamicFormBuilder();
 *   VBox form = formBuilder.buildForm(template);
 *   Map<String, String> data = formBuilder.getFormData();
 */
public class DynamicFormBuilder {

    // Maps field names to their corresponding TextFields
    private final Map<String, TextField> fieldMap;

    /**
     * Constructor initializes an empty field map.
     */
    public DynamicFormBuilder() {
        this.fieldMap = new HashMap<>();
    }

    /**
     * Builds a dynamic form from a TemplateModel.
     * Creates a TextField for each DYNAMIC_FIELD in the template.
     * 
     * @param template The TemplateModel containing layer definitions
     * @return A VBox containing the generated form controls
     */
    public VBox buildForm(TemplateModel template) {
        if (template == null) {
            throw new IllegalArgumentException("Template cannot be null");
        }

        // Clear any previous form state
        this.fieldMap.clear();

        // Create vertical layout for form
        VBox formBox = new VBox(10);
        formBox.setStyle("-fx-padding: 15px; -fx-border-color: #E5E7EB; -fx-border-width: 1;");

        // Iterate through template layers and find DYNAMIC_FIELD types
        List<CardLayer> dynamicFields = template.getDynamicFields();

        if (dynamicFields.isEmpty()) {
            // No dynamic fields: show message
            javafx.scene.control.Label emptyLabel = new javafx.scene.control.Label("No custom fields in template");
            emptyLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");
            formBox.getChildren().add(emptyLabel);
        } else {
            // Create TextField for each dynamic field
            for (CardLayer layer : dynamicFields) {
                javafx.scene.layout.HBox fieldRow = createFieldRow(layer);
                formBox.getChildren().add(fieldRow);
            }
        }

        return formBox;
    }

    /**
     * Creates a single form row (label + TextField) for a CardLayer.
     * 
     * @param layer The CardLayer representing the field
     * @return HBox containing label and TextField
     */
    private javafx.scene.layout.HBox createFieldRow(CardLayer layer) {
        // Create label with field name
        javafx.scene.control.Label label = new javafx.scene.control.Label(layer.getLayerName());
        label.setMinWidth(120);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 11px;");

        // Create TextField for input
        TextField textField = new TextField();
        textField.setPromptText("Enter " + layer.getLayerName().toLowerCase());
        textField.setPrefWidth(200);
        textField.setStyle("-fx-font-size: 11px; -fx-padding: 5px;");

        // Store reference to field for later retrieval
        this.fieldMap.put(layer.getId(), textField);

        // Bind text property to layer value for real-time updates
        textField.textProperty().addListener((obs, oldVal, newVal) -> {
            layer.setValue(newVal);
        });

        // Create row layout
        javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(10);
        row.setPrefWidth(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
        row.getChildren().addAll(label, textField);

        return row;
    }

    /**
     * Retrieves the current form data as a Map.
     * Maps field IDs to their current TextField values.
     * 
     * @return Map of field ID -> field value
     */
    public Map<String, String> getFormData() {
        Map<String, String> data = new HashMap<>();
        for (Map.Entry<String, TextField> entry : this.fieldMap.entrySet()) {
            data.put(entry.getKey(), entry.getValue().getText());
        }
        return data;
    }

    /**
     * Populates form fields from a data map.
     * Useful for loading previously saved data.
     * 
     * @param data Map of field ID -> field value
     */
    public void populateFormData(Map<String, String> data) {
        if (data == null) {
            return;
        }

        for (Map.Entry<String, String> entry : data.entrySet()) {
            TextField field = this.fieldMap.get(entry.getKey());
            if (field != null) {
                field.setText(entry.getValue());
            }
        }
    }

    /**
     * Clears all form fields.
     */
    public void clearForm() {
        for (TextField field : this.fieldMap.values()) {
            field.clear();
        }
    }

    /**
     * Gets a specific TextField by field ID.
     * 
     * @param fieldId The layer ID
     * @return The TextField, or null if not found
     */
    public TextField getField(String fieldId) {
        return this.fieldMap.get(fieldId);
    }

    /**
     * Validates all form fields (non-empty check).
     * 
     * @return true if all fields have non-empty values; false otherwise
     */
    public boolean validateForm() {
        for (TextField field : this.fieldMap.values()) {
            if (field.getText().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
