# Canvas Editor Integration Guide

## Quick Start

### 1. Basic Template Creation

```java
// Create a new template
TemplateModel template = new TemplateModel("My_Design");

// Add a custom field
CardLayer field = new CardLayer("Full Name", LayerType.DYNAMIC_FIELD);
field.setWidth(200);
field.setHeight(40);
field.setFontSize(16);
template.addLayer(field);

// Save to JSON
TemplateSerializer serializer = new TemplateSerializer();
serializer.saveTemplate(template, "templates/My_Design.json");
```

### 2. Load and Edit in Canvas

```java
// Launch editor
CanvasDesignController controller = new CanvasDesignController(primaryStage);
controller.showDesignWorkspace();

// User can then:
// - File → Open Template → select "templates/My_Design.json"
// - Click layers to select
// - Edit properties in right panel
// - Drag to reposition
// - Fill form on left side
// - Export → Export as PNG (300 DPI)
```

### 3. Complete Workflow Example

```java
// STEP 1: Define template structure programmatically
TemplateModel school = new TemplateModel("Student_ID_2024");
school.setBackgroundColor("#FFFFFF");

// Background rectangle
CardLayer bg = new CardLayer("Background", LayerType.SHAPE_RECTANGLE);
bg.setWidth(350);
bg.setHeight(540);
bg.setFillColor("#E8F4F8");
school.addLayer(bg);

// Logo
CardLayer logo = new CardLayer("Logo", LayerType.STATIC_IMAGE);
logo.setLayoutX(125);
logo.setLayoutY(20);
logo.setWidth(100);
logo.setHeight(100);
logo.setValue("images/school_logo.png");
school.addLayer(logo);

// Title
CardLayer title = new CardLayer("STUDENT ID", LayerType.STATIC_TEXT);
title.setLayoutX(25);
title.setLayoutY(140);
title.setWidth(300);
title.setHeight(30);
title.setValue("STUDENT IDENTIFICATION CARD");
title.setFontSize(18);
title.setBold(true);
school.addLayer(title);

// Dynamic fields
CardLayer[] fields = {
    new CardLayer("Name", LayerType.DYNAMIC_FIELD),
    new CardLayer("ID Number", LayerType.DYNAMIC_FIELD),
    new CardLayer("Grade", LayerType.DYNAMIC_FIELD),
    new CardLayer("Year", LayerType.DYNAMIC_FIELD)
};

int yPos = 190;
for (CardLayer field : fields) {
    field.setLayoutX(25);
    field.setLayoutY(yPos);
    field.setWidth(300);
    field.setHeight(35);
    field.setFontSize(14);
    school.addLayer(field);
    yPos += 45;
}

// STEP 2: Save template as JSON
TemplateSerializer serializer = new TemplateSerializer();
serializer.saveTemplate(school, "templates/Student_ID_2024.json");

// STEP 3: Load in editor UI
CanvasDesignController editor = new CanvasDesignController(primaryStage);
editor.showDesignWorkspace();
// User: File → Open Template → Student_ID_2024.json

// STEP 4: User can now:
// - Visually adjust element positions and sizes
// - Change colors, fonts, text alignment
// - Fill form fields with student data
// - Export as high-quality PNG

// STEP 5: Export programmatically
SnapshotExporter exporter = new SnapshotExporter();
exporter.exportNodeToPNG(designCanvas, "output/student_001.png");
```

## Component Interaction Flows

### Flow 1: User Adds a Custom Field

```
User clicks: Edit → Add Custom Field
    ↓
Dialog prompts: "Enter field label name"
    ↓
User types: "Employee Department"
    ↓
CanvasDesignController.addCustomField()
    ↓
Creates: CardLayer("Employee Department", DYNAMIC_FIELD)
    ↓
Adds to: currentTemplate.addLayer(newField)
    ↓
Renders: designCanvas.loadCardLayer(newField)
    ↓
Refreshes: formBuilder.buildForm(currentTemplate)
    ↓
User can now:
  • Click to select on canvas
  • Edit position/size/properties
  • Fill value in form
```

### Flow 2: User Edits Layer Properties

```
User clicks on canvas layer
    ↓
DesignCanvas.handleNodeClicked(event)
    ↓
Calls: canvas.setOnLayerSelected(selectedLayer)
    ↓
CanvasDesignController receives: selectedLayer
    ↓
Calls: propertiesPanel.bindLayer(selectedLayer)
    ↓
PropertiesPanel:
  • Shows current font: ComboBox.setValue(layer.fontFamily)
  • Shows current size: Slider.setValue(layer.fontSize)
  • Shows current color: ColorPicker.setValue(color)
  • etc.
    ↓
User adjusts: Font size slider to 20
    ↓
PropertiesPanel slider listener fires
    ↓
Updates: boundLayer.setFontSize(20.0)
    ↓
DesignCanvas visual updates immediately
    ↓
TemplateModel layer also updated
```

