package com.idcardmaker.design.export;

import com.idcardmaker.design.model.CardLayer;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Insets;

/**
 * PropertiesPanel provides a UI for editing selected CardLayer properties.
 * 
 * Features:
 * - Font family selector (ComboBox)
 * - Font size slider (1-72 points)
 * - Text color picker
 * - Fill/stroke color pickers for shapes
 * - Size controls (width, height spinners)
 * - Rotation control
 * - Bold, Italic, Underline toggles
 * - Real-time binding to CardLayer model
 * 
 * Usage:
 *   PropertiesPanel propertiesPanel = new PropertiesPanel();
 *   propertiesPanel.bindLayer(selectedCardLayer);
 */
public class PropertiesPanel extends VBox {

    // UI Controls
    private ComboBox<String> fontFamilyCombo;
    private Slider fontSizeSlider;
    private ColorPicker textColorPicker;
    private ColorPicker fillColorPicker;
    private Spinner<Double> widthSpinner;
    private Spinner<Double> heightSpinner;
    private Slider rotationSlider;
    private CheckBox boldCheckBox;
    private CheckBox italicCheckBox;
    private CheckBox underlineCheckBox;
    private Label layerNameLabel;

    // Current bound layer
    private CardLayer boundLayer;

    // Flag to prevent feedback loops during binding
    private boolean isUpdatingFromModel;

    /**
     * Constructor initializes the properties panel UI.
     */
    public PropertiesPanel() {
        this.isUpdatingFromModel = false;
        initializeUI();
        setupDefaultValues();
    }

    /**
     * Initializes all UI components.
     */
    private void initializeUI() {
        this.setStyle("-fx-padding: 15px; -fx-spacing: 10px; -fx-border-color: #E5E7EB; -fx-border-width: 1;");
        this.setPrefWidth(280);

        // Title section
        this.layerNameLabel = new Label("No layer selected");
        this.layerNameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        this.getChildren().add(this.layerNameLabel);

        // Separator
        this.getChildren().add(new Separator());

        // Font Family Section
        HBox fontFamilyRow = new HBox(10);
        Label fontFamilyLabel = new Label("Font:");
        fontFamilyLabel.setMinWidth(60);
        this.fontFamilyCombo = new ComboBox<>();
        this.fontFamilyCombo.setPrefWidth(200);
        fontFamilyRow.getChildren().addAll(fontFamilyLabel, this.fontFamilyCombo);
        this.getChildren().add(fontFamilyRow);

        // Font Size Section
        HBox fontSizeRow = new HBox(10);
        Label fontSizeLabel = new Label("Size:");
        fontSizeLabel.setMinWidth(60);
        this.fontSizeSlider = new Slider(1, 72, 14);
        this.fontSizeSlider.setPrefWidth(200);
        this.fontSizeSlider.setShowTickLabels(true);
        this.fontSizeSlider.setShowTickMarks(true);
        this.fontSizeSlider.setMajorTickUnit(10);
        this.fontSizeSlider.setMinorTickCount(0);
        fontSizeRow.getChildren().addAll(fontSizeLabel, this.fontSizeSlider);
        this.getChildren().add(fontSizeRow);

        // Text Color Section
        HBox textColorRow = new HBox(10);
        Label textColorLabel = new Label("Text Color:");
        textColorLabel.setMinWidth(60);
        this.textColorPicker = new ColorPicker();
        this.textColorPicker.setPrefWidth(200);
        textColorRow.getChildren().addAll(textColorLabel, this.textColorPicker);
        this.getChildren().add(textColorRow);

        // Fill Color Section
        HBox fillColorRow = new HBox(10);
        Label fillColorLabel = new Label("Fill Color:");
        fillColorLabel.setMinWidth(60);
        this.fillColorPicker = new ColorPicker();
        this.fillColorPicker.setPrefWidth(200);
        fillColorRow.getChildren().addAll(fillColorLabel, this.fillColorPicker);
        this.getChildren().add(fillColorRow);

        // Width/Height Section
        HBox sizeRow = new HBox(10);
        Label widthLabel = new Label("Width:");
        widthLabel.setMinWidth(60);
        this.widthSpinner = new Spinner<>(1.0, 500.0, 100.0, 10.0);
        this.widthSpinner.setPrefWidth(90);
        Label heightLabel = new Label("Height:");
        this.heightSpinner = new Spinner<>(1.0, 500.0, 100.0, 10.0);
        this.heightSpinner.setPrefWidth(90);
        sizeRow.getChildren().addAll(widthLabel, this.widthSpinner, heightLabel, this.heightSpinner);
        this.getChildren().add(sizeRow);

        // Rotation Section
        HBox rotationRow = new HBox(10);
        Label rotationLabel = new Label("Rotation:");
        rotationLabel.setMinWidth(60);
        this.rotationSlider = new Slider(0, 360, 0);
        this.rotationSlider.setPrefWidth(200);
        this.rotationSlider.setShowTickLabels(true);
        this.rotationSlider.setShowTickMarks(true);
        this.rotationSlider.setMajorTickUnit(90);
        rotationRow.getChildren().addAll(rotationLabel, this.rotationSlider);
        this.getChildren().add(rotationRow);

        // Text Styling Toggles
        HBox styleRow = new HBox(10);
        this.boldCheckBox = new CheckBox("Bold");
        this.italicCheckBox = new CheckBox("Italic");
        this.underlineCheckBox = new CheckBox("Underline");
        styleRow.getChildren().addAll(this.boldCheckBox, this.italicCheckBox, this.underlineCheckBox);
        this.getChildren().add(styleRow);
    }

