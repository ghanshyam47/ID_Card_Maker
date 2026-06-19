# Quick Reference - Canvas Editor API

## Class Hierarchy

```
CardLayer (Model)
  ├─ id: String (UUID)
  ├─ layerName: String
  ├─ type: LayerType
  ├─ geometry: layoutX, layoutY, width, height, rotation
  ├─ styling: font*, color*, stroke*
  ├─ content: value (text, path, or binding key)
  └─ visibility: opacity, visible, locked

TemplateModel (Model)
  ├─ List<CardLayer>
  ├─ metadata: canvasWidth, canvasHeight, orientation
  ├─ addLayer(CardLayer)
  ├─ removeLayer(String id)
  ├─ getDynamicFields()
  └─ copy()

DesignCanvas extends AnchorPane (View)
  ├─ loadCardLayer(CardLayer) → JavaFX Node
  ├─ clearCanvas()
  ├─ getSelectedLayer()
  ├─ setOnLayerSelected(Callback)
  └─ setOnLayerModified(Callback)

PropertiesPanel extends VBox (View)
  ├─ bindLayer(CardLayer)
  ├─ clearPanel()
  ├─ Font/Color/Size controls
  └─ Real-time model binding

DynamicFormBuilder (Service)
  ├─ buildForm(TemplateModel) → VBox
  ├─ getFormData() → Map<String, String>
  ├─ populateFormData(Map)
  ├─ validateForm() → boolean
  └─ clearForm()

TemplateSerializer (Service)
  ├─ saveTemplate(TemplateModel, path)
  ├─ loadTemplate(path) → TemplateModel
  ├─ templateToJson(TemplateModel) → String
  └─ jsonToTemplate(String) → TemplateModel

SnapshotExporter (Service)
  ├─ exportNodeToPNG(Node, path) [3x scale default]
  ├─ exportNodeToPNG(Node, path, scale)
  ├─ exportNodeToJPEG(Node, path)
  └─ getDefaultExportScale() → 3.0

NodeDragger (Utility)
  ├─ makeDraggable(Node, Callback)
  └─ Prevents jumping, clamps to bounds

CanvasDesignController (Orchestrator)
  ├─ showDesignWorkspace()
  ├─ createNewTemplate()
  ├─ openTemplate()
  ├─ saveTemplate()
  ├─ addCustomField()
  ├─ exportCardImage()
  └─ All menu handlers
```

## Common Code Patterns

### Pattern 1: Create & Add Layer

```java
CardLayer layer = new CardLayer("Label Text", LayerType.DYNAMIC_FIELD);
layer.setLayoutX(50);
layer.setLayoutY(100);
layer.setWidth(200);
layer.setHeight(40);
layer.setFontSize(16);
layer.setBold(true);
template.addLayer(layer);
canvas.loadCardLayer(layer);
```

### Pattern 2: Respond to Selection

```java
canvas.setOnLayerSelected(selectedLayer -> {
    System.out.println("Selected: " + selectedLayer.getLayerName());
    propertiesPanel.bindLayer(selectedLayer);
});
```

### Pattern 3: Save & Load

```java
// Save
TemplateSerializer serializer = new TemplateSerializer();
serializer.saveTemplate(template, "templates/my_template.json");

// Load
TemplateModel loaded = serializer.loadTemplate("templates/my_template.json");
```

### Pattern 4: Generate Form

```java
DynamicFormBuilder builder = new DynamicFormBuilder();
VBox form = builder.buildForm(template);

// Get data
Map<String, String> data = builder.getFormData();

// Set data
builder.populateFormData(data);

// Validate
if (builder.validateForm()) {
    // Proceed
}
```

### Pattern 5: Export Image

```java
SnapshotExporter exporter = new SnapshotExporter();

// Standard 300 DPI
exporter.exportNodeToPNG(designCanvas, "output/card.png");

// Custom scale
exporter.exportNodeToPNG(designCanvas, "output/card.png", 2.0);

// JPEG
exporter.exportNodeToJPEG(designCanvas, "output/card.jpg");
```

## LayerType Reference

```
STATIC_TEXT     → Non-editable text (same for all cards)
DYNAMIC_FIELD   → Editable field (varies per card)
STATIC_IMAGE    → Non-editable image (same for all cards)
SHAPE_RECTANGLE → Rectangular decoration/background
SHAPE_CIRCLE    → Circular decoration/background
```

## CardLayer Properties

### Identification

```java
layer.getId()              // String (UUID)
layer.getLayerName()       // String
layer.setLayerName(name)
```