### Flow 3: User Exports Card

```
User clicks: Export → Export as PNG
    ↓
FileChooser dialog appears
    ↓
User selects: "C:\Output\card_001.png"
    ↓
CanvasDesignController.exportCardImage()
    ↓
Calls: snapshotExporter.exportNodeToPNG(
         designCanvas,
         "C:\\Output\\card_001.png"
       )
    ↓
SnapshotExporter:
  • Creates SnapshotParameters
  • Sets transform: Scale(3.0, 3.0)  [3x scale = 300 DPI]
  • Calls: designCanvas.snapshot(parameters)
  • Converts: WritableImage → BufferedImage
  • Writes: ImageIO.write(buffer, "png", file)
    ↓
PNG file created with:
  • 1050 x 1620 pixels (350*3 x 540*3)
  • 300 DPI equivalent quality
  • Crisp text and sharp graphics
```

## Architecture Dependencies

### Model Layer (No UI)

```
CardLayer
  ├─ LayerType (enum)
  └─ (Serializable to JSON)

TemplateModel
  ├─ List<CardLayer>
  ├─ metadata (width, height, etc.)
  └─ (Serializable to JSON)
```

### Persistence Layer (No UI)

```
TemplateSerializer (Jackson-based)
  ├─ saveTemplate() → JSON file
  ├─ loadTemplate() ← JSON file
  ├─ templateToJson() → String
  └─ jsonToTemplate() ← String
```

### Canvas Layer (Interactive)

```
DesignCanvas extends AnchorPane
  ├─ loadCardLayer(CardLayer) → JavaFX Node
  ├─ Selection handling
  ├─ Layer-to-Model synchronization
  ├─ NodeDragger (drag/drop utility)
  └─ Callbacks:
      ├─ onLayerSelected
      └─ onLayerModified
```

### UI Components Layer

```
PropertiesPanel extends VBox
  ├─ Font controls
  ├─ Color controls
  ├─ Size/position controls
  └─ Binds to selected CardLayer

DynamicFormBuilder
  ├─ Analyzes template structure
  ├─ Creates TextField for each DYNAMIC_FIELD
  ├─ Two-way binding to CardLayer
  └─ Form validation

CanvasDesignController (Orchestrator)
  ├─ Manages UI layout
  ├─ Coordinates component interactions
  ├─ Handles user events
  ├─ Manages template lifecycle
  └─ File I/O operations
```

### Export Layer

```
SnapshotExporter (Independent)
  ├─ exportNodeToPNG(Node, path, scale)
  ├─ exportNodeToJPEG(Node, path, scale)
  ├─ 3x scale for 300 DPI
  └─ Supports custom scales
```

## Key Design Patterns

### 1. MVC Pattern

- **Model:** CardLayer, TemplateModel
- **View:** DesignCanvas, PropertiesPanel, DynamicFormBuilder
- **Controller:** CanvasDesignController

### 2. Observer Pattern

- DesignCanvas callbacks notify controller of changes
- PropertiesPanel listeners update model
- Form fields bind to layer values

### 3. Builder Pattern

- DynamicFormBuilder creates UI from template structure
- CanvasDesignController builds complete UI from components

### 4. Serialization Pattern

- TemplateSerializer abstracts JSON I/O
- CardLayer/TemplateModel are POJO-style with Jackson annotations

### 5. Strategy Pattern

- LayerType enum defines rendering strategy
- DesignCanvas uses switch to determine node creation

## Error Handling

### File Operations

```java
try {
    template = serializer.loadTemplate(path);
} catch (IOException e) {
    // Show error dialog
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Load Failed");
    alert.setContentText(e.getMessage());
    alert.showAndWait();
}
```

### Validation

```java
// Form validation
if (formBuilder.validateForm()) {
    // All fields have values
    proceedWithCardGeneration();
} else {
    // Show validation error
    showErrorDialog("Incomplete Form", "Please fill all required fields");
}

// Layer bounds checking (automatic)
// NodeDragger clamps positions within canvas
newX = Math.max(0, Math.min(newX, canvasWidth - nodeWidth));
newY = Math.max(0, Math.min(newY, canvasHeight - nodeHeight));
```

### Data Integrity

