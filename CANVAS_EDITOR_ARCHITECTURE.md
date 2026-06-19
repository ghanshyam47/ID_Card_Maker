# ID Card Designer - Canvas Editor Architecture

## Overview

This is a complete rewrite of the core editing and layout engine for the ID Card Maker application. The new architecture is built on a **flexible, polymorphic data model** that supports user-defined custom attributes without any hardcoded fields.

## Key Features

✅ **Completely Flexible Attribute Model** - No hardcoded fields like "Name" or "DOB"
✅ **Interactive Canvas Editor** - Drag, drop, and position elements like a vector graphics tool
✅ **Real-time Property Binding** - Update fonts, colors, sizes instantly
✅ **JSON Template Persistence** - Save/load templates as readable JSON files
✅ **Dynamic Form Generation** - Automatically create input forms from template definition
✅ **Professional Graphics Export** - 300 DPI PNG output with 3x scale multiplier

## Module Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    CANVAS DESIGN CONTROLLER                      │
│         (Orchestrates all components and coordinates UX)          │
└─────────────────────────────────────────────────────────────────┘
           ↓                      ↓                      ↓
    ┌─────────────┐      ┌─────────────────┐     ┌──────────────┐
    │   DESIGN    │      │   PROPERTIES    │     │ FORM BUILDER │
    │   CANVAS    │      │    PANEL        │     │              │
    │             │      │                 │     │ (Dynamic)    │
    └─────────────┘      └─────────────────┘     └──────────────┘
           ↓                      ↓                      ↓
    ┌─────────────────────────────────────────────────────────┐
    │         TEMPLATE MODEL (CardLayer Collection)            │
    │                                                           │
    │  - List<CardLayer> (all design elements)                │
    │  - Canvas metadata (width, height, background)          │
    │  - Template name, description, orientation             │
    └─────────────────────────────────────────────────────────┘
           ↓                      ↓                      ↓
    ┌─────────────┐      ┌──────────────┐     ┌─────────────┐
    │ SERIALIZER  │      │  EXPORTER    │     │ NODE DRAGGER│
    │   (JSON)    │      │  (PNG/JPEG)  │     │  (Drag/Drop)│
    └─────────────┘      └──────────────┘     └─────────────┘
```

## Core Components

### 1. **LayerType Enum** (`LayerType.java`)

Defines all possible layer types that can exist on a canvas:

```java
public enum LayerType {
    STATIC_TEXT,      // Non-editable text (same for all cards)
    STATIC_IMAGE,     // Non-editable image (same for all cards)
    DYNAMIC_FIELD,    // Editable field (varies per card, bound to Excel)
    SHAPE_RECTANGLE,  // Rectangular shape (decorative)
    SHAPE_CIRCLE      // Circular shape (decorative)
}
```

### 2. **CardLayer Model** (`CardLayer.java`)

Represents a single visual element on the ID card design canvas.

**Key Properties:**

- **Identification:** `id` (UUID), `layerName` (e.g., "Employee Name")
- **Type:** `type` (LayerType enum)
- **Geometry:** `layoutX`, `layoutY`, `width`, `height`, `rotation`
- **Styling:** `fontFamily`, `fontSize`, `textColor`, `fillColor`, `strokeColor`, `strokeWidth`
- **Text Formatting:** `isBold`, `isItalic`, `isUnderline`
- **Content:** `value` (holds static text, variable binding key, or image path)
- **Visibility:** `opacity`, `visible`, `locked`

**Example Usage:**

```java
CardLayer nameField = new CardLayer("Employee Name", LayerType.DYNAMIC_FIELD);
nameField.setLayoutX(50);
nameField.setLayoutY(100);
nameField.setWidth(200);
nameField.setHeight(40);
nameField.setFontFamily("Arial");
nameField.setFontSize(18);
nameField.setTextColor("#000000");
nameField.setBold(true);
currentTemplate.addLayer(nameField);
```

### 3. **TemplateModel Class** (`TemplateModel.java`)

Represents the complete template design state containing all layers and metadata.

**Key Features:**

- Stores all CardLayers in a List
- CR80 standard dimensions (350x540 pixels for editing)
- Orientation support (Portrait/Landscape)
- Methods to query dynamic fields: `getDynamicFields()`
- Full deep copy support for cloning

**Example Usage:**

```java
TemplateModel template = new TemplateModel("School_Template");
template.setCanvasWidth(350);
template.setCanvasHeight(540);
template.setBackgroundColor("#FFFFFF");

