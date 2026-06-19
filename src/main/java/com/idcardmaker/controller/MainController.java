package com.idcardmaker.controller;

import com.idcardmaker.model.DesignElementModel;
import com.idcardmaker.model.DesignTemplateModel;
import com.idcardmaker.design.ui.DesignWorkspacePane;
import com.idcardmaker.design.ui.PhotoCropDialog;
import com.idcardmaker.design.ui.TemplateGalleryCell;
import com.idcardmaker.design.service.TemplateDesignRenderer;
import com.idcardmaker.engine.BatchGenerationTask;
import com.idcardmaker.engine.TemplateLoaderEngine;
import com.idcardmaker.model.AppSettings;
import com.idcardmaker.model.CardRecord;
import com.idcardmaker.model.TemplateDocument;
import com.idcardmaker.model.TemplateElementType;
import com.idcardmaker.model.TemplateFieldDescriptor;
import com.idcardmaker.service.ConfigService;
import com.idcardmaker.service.ExcelService;
import com.idcardmaker.service.HistoryManager;
import com.idcardmaker.service.TemplateBinder;
import com.idcardmaker.service.TemplateRepository;
import com.idcardmaker.service.TemplateBinder.PhotoStyle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.embed.swing.SwingFXUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

public final class MainController {

    @FXML private TabPane modeTabs;

    // bulk mode
    @FXML private TableView<CardRecord> previewTable;
    @FXML private ComboBox<PhotoStyle> photoStyleBox;
    @FXML private Label bulkTemplateLabel;
    @FXML private Label excelLabel;
    @FXML private Label photoDirLabel;
    @FXML private Label outputDirLabel;
    @FXML private ProgressBar progressBar;
    @FXML private TextArea logArea;
    @FXML private Button batchButton;
    @FXML private Label statusLabel;

    // designer
    @FXML private ListView<Path> templateGalleryList;
    @FXML private StackPane designerHost;
    @FXML private Label selectedTypeLabel;
    @FXML private TextField designerXField;
    @FXML private TextField designerYField;
    @FXML private TextField designerWidthField;
    @FXML private TextField designerHeightField;
    @FXML private TextField designerTextField;
    @FXML private TextField designerBindingField;
    @FXML private TextField designerFontField;
    @FXML private TextField designerFontSizeField;
    @FXML private ColorPicker designerTextColorPicker;
    @FXML private ColorPicker designerFillColorPicker;
    @FXML private ColorPicker designerStrokeColorPicker;
    @FXML private TextField designerStrokeWidthField;
    @FXML private TextField designerRotateField;
    @FXML private TextField designerCanvasWidthField;
    @FXML private TextField designerCanvasHeightField;
    @FXML private ColorPicker designerBackgroundColorPicker;
    @FXML private CheckBox designerBoldBox;
    @FXML private CheckBox designerItalicBox;

    // manual mode
    @FXML private TextField manualNameField;
    @FXML private TextField manualAgeField;
    @FXML private TextField manualDobField;
    @FXML private TextField manualAddressField;
    @FXML private TextField manualContactField;
    @FXML private TextField manualBloodGroupField;
    @FXML private TextField manualEmployeeIdField;
    @FXML private StackPane singlePreviewHost;
    @FXML private ImageView manualPhotoPreview;
    @FXML private Label singleStatusLabel;

    private Stage stage;
    private ConfigService configService;
    private final TemplateLoaderEngine templateLoader = new TemplateLoaderEngine();
    private final ExcelService excelService = new ExcelService();
    private final TemplateBinder templateBinder = new TemplateBinder();
    private final HistoryManager<AppSettings> history = new HistoryManager<>(20, AppSettings::copy);
    private final TemplateRepository templateRepository = new TemplateRepository();
    private final TemplateDesignRenderer designRenderer = new TemplateDesignRenderer();
    private final PhotoCropDialog cropDialog = new PhotoCropDialog();