### Type

```java
layer.getType()            // LayerType enum
layer.setType(LayerType)
```

### Geometry

```java
layer.getLayoutX()         // double
layer.setLayoutX(x)
layer.getLayoutY()         // double
layer.setLayoutY(y)
layer.getWidth()           // double
layer.setWidth(w)
layer.getHeight()          // double
layer.setHeight(h)
layer.getRotation()        // degrees
layer.setRotation(deg)
```

### Text Styling

```java
layer.getFontFamily()      // String
layer.setFontFamily(name)  // "Arial", "System", etc.

layer.getFontSize()        // double
layer.setFontSize(size)    // 1-72 points

layer.getTextColor()       // Hex String "#000000"
layer.setTextColor(hex)

layer.isBold()
layer.setBold(bool)

layer.isItalic()
layer.setItalic(bool)

layer.isUnderline()
layer.setUnderline(bool)
```

### Shape Styling

```java
layer.getFillColor()       // Hex String
layer.setFillColor(hex)

layer.getStrokeColor()     // Hex String
layer.setStrokeColor(hex)

layer.getStrokeWidth()     // double
layer.setStrokeWidth(w)
```

### Content & Data

```java
layer.getValue()           // Static text, binding key, or path
layer.setValue(value)
```

### Visibility

```java
layer.getOpacity()         // 0.0 - 1.0
layer.setOpacity(opacity)

layer.isVisible()
layer.setVisible(bool)

layer.isLocked()
layer.setLocked(bool)
```

## TemplateModel Methods

```java
// Lifecycle
TemplateModel template = new TemplateModel("Name");
TemplateModel copy = template.copy();

// Layer management
template.addLayer(cardLayer);
template.removeLayer(layerId);
template.getLayerById(layerId) → CardLayer
template.getDynamicFields()    → List<CardLayer>
template.clearLayers();

// Properties
template.getTemplateName()
template.setTemplateName(name)

template.getCanvasWidth()      // pixels
template.setCanvasWidth(w)

template.getCanvasHeight()     // pixels
template.setCanvasHeight(h)

template.getOrientation()      // "Portrait" or "Landscape"
template.setOrientation(or)

template.getBackgroundColor()  // Hex
template.setBackgroundColor(hex)

template.getLayers()           → List<CardLayer>
template.setLayers(list)
```

## DesignCanvas Methods

```java
// Creation
DesignCanvas canvas = new DesignCanvas(width, height);

// Loading
canvas.loadCardLayer(cardLayer);
canvas.clearCanvas();

// Selection
CardLayer selected = canvas.getSelectedLayer();

// Callbacks
canvas.setOnLayerSelected(layer -> {});
canvas.setOnLayerModified(layer -> {});
```

## PropertiesPanel Methods

```java
// Binding
propertiesPanel.bindLayer(cardLayer);
propertiesPanel.clearPanel();

// No other public methods - all via callbacks
```

## DynamicFormBuilder Methods

```java
// Creation
DynamicFormBuilder builder = new DynamicFormBuilder();
VBox form = builder.buildForm(template);

// Data access
Map<String, String> data = builder.getFormData();
builder.populateFormData(data);

// Validation
boolean valid = builder.validateForm();

// Cleanup
builder.clearForm();

// Single field access
TextField field = builder.getField(layerId);
```

## TemplateSerializer Methods

```java
TemplateSerializer serializer = new TemplateSerializer();

// File I/O
serializer.saveTemplate(template, "path/file.json");
TemplateModel loaded = serializer.loadTemplate("path/file.json");

// String conversion
String json = serializer.templateToJson(template);
TemplateModel fromJson = serializer.jsonToTemplate(json);

// Validation
boolean valid = serializer.isValidTemplateFile("path/file.json");
```

## SnapshotExporter Methods

```java
SnapshotExporter exporter = new SnapshotExporter();

// PNG export
exporter.exportNodeToPNG(node, "path/file.png");        // 3x scale (default)
exporter.exportNodeToPNG(node, "path/file.png", 2.0);   // Custom scale

// JPEG export
exporter.exportNodeToJPEG(node, "path/file.jpg");
exporter.exportNodeToJPEG(node, "path/file.jpg", 2.0);

// Scale info
double scale = SnapshotExporter.getDefaultExportScale();  // Returns 3.0
```

## Error Handling