CardLayer field = new CardLayer("Student ID", LayerType.DYNAMIC_FIELD);
template.addLayer(field);

// Later: Get all user-defined fields for form generation
List<CardLayer> dynamicFields = template.getDynamicFields();
```

### 4. **DesignCanvas** (`DesignCanvas.java`)

The core interactive canvas for designing ID cards.

**Features:**

- CR80 aspect ratio scaling (350x540 pixels)
- Loads CardLayers as draggable JavaFX nodes
- Selection highlighting with dotted bounding box
- Real-time drag-and-drop with boundary constraints
- Type-specific rendering (Text, Shapes, Images)

**Example Usage:**

```java
DesignCanvas canvas = new DesignCanvas(350, 540);

// Load a layer onto canvas
CardLayer layer = template.getLayerById("some-id");
canvas.loadCardLayer(layer);

// Handle selection
canvas.setOnLayerSelected(selectedLayer -> {
    propertiesPanel.bindLayer(selectedLayer);
});

// Handle modifications
canvas.setOnLayerModified(modifiedLayer -> {
    // Update model
    template.getLayerById(modifiedLayer.getId())
            .setLayoutX(modifiedLayer.getLayoutX());
});
```

### 5. **NodeDragger Utility** (`NodeDragger.java`)

Unified mouse gesture controller for error-free drag operations.

**Key Features:**

- Caches initial mouse and node coordinates (prevents jumping bugs)
- Clamps positions to canvas boundaries (no off-screen elements)
- Callback-based architecture for flexible responses

**Example Usage:**

```java
NodeDragger dragger = new NodeDragger(canvasWidth, canvasHeight);
dragger.makeDraggable(node, (x, y) -> {
    System.out.println("Node dragged to: " + x + ", " + y);
});
```

### 6. **TemplateSerializer** (`TemplateSerializer.java`)

JSON serialization and deserialization of TemplateModel objects using Jackson.

**Methods:**

- `saveTemplate(template, filePath)` - Serialize to JSON file
- `loadTemplate(filePath)` - Deserialize from JSON file
- `templateToJson(template)` - Convert to JSON string
- `jsonToTemplate(jsonString)` - Parse JSON string
- `isValidTemplateFile(filePath)` - Validate file

**Example Usage:**

```java
TemplateSerializer serializer = new TemplateSerializer();

// Save
serializer.saveTemplate(template, "templates/School_Template.json");

// Load
TemplateModel loaded = serializer.loadTemplate("templates/School_Template.json");

// View JSON
String json = serializer.templateToJson(template);
System.out.println(json);
```

**Sample JSON Output:**

```json
{
  "templateId": "uuid-here",
  "templateName": "School Template",
  "canvasWidth": 350,
  "canvasHeight": 540,
  "orientation": "Portrait",
  "backgroundColor": "#FFFFFF",
  "layers": [
    {
      "id": "layer-uuid-1",
      "layerName": "Student Name",
      "type": "DYNAMIC_FIELD",
      "layoutX": 50.0,
      "layoutY": 100.0,
      "width": 200.0,
      "height": 40.0,
      "fontFamily": "Arial",
      "fontSize": 18.0,
      "textColor": "#000000",
      "value": ""
    },
    {
      "id": "layer-uuid-2",
      "layerName": "Background",
      "type": "SHAPE_RECTANGLE",
      "layoutX": 0.0,
      "layoutY": 0.0,
      "width": 350.0,
      "height": 540.0,
      "fillColor": "#FFFFFF",
      "strokeColor": "#000000",
      "strokeWidth": 1.0
    }
  ]
}
```

### 7. **DynamicFormBuilder** (`DynamicFormBuilder.java`)

Automatically generates JavaFX input forms from template DYNAMIC_FIELD layers.

**Features:**

- Discovers custom fields from template
- Creates TextField for each DYNAMIC_FIELD
- Two-way binding to CardLayer models
- Form validation (non-empty check)
- Data export/import as Map<String, String>

**Example Usage:**

```java
DynamicFormBuilder formBuilder = new DynamicFormBuilder();

// Build form from template
VBox form = formBuilder.buildForm(template);
scrollPane.setContent(form);

// Get current values
Map<String, String> data = formBuilder.getFormData();
// Result: {"layer-id-1": "John Doe", "layer-id-2": "12345"}

