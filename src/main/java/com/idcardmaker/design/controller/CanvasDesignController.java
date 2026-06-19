package com.idcardmaker.design.controller;

import com.idcardmaker.design.model.CardLayer;
import com.idcardmaker.design.model.LayerType;
import com.idcardmaker.design.model.TemplateModel;
import com.idcardmaker.design.canvas.DesignCanvas;
import com.idcardmaker.design.persistence.DynamicFormBuilder;
import com.idcardmaker.design.persistence.TemplateSerializer;
import com.idcardmaker.design.export.PropertiesPanel;
import com.idcardmaker.design.export.SnapshotExporter;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * CanvasDesignController is the main controller for the ID card design workspace.
 * 
 * This controller orchestrates all components:
 * - DesignCanvas: Interactive card editing
 * - PropertiesPanel: Layer property editing
 * - DynamicFormBuilder: User input form generation
 * - TemplateSerializer: JSON persistence
 * - SnapshotExporter: Image export at 300 DPI
 * 
 * Architecture:
 *   [DesignCanvas] <-- [Layer Model] <-- [Template Model]
 *   [PropertiesPanel] <-- [Selected Layer]
 *   [FormPanel] <-- [Template Model Dynamic Fields]
 * 
 * Data Flow:
 *   1. Load Template JSON -> Populate DesignCanvas with layers
 *   2. Click Layer -> PropertiesPanel shows properties
 *   3. Edit Properties -> Update CardLayer model -> Update canvas visuals
 *   4. Fill Form -> Update CardLayer values -> See real-time preview
 *   5. Export -> Render canvas to 300 DPI PNG
 * 
 * Usage:
 *   CanvasDesignController controller = new CanvasDesignController(stage);
 *   controller.showDesignWorkspace();
 */
public class CanvasDesignController {

    // ===== CORE COMPONENTS =====
    private final Stage primaryStage;
    private DesignCanvas designCanvas;
    private PropertiesPanel propertiesPanel;
    private DynamicFormBuilder formBuilder;
    private TemplateSerializer templateSerializer;
    private SnapshotExporter snapshotExporter;

    // ===== MODEL STATE =====
    private TemplateModel currentTemplate;

    // ===== UI CONTROLS =====
    private BorderPane rootLayout;
    private VBox leftPanel;
    private ScrollPane canvasScrollPane;
    private VBox rightPanel;
    private Label templateNameLabel;
    private TextArea templateJSONDisplay;