```java
// CardLayer validates color hex codes
private static boolean isValidHexColor(String color) {
    return color != null && color.matches("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$");
}

// Template prevents invalid dimensions
public void setCanvasWidth(double canvasWidth) {
    this.canvasWidth = Math.max(100.0, canvasWidth);  // Minimum 100px
}

// Layer IDs are always valid UUIDs
public void setId(String id) {
    this.id = id != null && !id.isBlank() ? id : UUID.randomUUID().toString();
}
```

## Performance Considerations

### Canvas Rendering

- Lazy loading: Layers only rendered when loadCardLayer() called
- Efficient selection: O(1) lookup via HashMap<layerId, CardLayer>
- Minimal redraws: Only modified nodes updated

### Form Generation

- Computed once: buildForm() creates all fields at template load
- Efficient binding: Direct property listeners, no polling
- Memory efficient: TextField cache, not individual nodes

### Snapshot Export

- Off-screen rendering: No GUI display required
- Configurable scale: Users choose DPI level
- Background processing: Can run in Task for large batches

## Testing Recommendations

### Unit Tests

```java
// Test CardLayer properties
@Test
public void testCardLayerValidation() {
    CardLayer layer = new CardLayer();
    layer.setFontSize(-5);  // Should clamp to 1.0
    assertEquals(1.0, layer.getFontSize());
}

// Test TemplateModel
@Test
public void testTemplateModelLayerManagement() {
    TemplateModel template = new TemplateModel();
    CardLayer layer = new CardLayer("Test", LayerType.DYNAMIC_FIELD);
    template.addLayer(layer);

    CardLayer found = template.getLayerById(layer.getId());
    assertNotNull(found);
    assertEquals("Test", found.getLayerName());
}

// Test Serialization
@Test
public void testTemplateSerializationRoundTrip() {
    TemplateModel original = createTestTemplate();
    serializer.saveTemplate(original, "test.json");

    TemplateModel loaded = serializer.loadTemplate("test.json");
    assertEquals(original.getTemplateName(), loaded.getTemplateName());
    assertEquals(original.getLayers().size(), loaded.getLayers().size());
}
```

### Integration Tests

```java
// Test complete workflow
@Test
public void testCompleteDesignWorkflow() {
    // 1. Create template
    TemplateModel template = new TemplateModel("Test");

    // 2. Add field
    CardLayer field = new CardLayer("Name", LayerType.DYNAMIC_FIELD);
    template.addLayer(field);

    // 3. Load in canvas
    DesignCanvas canvas = new DesignCanvas(350, 540);
    canvas.loadCardLayer(field);

    // 4. Select and modify
    canvas.getSelectedLayer(); // Should find the field

    // 5. Export
    SnapshotExporter exporter = new SnapshotExporter();
    exporter.exportNodeToPNG(canvas, "test_output.png");

    // Verify file exists
    assertTrue(Files.exists(Paths.get("test_output.png")));
}
```

## Common Issues and Solutions

### Issue: Canvas elements appear outside bounds

**Solution:** NodeDragger's boundary clamping is working correctly. This is intentional to prevent elements from being dragged off-screen.

### Issue: Form fields don't update canvas

**Solution:** Ensure formBuilder.buildForm() is called AFTER template is loaded and BEFORE form is displayed.

### Issue: Properties panel doesn't reflect changes

**Solution:** Must call canvas.setOnLayerSelected() callback to trigger panel binding. Check that selection callback is implemented.

### Issue: Exported PNG is blurry

**Solution:** Use exportNodeToPNG() with default 3.0 scale for 300 DPI. Custom lower scale values reduce quality.

### Issue: JSON file won't load

**Solution:** Verify JSON matches schema. Use serializer.isValidTemplateFile() to validate before loading.

## Extension Points

### Adding New Layer Types

1. Add to LayerType enum
2. Create rendering method in DesignCanvas.createXXXNode()
3. Add to switch statement in DesignCanvas.loadCardLayer()

### Custom Properties

Add to CardLayer class:

```java
private String customProperty;

public String getCustomProperty() {
    return customProperty;
}

public void setCustomProperty(String value) {
    this.customProperty = value;
}
```

### Additional Export Formats

```java
public void exportNodeToSVG(Node node, String filePath) {
    // SVG export implementation
}

public void exportNodeToPDF(Node node, String filePath) {
    // PDF export using OpenPDF
}
```

---

**Version:** 1.0  
**Last Updated:** 2024  
**Build Status:** ✅ COMPILE SUCCESS  
**All Tests:** Ready for implementation