```java
try {
    template = serializer.loadTemplate(path);
} catch (IOException e) {
    // Handle file not found, JSON parse error, etc.
    System.err.println("Failed to load: " + e.getMessage());
}

try {
    exporter.exportNodeToPNG(canvas, path);
} catch (IOException e) {
    // Handle write error
    System.err.println("Export failed: " + e.getMessage());
}

// Validation
if (formBuilder.validateForm()) {
    // All fields non-empty
}

if (serializer.isValidTemplateFile(path)) {
    // Can safely load
}
```

## Common Operations

### Create a Complete Template Programmatically

```java
TemplateModel t = new TemplateModel("My_Template");
t.setCanvasWidth(350);
t.setCanvasHeight(540);

t.addLayer(new CardLayer("Title", LayerType.STATIC_TEXT)
    {{
        setLayoutX(50); setLayoutY(50);
        setWidth(250); setHeight(40);
        setValue("MY CARD");
        setFontSize(24);
        setBold(true);
    }});

t.addLayer(new CardLayer("Name", LayerType.DYNAMIC_FIELD)
    {{
        setLayoutX(50); setLayoutY(120);
        setWidth(250); setHeight(30);
        setFontSize(18);
    }});

serializer.saveTemplate(t, "my_template.json");
```

### Load and Display in Editor

```java
TemplateSerializer s = new TemplateSerializer();
TemplateModel t = s.loadTemplate("my_template.json");

CanvasDesignController ctrl = new CanvasDesignController(primaryStage);
// Template is loaded within the controller internally
ctrl.showDesignWorkspace();
```

### Get All User-Defined Fields

```java
List<CardLayer> fields = template.getDynamicFields();
for (CardLayer field : fields) {
    System.out.println(field.getLayerName());
}
```

### Export at Different Quality Levels

```java
SnapshotExporter exp = new SnapshotExporter();

// Screen quality (1x)
exp.exportNodeToPNG(canvas, "screen.png", 1.0);

// Print quality (3x = 300 DPI)
exp.exportNodeToPNG(canvas, "print.png", 3.0);

// Professional quality (4x = 400 DPI)
exp.exportNodeToPNG(canvas, "professional.png", 4.0);
```

## JSON Structure Reference

```json
{
  "templateId": "uuid-string",
  "templateName": "My Template",
  "description": "",
  "canvasWidth": 350.0,
  "canvasHeight": 540.0,
  "orientation": "Portrait",
  "backgroundColor": "#FFFFFF",
  "layers": [
    {
      "id": "layer-uuid",
      "layerName": "Student Name",
      "type": "DYNAMIC_FIELD",
      "layoutX": 50.0,
      "layoutY": 100.0,
      "width": 200.0,
      "height": 40.0,
      "rotation": 0.0,
      "fontFamily": "Arial",
      "fontSize": 18.0,
      "textColor": "#000000",
      "fillColor": "#FFFFFF",
      "strokeColor": "#000000",
      "strokeWidth": 1.0,
      "bold": true,
      "italic": false,
      "underline": false,
      "value": "",
      "opacity": 1.0,
      "visible": true,
      "locked": false
    }
  ]
}
```

## Tips & Tricks

1. **Batch Create Layers**

   ```java
   String[] names = {"Name", "ID", "Grade"};
   for (int i = 0; i < names.length; i++) {
       CardLayer layer = new CardLayer(names[i], LayerType.DYNAMIC_FIELD);
       layer.setLayoutY(100 + i * 50);
       template.addLayer(layer);
   }
   ```

2. **Clone Layer**

   ```java
   CardLayer original = template.getLayerById("layer-id");
   CardLayer clone = original.copy();
   clone.setLayoutY(clone.getLayoutY() + 50);  // Offset
   template.addLayer(clone);
   ```

3. **Find Layer by Name**

   ```java
   CardLayer found = template.getLayers().stream()
       .filter(l -> l.getLayerName().equals("Name"))
       .findFirst()
       .orElse(null);
   ```

4. **Export Multiple Scales**

   ```java
   SnapshotExporter exp = new SnapshotExporter();
   double[] scales = {1.0, 2.0, 3.0};
   for (double s : scales) {
       exp.exportNodeToPNG(canvas,
           String.format("output/card_%dx.png", (int)s), s);
   }
   ```

5. **Validate All Fields Before Export**
   ```java
   if (formBuilder.validateForm()) {
       exporter.exportNodeToPNG(canvas, "output/card.png");
   } else {
       showError("Please fill all fields");
   }
   ```

---

**Quick Reference v1.0**  
**Use alongside CANVAS_EDITOR_ARCHITECTURE.md and INTEGRATION_GUIDE.md**