    /**
     * Constructor initializes the controller with a primary stage reference.
     * 
     * @param primaryStage The JavaFX Stage for the application window
     */
    public CanvasDesignController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.initializeComponents();
    }

    /**
     * Initializes all core components.
     */
    private void initializeComponents() {
        this.designCanvas = new DesignCanvas(350, 540); // CR80 standard
        this.propertiesPanel = new PropertiesPanel();
        this.formBuilder = new DynamicFormBuilder();
        this.templateSerializer = new TemplateSerializer();
        this.snapshotExporter = new SnapshotExporter();
        this.currentTemplate = new TemplateModel("Untitled Template");
    }

    /**
     * Builds and shows the complete design workspace UI.
     */
    public void showDesignWorkspace() {
        this.rootLayout = new BorderPane();

        // Build all UI sections
        this.rootLayout.setTop(buildMenuBar());
        this.rootLayout.setLeft(buildLeftPanel());
        this.rootLayout.setCenter(buildCenterPanel());
        this.rootLayout.setRight(buildRightPanel());
        this.rootLayout.setBottom(buildStatusBar());

        // Create scene and show
        javafx.scene.Scene scene = new javafx.scene.Scene(this.rootLayout, 1400, 800);
        this.primaryStage.setTitle("ID Card Designer - Canvas Editor");
        this.primaryStage.setScene(scene);
        this.primaryStage.show();

        // Setup canvas callbacks
        setupCanvasCallbacks();
    }

    /**
     * Builds the top menu bar.
     */
    private MenuBar buildMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File Menu
        Menu fileMenu = new Menu("File");
        MenuItem newTemplate = new MenuItem("New Template");
        newTemplate.setOnAction(e -> createNewTemplate());
        MenuItem openTemplate = new MenuItem("Open Template...");
        openTemplate.setOnAction(e -> openTemplate());
        MenuItem saveTemplate = new MenuItem("Save Template...");
        saveTemplate.setOnAction(e -> saveTemplate());
        fileMenu.getItems().addAll(newTemplate, new SeparatorMenuItem(), openTemplate, saveTemplate);

        // Edit Menu
        Menu editMenu = new Menu("Edit");
        MenuItem addField = new MenuItem("Add Custom Field...");
        addField.setOnAction(e -> addCustomField());
        MenuItem addShape = new MenuItem("Add Shape...");
        addShape.setOnAction(e -> showAddShapeDialog());
        editMenu.getItems().addAll(addField, new SeparatorMenuItem(), addShape);

        // Export Menu
        Menu exportMenu = new Menu("Export");
        MenuItem exportPNG = new MenuItem("Export as PNG...");
        exportPNG.setOnAction(e -> exportCardImage());
        MenuItem viewJSON = new MenuItem("View Template JSON");
        viewJSON.setOnAction(e -> displayTemplateJSON());
        exportMenu.getItems().addAll(exportPNG, new SeparatorMenuItem(), viewJSON);

        // Help Menu
        Menu helpMenu = new Menu("Help");
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().add(about);

        menuBar.getMenus().addAll(fileMenu, editMenu, exportMenu, helpMenu);
        return menuBar;
    }

    /**
     * Builds the left panel (input form and layer list).
     */
    private VBox buildLeftPanel() {
        this.leftPanel = new VBox(10);
        this.leftPanel.setStyle("-fx-padding: 10px; -fx-border-color: #E5E7EB; -fx-border-right: 1;");
        this.leftPanel.setPrefWidth(300);

        // Template name display
        this.templateNameLabel = new Label("Template: Untitled");
        this.templateNameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.leftPanel.getChildren().add(this.templateNameLabel);

        // Form builder section
        Label formTitle = new Label("Form Fields");
        formTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #374151;");
        this.leftPanel.getChildren().add(formTitle);

        // Scrollable form panel
        ScrollPane formScroll = new ScrollPane();
        formScroll.setFitToWidth(true);
        formScroll.setPrefHeight(300);
        VBox formContent = this.formBuilder.buildForm(this.currentTemplate);
        formScroll.setContent(formContent);
        this.leftPanel.getChildren().add(formScroll);

        VBox.setVgrow(formScroll, Priority.ALWAYS);
        return this.leftPanel;
    }

    /**
     * Builds the center panel (canvas editor).
     */
    private BorderPane buildCenterPanel() {
        BorderPane centerPanel = new BorderPane();

        // Wrap canvas in scroll pane for zooming/panning
        this.canvasScrollPane = new ScrollPane(this.designCanvas);
        this.canvasScrollPane.setStyle("-fx-padding: 10px;");
        this.canvasScrollPane.setPannable(true);
        this.canvasScrollPane.setFitToWidth(false);
        this.canvasScrollPane.setFitToHeight(false);

        centerPanel.setCenter(this.canvasScrollPane);

        // Layer information at bottom
        HBox layerInfo = new HBox(10);
        layerInfo.setStyle("-fx-padding: 5px; -fx-border-color: #E5E7EB; -fx-border-top: 1;");
        Label layerInfoLabel = new Label("Click a layer to edit its properties");
        layerInfoLabel.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 10px;");
        layerInfo.getChildren().add(layerInfoLabel);

        centerPanel.setBottom(layerInfo);

        return centerPanel;
    }

    /**
     * Builds the right panel (properties editor).
     */
    private VBox buildRightPanel() {
        this.rightPanel = new VBox(10);
        this.rightPanel.setStyle("-fx-padding: 10px; -fx-border-color: #E5E7EB; -fx-border-left: 1;");
        this.rightPanel.setPrefWidth(300);

        Label propertiesTitle = new Label("Layer Properties");
        propertiesTitle.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        this.rightPanel.getChildren().addAll(propertiesTitle, this.propertiesPanel);

        VBox.setVgrow(this.propertiesPanel, Priority.ALWAYS);
        return this.rightPanel;
    }

    /**
     * Builds the status bar at the bottom.
     */
    private HBox buildStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setStyle("-fx-padding: 5px 10px; -fx-border-color: #E5E7EB; -fx-border-top: 1; -fx-background-color: #F9FAFB;");

        Label statusLabel = new Label("Ready");
        statusLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #6B7280;");

        Button helpButton = new Button("Help");
        helpButton.setStyle("-fx-padding: 5px 10px; -fx-font-size: 10px;");
        helpButton.setOnAction(e -> showHelpDialog());

        statusBar.getChildren().addAll(statusLabel, new Separator(), new Region(), helpButton);
        HBox.setHgrow(statusLabel, Priority.ALWAYS);

        return statusBar;
    }

    /**
     * Creates a new empty template.
     */
    private void createNewTemplate() {
        this.currentTemplate = new TemplateModel("New Template");
        this.designCanvas.clearCanvas();
        this.propertiesPanel.clearPanel();
        this.templateNameLabel.setText("Template: New Template");
        showInfoDialog("New Template", "Created a new blank template. Add fields and shapes to begin.");
    }

    /**
     * Opens a template from JSON file.
     */
    private void openTemplate() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Template");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Templates", "*.json")
        );

        File selectedFile = fileChooser.showOpenDialog(this.primaryStage);
        if (selectedFile != null) {
            try {
                this.currentTemplate = this.templateSerializer.loadTemplate(selectedFile.getAbsolutePath());
                this.designCanvas.clearCanvas();

                // Load all layers onto canvas
                for (CardLayer layer : this.currentTemplate.getLayers()) {
                    this.designCanvas.loadCardLayer(layer);
                }

                this.templateNameLabel.setText("Template: " + this.currentTemplate.getTemplateName());

                // Refresh form builder
                VBox formContent = this.formBuilder.buildForm(this.currentTemplate);
                ScrollPane formScroll = (ScrollPane) this.leftPanel.getChildren().get(2);
                formScroll.setContent(formContent);

                showInfoDialog("Template Loaded", "Successfully loaded: " + selectedFile.getName());
            } catch (IOException e) {
                showErrorDialog("Load Failed", "Failed to load template: " + e.getMessage());
            }
        }
    }

    /**
     * Saves the current template to JSON file.
     */
    private void saveTemplate() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Template");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Templates", "*.json")
        );
        fileChooser.setInitialFileName(this.currentTemplate.getTemplateName() + ".json");

        File selectedFile = fileChooser.showSaveDialog(this.primaryStage);
        if (selectedFile != null) {
            try {
                this.templateSerializer.saveTemplate(this.currentTemplate, selectedFile.getAbsolutePath());
                showInfoDialog("Template Saved", "Successfully saved to: " + selectedFile.getName());
            } catch (IOException e) {
                showErrorDialog("Save Failed", "Failed to save template: " + e.getMessage());
            }
        }
    }

    /**
     * Adds a new custom field (DYNAMIC_FIELD) to the template.
     */
    private void addCustomField() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Custom Field");
        dialog.setHeaderText("Enter field label name");
        dialog.setContentText("Field Name:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().isBlank()) {
            String fieldName = result.get();

            // Create new CardLayer as DYNAMIC_FIELD
            CardLayer newField = new CardLayer(fieldName, LayerType.DYNAMIC_FIELD);
            newField.setLayoutX(this.currentTemplate.getCanvasWidth() / 2.0 - 75);
            newField.setLayoutY(this.currentTemplate.getCanvasHeight() / 2.0 - 20);
            newField.setWidth(150);
            newField.setHeight(40);

            // Add to template and canvas
            this.currentTemplate.addLayer(newField);
            this.designCanvas.loadCardLayer(newField);

            // Update form
            VBox formContent = this.formBuilder.buildForm(this.currentTemplate);
            ScrollPane formScroll = (ScrollPane) this.leftPanel.getChildren().get(2);
            formScroll.setContent(formContent);

            // Re-setup callbacks for new elements
            setupCanvasCallbacks();
        }
    }

    /**
     * Shows dialog to add a shape to the template.
     */
    private void showAddShapeDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Shape");
        dialog.setHeaderText("Select shape type");

        ButtonType rectangleBtn = new ButtonType("Rectangle", ButtonBar.ButtonData.OK_DONE);
        ButtonType circleBtn = new ButtonType("Circle", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().addAll(rectangleBtn, circleBtn, cancelBtn);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent()) {
            if (result.get() == rectangleBtn) {
                addShapeToTemplate(LayerType.SHAPE_RECTANGLE, "Rectangle");
            } else if (result.get() == circleBtn) {
                addShapeToTemplate(LayerType.SHAPE_CIRCLE, "Circle");
            }
        }
    }

    /**
     * Adds a shape to the template.
     */
    private void addShapeToTemplate(LayerType shapeType, String shapeName) {
        CardLayer shape = new CardLayer(shapeName, shapeType);
        shape.setLayoutX(this.currentTemplate.getCanvasWidth() / 2.0 - 50);
        shape.setLayoutY(this.currentTemplate.getCanvasHeight() / 2.0 - 50);
        shape.setWidth(100);
        shape.setHeight(100);
        shape.setFillColor("#3B82F6");
        shape.setStrokeColor("#1E40AF");
        shape.setStrokeWidth(2.0);

        this.currentTemplate.addLayer(shape);
        this.designCanvas.loadCardLayer(shape);
        setupCanvasCallbacks();
    }

    /**
     * Exports the current card design as a PNG image at 300 DPI quality.
     */
    private void exportCardImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Card Image");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PNG Images", "*.png")
        );
        fileChooser.setInitialFileName("card_output.png");

        File selectedFile = fileChooser.showSaveDialog(this.primaryStage);
        if (selectedFile != null) {
            try {
                this.snapshotExporter.exportNodeToPNG(this.designCanvas, selectedFile.getAbsolutePath());
                showInfoDialog("Export Successful", "Card exported to: " + selectedFile.getName() + 
                        "\n\nResolution: 300 DPI (3x scale)\nFormat: PNG");
            } catch (IOException e) {
                showErrorDialog("Export Failed", "Failed to export image: " + e.getMessage());
            }
        }
    }

    /**
     * Displays the current template as formatted JSON.
     */
    private void displayTemplateJSON() {
        try {
            String json = this.templateSerializer.templateToJson(this.currentTemplate);
            
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Template JSON");
            dialog.setHeaderText("Current Template Structure");

            TextArea textArea = new TextArea(json);
            textArea.setWrapText(true);
            textArea.setEditable(false);
            textArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px;");

            ScrollPane scrollPane = new ScrollPane(textArea);
            scrollPane.setPrefSize(600, 400);

            dialog.getDialogPane().setContent(scrollPane);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

            dialog.showAndWait();
        } catch (Exception e) {
            showErrorDialog("JSON Display Failed", e.getMessage());
        }
    }

    /**
     * Sets up callbacks for canvas interactions.
     */
    private void setupCanvasCallbacks() {
        // When a layer is selected, update properties panel
        this.designCanvas.setOnLayerSelected(selectedLayer -> {
            this.propertiesPanel.bindLayer(selectedLayer);
        });

        // When a layer is modified (dragged), update template
        this.designCanvas.setOnLayerModified(modifiedLayer -> {
            CardLayer templateLayer = this.currentTemplate.getLayerById(modifiedLayer.getId());
            if (templateLayer != null) {
                templateLayer.setLayoutX(modifiedLayer.getLayoutX());
                templateLayer.setLayoutY(modifiedLayer.getLayoutY());
            }
        });
    }

    // ===== DIALOG HELPERS =====

    private void showInfoDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showErrorDialog(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showAboutDialog() {
        showInfoDialog("About ID Card Designer",
                "ID Card Designer v1.0\n" +
                "A flexible, professional canvas-based ID card design tool.\n\n" +
                "Features:\n" +
                "- Dynamic custom field support\n" +
                "- Drag-and-drop layout editor\n" +
                "- JSON template persistence\n" +
                "- 300 DPI image export\n\n" +
                "© 2024 ID Card Maker");
    }

    private void showHelpDialog() {
        showInfoDialog("Help",
                "ID Card Designer - Quick Start\n\n" +
                "1. Create Fields:\n" +
                "   Edit → Add Custom Field\n\n" +
                "2. Position Elements:\n" +
                "   Click and drag items on the canvas\n\n" +
                "3. Edit Properties:\n" +
                "   Select an item and use the Properties panel\n\n" +
                "4. Fill Form Data:\n" +
                "   Enter values in the left panel form\n\n" +
                "5. Export:\n" +
                "   Export → Export as PNG (300 DPI)");
    }
}