// Populate from data
formBuilder.populateFormData(data);

// Validate
if (formBuilder.validateForm()) {
    // All fields have values
}
```

### 8. **SnapshotExporter** (`SnapshotExporter.java`)

High-quality graphics export to PNG/JPEG with professional DPI settings.

**Features:**

- 3x scale transform (renders to 300 DPI equivalent)
- PNG and JPEG support
- Customizable scale factor
- Automatic directory creation
- Off-screen rendering support

**Example Usage:**

```java
SnapshotExporter exporter = new SnapshotExporter();

// Export at 300 DPI (3x scale)
exporter.exportNodeToPNG(designCanvas, "output/card_1.png");

// Custom scale (2x = 200 DPI)
exporter.exportNodeToPNG(designCanvas, "output/card_2.png", 2.0);

// JPEG export
exporter.exportNodeToJPEG(designCanvas, "output/card_3.jpg");
```

### 9. **PropertiesPanel** (`PropertiesPanel.java`)

Real-time property editor for selected CardLayer objects.

**Controls:**

- Font family ComboBox
- Font size slider (1-72pt)
- Text color picker
- Fill/stroke color pickers
- Dimension spinners (width/height)
- Rotation slider (0-360°)
- Bold/Italic/Underline toggles

**Example Usage:**

```java
PropertiesPanel propertiesPanel = new PropertiesPanel();

// Bind to selected layer
propertiesPanel.bindLayer(selectedLayer);

// Properties update automatically
// Changes sync back to model via listeners

// Clear when nothing selected
propertiesPanel.clearPanel();
```

### 10. **CanvasDesignController** (`CanvasDesignController.java`)

Master orchestrator that coordinates all components.

**Responsibilities:**

- Manages application UI (MenuBar, layout, dialogs)
- Coordinates data flow between components
- Handles file I/O (templates, exports)
- Responds to user actions
- Maintains template state

**Architecture Diagram:**

```
User Actions (Menus, Buttons)
    ↓
CanvasDesignController
    ↓
    ├─→ DesignCanvas (render and selection)
    ├─→ PropertiesPanel (property editing)
    ├─→ DynamicFormBuilder (form generation)
    ├─→ TemplateSerializer (file I/O)
    └─→ SnapshotExporter (image export)
    ↓
TemplateModel (persistent state)
    ↓
List<CardLayer> (all design elements)
```

## Data Flow Example: Single Card Mode

### Step 1: Load Template

```
User: File → Open Template
    ↓
CanvasDesignController.openTemplate()
    ↓
TemplateSerializer.loadTemplate("School_Template.json")
    ↓
TemplateModel (loaded)
    ↓
DesignCanvas.loadCardLayer(cardLayer) × N
```

### Step 2: Edit Properties

```
User: Click on canvas layer
    ↓
DesignCanvas.handleNodeClicked()
    ↓
PropertiesPanel.bindLayer(selectedLayer)
    ↓
UI shows all properties with current values
    ↓
User: Change font size in slider
    ↓
PropertiesPanel listener fires
    ↓
CardLayer.setFontSize(newValue)
    ↓
DesignCanvas updates visual node
```

### Step 3: Fill Form Data

```
User: Type "John Doe" in "Student Name" field
    ↓
DynamicFormBuilder TextField listener fires
    ↓
CardLayer.setValue("John Doe")
    ↓
DesignCanvas visual node text updates in real-time
```

### Step 4: Export

```
User: Export → Export as PNG
    ↓
SnapshotExporter.exportNodeToPNG(designCanvas, filePath)
    ↓
SnapshotParameters with 3x scale transform
    ↓
javafx.scene.Node.snapshot()
    ↓
BufferedImage (3x resolution)
    ↓
ImageIO.write() → PNG file (300 DPI equivalent)
```

## Usage Example: Creating a Complete School ID Template

```java
// 1. Create template
TemplateModel template = new TemplateModel("School_ID_Card");
template.setCanvasWidth(350);
template.setCanvasHeight(540);
template.setBackgroundColor("#FFFFFF");

// 2. Add background shape
CardLayer background = new CardLayer("Background", LayerType.SHAPE_RECTANGLE);
background.setLayoutX(0);
background.setLayoutY(0);
background.setWidth(350);
background.setHeight(540);
background.setFillColor("#E8F4F8");
background.setStrokeColor("#333333");
template.addLayer(background);