    private final ObservableList<CardRecord> records = FXCollections.observableArrayList();
    private DesignWorkspacePane designWorkspace;
    private TemplateDocument currentBulkTemplate;
    private Path photoDirectory;
    private Path outputDirectory;
    private Path currentBulkTemplateFile;
    private DesignTemplateModel activeDesignTemplate = createStarterTemplate();
    private Image singleCardPhoto;
    private final CardRecord manualRecord = new CardRecord();

    public void initialize(Stage stage, ConfigService configService) {
        this.stage = stage;
        this.configService = configService;

        photoStyleBox.setItems(FXCollections.observableArrayList(PhotoStyle.values()));
        photoStyleBox.getSelectionModel().select(PhotoStyle.ROUNDED_RECTANGLE);
        previewTable.setItems(records);
        previewTable.setPlaceholder(new Label("Load a template and spreadsheet to preview bulk data here."));

        designWorkspace = new DesignWorkspacePane();
        designWorkspace.setSelectionListener(this::onDesignerSelectionChanged);
        designWorkspace.setChangeListener(this::refreshDesignerPreview);
        designerHost.getChildren().setAll(designWorkspace);

        manualPhotoPreview.setPreserveRatio(true);
        manualPhotoPreview.setFitWidth(220);
        manualPhotoPreview.setFitHeight(220);

        templateGalleryList.setCellFactory(list -> new TemplateGalleryCell());
        templateGalleryList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                onLoadSelectedTemplate();
            }
        });

        setupManualBindings();
        setupDesignerBindings();

        AppSettings settings = configService.loadSettings();
        restoreSettings(settings);

        refreshTemplateGallery();
        if (activeDesignTemplate != null) {
            designWorkspace.setTemplate(activeDesignTemplate);
        }
        refreshDesignerPreview();
        refreshSingleCardPreview();

        stage.setOnCloseRequest(evt -> configService.saveSettings(captureSettings()));
        pushHistory();
    }

    @FXML
    private void onLoadBulkTemplate() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("FXML templates", "*.fxml"));
        var file = chooser.showOpenDialog(stage);
        if (file == null) return;

        try {
            currentBulkTemplate = templateLoader.load(file.toPath());
            currentBulkTemplateFile = file.toPath();
            bulkTemplateLabel.setText(file.getAbsolutePath());
            buildBulkPreviewTable();
            log("Loaded bulk template: " + file.getName());
            pushHistory();
        } catch (Exception ex) {
            showError("Template load failed", ex);
        }
    }

    @FXML
    private void onImportExcel() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel workbooks", "*.xlsx"));
        var file = chooser.showOpenDialog(stage);
        if (file == null) return;

        try {
            records.setAll(excelService.importRecords(file.toPath()));
            excelLabel.setText(file.getAbsolutePath());
            log("Imported " + records.size() + " record(s) from " + file.getName());
            pushHistory();
        } catch (Exception ex) {
            showError("Excel import failed", ex);
        }
    }

    @FXML
    private void onExportTemplate() {
        if (currentBulkTemplate == null) {
            showWarning("No template loaded", "Load a FXML template first.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel workbooks", "*.xlsx"));
        chooser.setInitialFileName("idcard_template.xlsx");
        var file = chooser.showSaveDialog(stage);
        if (file == null) return;

        try {
            excelService.exportEmptyTemplate(file.toPath(), currentBulkTemplate.getTextFieldIds());
            log("Exported empty spreadsheet template to " + file.getAbsolutePath());
        } catch (Exception ex) {
            showError("Template export failed", ex);
        }
    }

    @FXML
    private void onChoosePhotoDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        var dir = chooser.showDialog(stage);
        if (dir == null) return;
        photoDirectory = dir.toPath();
        photoDirLabel.setText(dir.getAbsolutePath());
        pushHistory();
    }

    @FXML
    private void onChooseOutputDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        var dir = chooser.showDialog(stage);
        if (dir == null) return;
        outputDirectory = dir.toPath();
        outputDirLabel.setText(dir.getAbsolutePath());
        pushHistory();
    }

    @FXML
    private void onBatchGenerate() {
        if (currentBulkTemplate == null || records.isEmpty()) {
            showWarning("Missing inputs", "Load both a bulk template and records before generating.");
            return;
        }
        if (outputDirectory == null) {
            showWarning("No output folder", "Choose a destination folder first.");
            return;
        }

        BatchGenerationTask task = new BatchGenerationTask(
                currentBulkTemplate,
                new ArrayList<>(records),
                photoDirectory,
                outputDirectory,
                photoStyleBox.getValue(),
                templateBinder
        );

        bindBulkTask(task);
        startTask(task, "idcard-batch-generator");
    }

    @FXML
    private void onUndo() {
        history.undo().ifPresent(this::restoreSettings);
    }

    @FXML
    private void onRedo() {
        history.redo().ifPresent(this::restoreSettings);
    }

    @FXML
    private void onRefreshTemplateGallery() {
        refreshTemplateGallery();
    }

    @FXML
    private void onDesignerAddRectangle() {
        designWorkspace.addElement(TemplateElementType.SHAPE_RECTANGLE);
        refreshDesignerPreview();
    }

    @FXML
    private void onDesignerAddCircle() {
        designWorkspace.addElement(TemplateElementType.SHAPE_CIRCLE);
        refreshDesignerPreview();
    }

    @FXML
    private void onDesignerAddLine() {
        designWorkspace.addElement(TemplateElementType.SHAPE_LINE);
        refreshDesignerPreview();
    }

    @FXML
    private void onDesignerAddText() {
        designWorkspace.addElement(TemplateElementType.STATIC_TEXT);
        refreshDesignerPreview();
    }

    @FXML
    private void onDesignerAddLogo() {
        designWorkspace.addElement(TemplateElementType.STATIC_IMAGE);
        refreshDesignerPreview();
    }

    @FXML
    private void onDesignerAddField() {
        DesignElementModel element = designWorkspace.addElement(TemplateElementType.DATA_FIELD);
        element.setBindingKey("name");
        element.setText("{name}");
        refreshDesignerPreview();
    }

    @FXML
    private void onDesignerAddProfileImage() {
        designWorkspace.addElement(TemplateElementType.PROFILE_IMAGE);
        refreshDesignerPreview();
    }

    @FXML
    private void onDeleteSelectedDesignerLayer() {
        designWorkspace.deleteSelected();
        showSelectedDesignerProperties(null);
        refreshDesignerPreview();
    }

    @FXML
    private void onApplyDesignerProperties() {
        DesignElementModel selected = designWorkspace.getSelectedElement();
        if (selected == null) {
            showWarning("No layer selected", "Click a layer on the canvas first.");
            return;
        }

        try {
            designWorkspace.applySelected(element -> {
                element.setX(parseDouble(designerXField.getText(), element.getX()));
                element.setY(parseDouble(designerYField.getText(), element.getY()));
                element.setWidth(parseDouble(designerWidthField.getText(), element.getWidth()));
                element.setHeight(parseDouble(designerHeightField.getText(), element.getHeight()));
                element.setText(designerTextField.getText());
                element.setBindingKey(designerBindingField.getText());
                element.setFontFamily(designerFontField.getText());
                element.setFontSize(parseDouble(designerFontSizeField.getText(), element.getFontSize()));
                element.setTextColor(toCss(designerTextColorPicker.getValue()));
                element.setFillColor(toCss(designerFillColorPicker.getValue()));
                element.setStrokeColor(toCss(designerStrokeColorPicker.getValue()));
                element.setStrokeWidth(parseDouble(designerStrokeWidthField.getText(), element.getStrokeWidth()));
                element.setRotate(parseDouble(designerRotateField.getText(), element.getRotate()));
                element.setBold(designerBoldBox.isSelected());
                element.setItalic(designerItalicBox.isSelected());
            });
            designWorkspace.setCanvasSize(parseDouble(designerCanvasWidthField.getText(), activeDesignTemplate.getCanvasWidth()),
                    parseDouble(designerCanvasHeightField.getText(), activeDesignTemplate.getCanvasHeight()));
            designWorkspace.setBackgroundColor(toCss(designerBackgroundColorPicker.getValue()));
            activeDesignTemplate = designWorkspace.snapshotTemplate();
            refreshDesignerPreview();
        } catch (Exception ex) {
            showError("Unable to update properties", ex);
        }
    }

    @FXML
    private void onLoadSelectedTemplate() {
        Path selected = templateGalleryList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No template selected", "Select a JSON template from the gallery first.");
            return;
        }
        loadDesignTemplate(selected);
    }

    @FXML
    private void onSaveTemplateJson() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON templates", "*.json"));
        chooser.setInitialFileName(safeFileName(activeDesignTemplate.getName()) + ".json");
        var file = chooser.showSaveDialog(stage);
        if (file == null) return;

        activeDesignTemplate = designWorkspace.snapshotTemplate();
        activeDesignTemplate.setName(stripExtension(file.getName()));
        templateRepository.save(activeDesignTemplate, file.toPath());
        log("Saved template JSON to " + file.getAbsolutePath());
        refreshTemplateGallery();
    }

    @FXML
    private void onUploadSinglePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image files", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif")
        );
        var file = chooser.showOpenDialog(stage);
        if (file == null) return;

        singleCardPhoto = new Image(file.toURI().toString(), false);
        manualPhotoPreview.setImage(singleCardPhoto);
        manualRecord.setField("idPhoto", file.getAbsolutePath());
        refreshSingleCardPreview();
    }

    @FXML
    private void onCropSinglePhoto() {
        if (singleCardPhoto == null) {
            showWarning("No image", "Upload a photo first.");
            return;
        }
        cropDialog.showAndCrop(stage, singleCardPhoto).ifPresent(cropped -> {
            singleCardPhoto = cropped;
            manualPhotoPreview.setImage(cropped);
            refreshSingleCardPreview();
            singleStatusLabel.setText("Photo cropped and ready.");
        });
    }

    @FXML
    private void onResetSinglePhoto() {
        singleCardPhoto = null;
        manualPhotoPreview.setImage(null);
        manualRecord.setField("idPhoto", "");
        refreshSingleCardPreview();
    }

    @FXML
    private void onExportSingleCard() {
        if (activeDesignTemplate == null) {
            showWarning("No template loaded", "Load or create a template first.");
            return;
        }
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select export folder");
        var dir = chooser.showDialog(stage);
        if (dir == null) return;
        Path targetDir = dir.toPath();

        Task<Path> exportTask = new Task<>() {
            @Override
            protected Path call() throws Exception {
                Files.createDirectories(targetDir);
                updateMessage("Rendering single-card snapshot...");
                WritableImage snapshot = snapshotSingleCard(3.0);
                String baseName = safeFileName(manualRecord.getIdValue().isBlank() ? manualRecord.getField("name") : manualRecord.getIdValue());
                if (baseName.isBlank()) {
                    baseName = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
                }
                Path outputFile = targetDir.resolve(baseName + ".png");
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);
                ImageIO.write(bufferedImage, "png", outputFile.toFile());
                return outputFile;
            }
        };

        exportTask.setOnRunning(evt -> singleStatusLabel.setText("Exporting high-resolution PNG..."));
        exportTask.setOnSucceeded(evt -> {
            Path output = exportTask.getValue();
            singleStatusLabel.setText("Saved: " + output.getFileName());
            log("Single card exported to " + output.toAbsolutePath());
        });
        exportTask.setOnFailed(evt -> showError("Export failed", exportTask.getException()));
        startTask(exportTask, "single-card-export");
    }

    private void buildBulkPreviewTable() {
        previewTable.getColumns().clear();
        if (currentBulkTemplate == null) return;

        for (TemplateFieldDescriptor field : currentBulkTemplate.getTextFields()) {
            TableColumn<CardRecord, String> column = new TableColumn<>(field.fxId());
            column.setCellValueFactory(cell -> cell.getValue().fieldProperty(field.fxId()));
            column.setPrefWidth(180);
            previewTable.getColumns().add(column);
        }
    }

    private void setupDesignerBindings() {
        Runnable refresh = this::refreshDesignerPreview;
        designerCanvasWidthField.textProperty().addListener((obs, old, val) -> refresh.run());
        designerCanvasHeightField.textProperty().addListener((obs, old, val) -> refresh.run());
        designerBackgroundColorPicker.valueProperty().addListener((obs, old, val) -> refresh.run());
    }

    private void setupManualBindings() {
        manualNameField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("name", val);
            refreshSingleCardPreview();
        });
        manualAgeField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("age", val);
            refreshSingleCardPreview();
        });
        manualDobField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("dob", val);
            refreshSingleCardPreview();
        });
        manualAddressField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("address", val);
            refreshSingleCardPreview();
        });
        manualContactField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("contact", val);
            refreshSingleCardPreview();
        });
        manualBloodGroupField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("bloodGroup", val);
            refreshSingleCardPreview();
        });
        manualEmployeeIdField.textProperty().addListener((obs, old, val) -> {
            manualRecord.setField("employeeId", val);
            refreshSingleCardPreview();
        });
    }

    private void refreshTemplateGallery() {
        templateGalleryList.setItems(FXCollections.observableArrayList(templateRepository.listTemplates()));
    }

    private void loadDesignTemplate(Path file) {
        try {
            activeDesignTemplate = templateRepository.load(file);
            designWorkspace.setTemplate(activeDesignTemplate);
            singleStatusLabel.setText("Loaded template: " + file.getFileName());
            refreshDesignerPreview();
            refreshSingleCardPreview();
            log("Loaded design template: " + file.getFileName());
        } catch (Exception ex) {
            showError("Template load failed", ex);
        }
    }

    private void refreshDesignerPreview() {
        if (designWorkspace == null) return;
        activeDesignTemplate = designWorkspace.snapshotTemplate();
        designerCanvasWidthField.setText(String.valueOf((int) activeDesignTemplate.getCanvasWidth()));
        designerCanvasHeightField.setText(String.valueOf((int) activeDesignTemplate.getCanvasHeight()));
        designerBackgroundColorPicker.setValue(Color.web(activeDesignTemplate.getBackgroundColor()));
    }

    private void refreshSingleCardPreview() {
        if (singlePreviewHost == null) return;
        Pane preview = designRenderer.createPreview(activeDesignTemplate, manualRecord, singleCardPhoto);
        preview.setUserData("single-preview-root");
        singlePreviewHost.getChildren().setAll(preview);
        singleStatusLabel.setText("Live preview updated.");
    }

    private void onDesignerSelectionChanged(DesignElementModel element) {
        showSelectedDesignerProperties(element);
    }

    private void showSelectedDesignerProperties(DesignElementModel element) {
        if (element == null) {
            selectedTypeLabel.setText("None");
            designerXField.clear();
            designerYField.clear();
            designerWidthField.clear();
            designerHeightField.clear();
            designerTextField.clear();
            designerBindingField.clear();
            designerFontField.clear();
            designerFontSizeField.clear();
            designerStrokeWidthField.clear();
            designerRotateField.clear();
            designerBoldBox.setSelected(false);
            designerItalicBox.setSelected(false);
            return;
        }

        selectedTypeLabel.setText(element.getType().name());
        designerXField.setText(format(element.getX()));
        designerYField.setText(format(element.getY()));
        designerWidthField.setText(format(element.getWidth()));
        designerHeightField.setText(format(element.getHeight()));
        designerTextField.setText(element.getText());
        designerBindingField.setText(element.getBindingKey());
        designerFontField.setText(element.getFontFamily());
        designerFontSizeField.setText(format(element.getFontSize()));
        designerTextColorPicker.setValue(Color.web(element.getTextColor()));
        designerFillColorPicker.setValue(Color.web(element.getFillColor()));
        designerStrokeColorPicker.setValue(Color.web(element.getStrokeColor()));
        designerStrokeWidthField.setText(format(element.getStrokeWidth()));
        designerRotateField.setText(format(element.getRotate()));
        designerBoldBox.setSelected(element.isBold());
        designerItalicBox.setSelected(element.isItalic());
    }

    private WritableImage snapshotSingleCard(double scale) throws InterruptedException {
        AtomicReference<WritableImage> imageRef = new AtomicReference<>();
        AtomicReference<RuntimeException> errorRef = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            try {
                Pane root = designRenderer.createPreview(activeDesignTemplate, manualRecord, singleCardPhoto);
                root.applyCss();
                root.layout();
                SnapshotParameters params = new SnapshotParameters();
                params.setTransform(new Scale(scale, scale));
                double width = Math.max(1.0, root.prefWidth(-1));
                double height = Math.max(1.0, root.prefHeight(-1));
                WritableImage output = new WritableImage((int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
                imageRef.set(root.snapshot(params, output));
            } catch (RuntimeException ex) {
                errorRef.set(ex);
            } finally {
                latch.countDown();
            }
        });

        latch.await();
        if (errorRef.get() != null) {
            throw errorRef.get();
        }
        return imageRef.get();
    }

    private void bindBulkTask(Task<?> task) {
        progressBar.progressProperty().bind(task.progressProperty());
        batchButton.disableProperty().bind(task.runningProperty());
        task.messageProperty().addListener((obs, old, msg) -> log(msg));
        task.setOnSucceeded(e -> {
            progressBar.progressProperty().unbind();
            batchButton.disableProperty().unbind();
            progressBar.setProgress(0);
            log("Batch generation completed.");
            statusLabel.setText("Bulk generation complete.");
        });
        task.setOnFailed(e -> {
            progressBar.progressProperty().unbind();
            batchButton.disableProperty().unbind();
            showError("Bulk generation failed", task.getException() == null ? "Unknown error" : task.getException().getMessage());
        });
    }

    private void startTask(Task<?> task, String threadName) {
        Thread worker = new Thread(task, threadName);
        worker.setDaemon(true);
        worker.start();
    }

    private void restoreSettings(AppSettings settings) {
        if (settings == null) return;
        if (settings.getLastTemplatePath() != null) bulkTemplateLabel.setText(settings.getLastTemplatePath());
        if (settings.getLastExcelPath() != null) excelLabel.setText(settings.getLastExcelPath());
        if (settings.getLastPhotoDirectory() != null) photoDirLabel.setText(settings.getLastPhotoDirectory());
        if (settings.getLastOutputDirectory() != null) outputDirLabel.setText(settings.getLastOutputDirectory());
        if (settings.getPhotoStyle() != null) photoStyleBox.getSelectionModel().select(settings.getPhotoStyle());
    }

    private AppSettings captureSettings() {
        AppSettings settings = new AppSettings();
        settings.setLastTemplatePath(bulkTemplateLabel.getText());
        settings.setLastExcelPath(excelLabel.getText());
        settings.setLastPhotoDirectory(photoDirLabel.getText());
        settings.setLastOutputDirectory(outputDirLabel.getText());
        settings.setPhotoStyle(photoStyleBox.getValue());
        return settings;
    }

    private void pushHistory() {
        history.push(captureSettings());
        configService.saveSettings(captureSettings());
    }

    private void log(String message) {
        if (message == null || message.isBlank()) return;
        Platform.runLater(() -> logArea.appendText(message + System.lineSeparator()));
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    private void showError(String title, Exception ex) {
        showError(title, ex == null ? "Unknown error" : ex.getMessage());
    }

    private void showError(String title, Throwable throwable) {
        showError(title, throwable == null ? "Unknown error" : throwable.getMessage());
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    private double parseDouble(String text, double fallback) {
        try {
            if (text == null || text.isBlank()) return fallback;
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String format(double value) {
        if (Math.rint(value) == value) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private String toCss(Color color) {
        return color == null ? "#000000" : String.format(Locale.ROOT, "#%02x%02x%02x", (int) Math.round(color.getRed() * 255), (int) Math.round(color.getGreen() * 255), (int) Math.round(color.getBlue() * 255));
    }

    private String safeFileName(String value) {
        if (value == null || value.isBlank()) return "card";
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return normalized.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private String stripExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    private DesignTemplateModel createStarterTemplate() {
        DesignTemplateModel template = new DesignTemplateModel();
        template.setName("Standard_Employee_Template");
        template.setCanvasWidth(1016);
        template.setCanvasHeight(638);
        template.setBackgroundColor("#ffffff");

        DesignElementModel background = new DesignElementModel();
        background.setType(TemplateElementType.BACKGROUND_BLOCK);
        background.setX(0);
        background.setY(0);
        background.setWidth(1016);
        background.setHeight(638);
        background.setFillColor("#f8fafc");
        background.setStrokeColor("#f8fafc");

        DesignElementModel header = new DesignElementModel();
        header.setType(TemplateElementType.STATIC_TEXT);
        header.setX(60);
        header.setY(36);
        header.setWidth(520);
        header.setHeight(60);
        header.setText("ORGANIZATION NAME");
        header.setFontSize(28);
        header.setBold(true);
        header.setTextColor("#0f172a");

        DesignElementModel photo = new DesignElementModel();
        photo.setType(TemplateElementType.PROFILE_IMAGE);
        photo.setX(64);
        photo.setY(128);
        photo.setWidth(180);
        photo.setHeight(220);
        photo.setText("PROFILE PHOTO");
        photo.setFillColor("#ffffff");
        photo.setStrokeColor("#2563eb");
        photo.setStrokeWidth(2);
        photo.setArcWidth(18);
        photo.setArcHeight(18);

        DesignElementModel name = new DesignElementModel();
        name.setType(TemplateElementType.DATA_FIELD);
        name.setX(300);
        name.setY(140);
        name.setWidth(560);
        name.setHeight(46);
        name.setText("{name}");
        name.setBindingKey("name");
        name.setFontSize(24);
        name.setBold(true);

        DesignElementModel id = new DesignElementModel();
        id.setType(TemplateElementType.DATA_FIELD);
        id.setX(300);
        id.setY(198);
        id.setWidth(420);
        id.setHeight(38);
        id.setText("{employeeId}");
        id.setBindingKey("employeeId");

        DesignElementModel address = new DesignElementModel();
        address.setType(TemplateElementType.DATA_FIELD);
        address.setX(300);
        address.setY(246);
        address.setWidth(620);
        address.setHeight(68);
        address.setText("{address}");
        address.setBindingKey("address");
        address.setFontSize(18);

        DesignElementModel footerLine = new DesignElementModel();
        footerLine.setType(TemplateElementType.SHAPE_LINE);
        footerLine.setX(60);
        footerLine.setY(520);
        footerLine.setWidth(896);
        footerLine.setHeight(0);
        footerLine.setStrokeColor("#cbd5e1");
        footerLine.setStrokeWidth(2);

        template.getElements().add(background);
        template.getElements().add(header);
        template.getElements().add(photo);
        template.getElements().add(name);
        template.getElements().add(id);
        template.getElements().add(address);
        template.getElements().add(footerLine);
        return template;
    }
}