    /**
     * Sets up default values for combo boxes and other controls.
     */
    private void setupDefaultValues() {
        // Populate font family options
        this.fontFamilyCombo.getItems().addAll(
                "System",
                "Arial",
                "Times New Roman",
                "Courier New",
                "Georgia",
                "Verdana",
                "Trebuchet MS",
                "Comic Sans MS"
        );
        this.fontFamilyCombo.setValue("System");
    }

    /**
     * Binds this properties panel to a CardLayer model.
     * Sets up two-way binding for all properties.
     * 
     * @param layer The CardLayer to bind to
     */
    public void bindLayer(CardLayer layer) {
        if (layer == null) {
            clearPanel();
            return;
        }

        this.boundLayer = layer;
        this.isUpdatingFromModel = true;

        // Update label
        this.layerNameLabel.setText(layer.getLayerName());

        // Bind font family
        if (layer.getFontFamily() != null) {
            this.fontFamilyCombo.setValue(layer.getFontFamily());
        }

        // Bind font size
        this.fontSizeSlider.setValue(layer.getFontSize());

        // Bind text color
        this.textColorPicker.setValue(hexToColor(layer.getTextColor()));

        // Bind fill color
        this.fillColorPicker.setValue(hexToColor(layer.getFillColor()));

        // Bind dimensions
        this.widthSpinner.getValueFactory().setValue(layer.getWidth());
        this.heightSpinner.getValueFactory().setValue(layer.getHeight());

        // Bind rotation
        this.rotationSlider.setValue(layer.getRotation());

        // Bind text styling
        this.boldCheckBox.setSelected(layer.isBold());
        this.italicCheckBox.setSelected(layer.isItalic());
        this.underlineCheckBox.setSelected(layer.isUnderline());

        this.isUpdatingFromModel = false;

        // Set up listeners for two-way binding
        setupPropertyListeners();
    }

    /**
     * Sets up listeners for all properties to update the bound layer.
     */
    private void setupPropertyListeners() {
        if (this.boundLayer == null) {
            return;
        }

        // Font family
        this.fontFamilyCombo.setOnAction(e -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setFontFamily(this.fontFamilyCombo.getValue());
            }
        });

        // Font size
        this.fontSizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setFontSize(newVal.doubleValue());
            }
        });

        // Text color
        this.textColorPicker.setOnAction(e -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setTextColor(colorToHex(this.textColorPicker.getValue()));
            }
        });

        // Fill color
        this.fillColorPicker.setOnAction(e -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setFillColor(colorToHex(this.fillColorPicker.getValue()));
            }
        });

        // Width
        this.widthSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setWidth(newVal.doubleValue());
            }
        });

        // Height
        this.heightSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setHeight(newVal.doubleValue());
            }
        });

        // Rotation
        this.rotationSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setRotation(newVal.doubleValue());
            }
        });

        // Bold
        this.boldCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setBold(newVal);
            }
        });

        // Italic
        this.italicCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setItalic(newVal);
            }
        });

        // Underline
        this.underlineCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (!this.isUpdatingFromModel) {
                this.boundLayer.setUnderline(newVal);
            }
        });
    }

    /**
     * Clears the panel (called when no layer is selected).
     */
    public void clearPanel() {
        this.boundLayer = null;
        this.layerNameLabel.setText("No layer selected");
        this.fontFamilyCombo.setValue("System");
        this.fontSizeSlider.setValue(14);
        this.textColorPicker.setValue(javafx.scene.paint.Color.BLACK);
        this.fillColorPicker.setValue(javafx.scene.paint.Color.WHITE);
        this.widthSpinner.getValueFactory().setValue(100.0);
        this.heightSpinner.getValueFactory().setValue(100.0);
        this.rotationSlider.setValue(0);
        this.boldCheckBox.setSelected(false);
        this.italicCheckBox.setSelected(false);
        this.underlineCheckBox.setSelected(false);
    }

    /**
     * Converts a hex color string to JavaFX Color.
     */
    private javafx.scene.paint.Color hexToColor(String hex) {
        try {
            return javafx.scene.paint.Color.web(hex);
        } catch (Exception e) {
            return javafx.scene.paint.Color.BLACK;
        }
    }

    /**
     * Converts a JavaFX Color to hex string.
     */
    private String colorToHex(javafx.scene.paint.Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }
}