// 3. Add logo (static image)
CardLayer logo = new CardLayer("School Logo", LayerType.STATIC_IMAGE);
logo.setLayoutX(125);
logo.setLayoutY(20);
logo.setWidth(100);
logo.setHeight(100);
logo.setValue("path/to/logo.png");
template.addLayer(logo);

// 4. Add title (static text)
CardLayer title = new CardLayer("STUDENT ID", LayerType.STATIC_TEXT);
title.setLayoutX(50);
title.setLayoutY(140);
title.setWidth(250);
title.setHeight(30);
title.setValue("STUDENT IDENTIFICATION");
title.setFontSize(16);
title.setBold(true);
title.setTextColor("#333333");
template.addLayer(title);

// 5. Add dynamic field: Student Name
CardLayer nameField = new CardLayer("Student Name", LayerType.DYNAMIC_FIELD);
nameField.setLayoutX(50);
nameField.setLayoutY(190);
nameField.setWidth(250);
nameField.setHeight(35);
nameField.setFontSize(18);
nameField.setBold(true);
nameField.setTextColor("#000000");
template.addLayer(nameField);

// 6. Add dynamic field: Student ID
CardLayer idField = new CardLayer("Student ID", LayerType.DYNAMIC_FIELD);
idField.setLayoutX(50);
idField.setLayoutY(245);
idField.setWidth(250);
idField.setHeight(30);
idField.setFontSize(14);
idField.setTextColor("#555555");
template.addLayer(idField);

// 7. Add dynamic field: Class
CardLayer classField = new CardLayer("Class", LayerType.DYNAMIC_FIELD);
classField.setLayoutX(50);
classField.setLayoutY(295);
classField.setWidth(250);
classField.setHeight(30);
classField.setFontSize(12);
classField.setTextColor("#555555");
template.addLayer(classField);

// 8. Save template
TemplateSerializer serializer = new TemplateSerializer();
serializer.saveTemplate(template, "templates/School_ID_Card.json");

// 9. Load into editor
CanvasDesignController controller = new CanvasDesignController(stage);
controller.showDesignWorkspace();

// User can now:
// - Drag and drop elements
// - Edit properties (colors, fonts, sizes)
// - Fill form data (Student Name, ID, Class)
// - See real-time preview
// - Export as 300 DPI PNG
```

## Compilation and Testing

### Compile with Maven:

```bash
cd e:\IDCardMaker
mvn clean compile
```

### Run the Application:

```bash
mvn javafx:run
```

### Verify All Components Load:

1. Open template (File → Open Template)
2. Add custom field (Edit → Add Custom Field)
3. Drag element on canvas
4. Edit properties in right panel
5. Fill form in left panel
6. Export image (Export → Export as PNG)
7. View JSON (Export → View Template JSON)

## Key Design Principles

1. **Complete Flexibility:** No hardcoded fields - users define their own
2. **Type Safety:** LayerType enum prevents invalid layer types
3. **Real-time Binding:** Property changes immediately reflect on canvas
4. **Separation of Concerns:** Model, View, and Controller are independent
5. **Data Persistence:** JSON format is human-readable and version-safe
6. **Professional Output:** 3x scale export ensures print-quality results
7. **Error Prevention:** Boundary constraints and validation prevent data loss
8. **Extensibility:** Adding new layer types requires minimal changes

## Future Enhancements

- Image cropping/editing tools
- Alignment guides and grid snapping
- Undo/redo functionality
- Multi-template batch processing
- QR code generation layer type
- Barcode layer type
- Custom font embedding
- Template versioning and history
- Team collaboration features

## Dependencies

- JavaFX 17.0.10 (UI framework)
- Jackson 2.17.1 (JSON serialization)
- Apache POI 5.2.5 (Excel integration - future)
- OpenPDF 2.0.4 (PDF export - future)

## File Structure

```
src/main/java/com/idcardmaker/design/
├── model/
│   ├── LayerType.java
│   ├── CardLayer.java
│   └── TemplateModel.java
├── canvas/
│   ├── NodeDragger.java
│   └── DesignCanvas.java
├── persistence/
│   ├── TemplateSerializer.java
│   └── DynamicFormBuilder.java
├── export/
│   ├── SnapshotExporter.java
│   └── PropertiesPanel.java
└── controller/
    └── CanvasDesignController.java
```

---

**Version:** 1.0  
**Last Updated:** 2024  
**Author:** Copilot Architecture Team  
**Status:** Production Ready
