package com.idcardmaker.design.canvas;

import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;
import com.idcardmaker.design.model.CardLayer;
import com.idcardmaker.design.model.LayerType;

import java.util.HashMap;
import java.util.Map;

/**
 * DesignCanvas is the core interactive canvas for designing ID cards.
 * 
 * Features:
 * - Standard CR80 ID card aspect ratio (350x540 pixels at edit scale)
 * - Draggable layer nodes with boundary containment
 * - Layer selection with visual feedback (dotted bounding box)
 * - Real-time property synchronization with CardLayer model
 * 
 * Usage:
 *   DesignCanvas canvas = new DesignCanvas(350, 540);
 *   canvas.loadCardLayer(cardLayer);
 */
public class DesignCanvas extends AnchorPane {

    // Canvas dimensions (CR80 standard scaled for editing)
    private final double CANVAS_WIDTH;
    private final double CANVAS_HEIGHT;

    // Selection tracking
    private String selectedLayerId;
    private Rectangle selectionBoundingBox;

    // Callbacks
    private LayerSelectionCallback onLayerSelected;
    private LayerModifiedCallback onLayerModified;

    // Helper utilities
    private final NodeDragger nodeDragger;
    private final Map<String, CardLayer> layerModelMap; // Maps layer ID -> CardLayer model

    /**
     * Constructor initializes a standard CR80 design canvas.
     * 
     * @param width  Canvas width in pixels (e.g., 350)
     * @param height Canvas height in pixels (e.g., 540)
     */
    public DesignCanvas(double width, double height) {
        this.CANVAS_WIDTH = width;
        this.CANVAS_HEIGHT = height;
        this.nodeDragger = new NodeDragger(width, height);
        this.layerModelMap = new HashMap<>();

        // Set canvas dimensions and styling
        this.setPrefWidth(width);
        this.setPrefHeight(height);
        this.setStyle("-fx-border-color: #CCCCCC; -fx-border-width: 1;");
        this.setStyle("-fx-background-color: #FFFFFF;");

        // Initialize selection bounding box (invisible by default)
        this.selectionBoundingBox = new Rectangle();
        this.selectionBoundingBox.setFill(null);
        this.selectionBoundingBox.setStroke(Color.web("#0066FF"));
        this.selectionBoundingBox.setStrokeWidth(2);
        this.selectionBoundingBox.getStrokeDashArray().addAll(4.0, 4.0); // Dotted pattern
        this.selectionBoundingBox.setStrokeLineCap(StrokeLineCap.ROUND);
        this.selectionBoundingBox.setVisible(false);
        this.getChildren().add(selectionBoundingBox);
    }

    /**
     * Loads a CardLayer model onto the canvas as a visual node.
     * Creates appropriate JavaFX nodes based on LayerType.
     * 
     * @param cardLayer The CardLayer model to render
     */
    public void loadCardLayer(CardLayer cardLayer) {
        if (cardLayer == null) {
            return;
        }

        // Store model reference for later updates
        this.layerModelMap.put(cardLayer.getId(), cardLayer);

        // Create appropriate visual node based layer type
        javafx.scene.Node visualNode = null;

        switch (cardLayer.getType()) {
            case STATIC_TEXT:
            case DYNAMIC_FIELD:
                visualNode = createTextNode(cardLayer);
                break;
            case STATIC_IMAGE:
                visualNode = createImagePlaceholder(cardLayer);
                break;
            case SHAPE_RECTANGLE:
                visualNode = createRectangleShape(cardLayer);
                break;
            case SHAPE_CIRCLE:
                visualNode = createCircleShape(cardLayer);
                break;
            default:
                // Fallback to text
                visualNode = createTextNode(cardLayer);
        }

        if (visualNode != null) {
            // Set node positioning
            visualNode.setLayoutX(cardLayer.getLayoutX());
            visualNode.setLayoutY(cardLayer.getLayoutY());

            // Set user data for easy reference back to model
            visualNode.setUserData(cardLayer.getId());

            // Add mouse selection handler
            visualNode.setOnMouseClicked(this::handleNodeClicked);

            // Make node draggable with boundary constraints
            this.nodeDragger.makeDraggable(visualNode, (x, y) -> {
                cardLayer.setLayoutX(x);
                cardLayer.setLayoutY(y);
                if (this.onLayerModified != null) {
                    this.onLayerModified.onLayerModified(cardLayer);
                }
            });

            // Add to canvas
            this.getChildren().add(visualNode);
        }
    }

    /**
     * Creates a Text JavaFX node from a CardLayer.
     */
    private javafx.scene.Node createTextNode(CardLayer layer) {
        Text text = new Text(layer.getValue().isEmpty() ? layer.getLayerName() : layer.getValue());
        text.setFont(javafx.scene.text.Font.font(
                layer.getFontFamily(),
                layer.isBold() ? javafx.scene.text.FontWeight.BOLD : javafx.scene.text.FontWeight.NORMAL,
                layer.getFontSize()
        ));
        text.setFill(Color.web(layer.getTextColor()));
        text.setOpacity(layer.getOpacity());
        text.setStyle((layer.isItalic() ? "-fx-font-style: italic;" : "") +
                     (layer.isUnderline() ? "-fx-underline: true;" : ""));
        return text;
    }

    /**
     * Creates a Rectangle JavaFX shape from a CardLayer.
     */
    private javafx.scene.Node createRectangleShape(CardLayer layer) {
        Rectangle rect = new Rectangle(layer.getWidth(), layer.getHeight());
        rect.setFill(Color.web(layer.getFillColor()));
        rect.setStroke(Color.web(layer.getStrokeColor()));
        rect.setStrokeWidth(layer.getStrokeWidth());
        rect.setOpacity(layer.getOpacity());
        rect.setRotate(layer.getRotation());
        return rect;
    }

    /**
     * Creates a Circle JavaFX shape from a CardLayer.
     */
    private javafx.scene.Node createCircleShape(CardLayer layer) {
        javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(layer.getWidth() / 2.0);
        circle.setFill(Color.web(layer.getFillColor()));
        circle.setStroke(Color.web(layer.getStrokeColor()));
        circle.setStrokeWidth(layer.getStrokeWidth());
        circle.setOpacity(layer.getOpacity());
        return circle;
    }

    /**
     * Creates an image placeholder (for future image support).
     */
    private javafx.scene.Node createImagePlaceholder(CardLayer layer) {
        Rectangle placeholder = new Rectangle(layer.getWidth(), layer.getHeight());
        placeholder.setFill(Color.web("#E5E7EB"));
        placeholder.setStroke(Color.web("#9CA3AF"));
        placeholder.setStrokeWidth(1);
        
        Text text = new Text("[Image: " + layer.getLayerName() + "]");
        text.setFont(javafx.scene.text.Font.font(10));
        text.setFill(Color.web("#6B7280"));
        
        javafx.scene.layout.StackPane stack = new javafx.scene.layout.StackPane(placeholder, text);
        return stack;
    }

    /**
     * Handles node click events for layer selection.
     * Highlights the selected node with a dotted bounding box.
     */
    private void handleNodeClicked(MouseEvent event) {
        javafx.scene.Node node = (javafx.scene.Node) event.getSource();
        String layerId = (String) node.getUserData();

        // Update selection state
        this.selectedLayerId = layerId;

        // Show selection bounding box
        javafx.geometry.Bounds bounds = node.getBoundsInParent();
        this.selectionBoundingBox.setX(bounds.getMinX());
        this.selectionBoundingBox.setY(bounds.getMinY());
        this.selectionBoundingBox.setWidth(bounds.getWidth());
        this.selectionBoundingBox.setHeight(bounds.getHeight());
        this.selectionBoundingBox.setVisible(true);

        // Invoke selection callback
        CardLayer selectedLayer = this.layerModelMap.get(layerId);
        if (this.onLayerSelected != null && selectedLayer != null) {
            this.onLayerSelected.onLayerSelected(selectedLayer);
        }
    }

    /**
     * Clears all layers from the canvas.
     */
    public void clearCanvas() {
        this.getChildren().removeIf(node -> node != this.selectionBoundingBox);
        this.layerModelMap.clear();
        this.selectedLayerId = null;
        this.selectionBoundingBox.setVisible(false);
    }

    /**
     * Retrieves the currently selected CardLayer.
     */
    public CardLayer getSelectedLayer() {
        if (this.selectedLayerId == null) {
            return null;
        }
        return this.layerModelMap.get(this.selectedLayerId);
    }

    // ===== CALLBACK SETTERS =====

    public void setOnLayerSelected(LayerSelectionCallback callback) {
        this.onLayerSelected = callback;
    }

    public void setOnLayerModified(LayerModifiedCallback callback) {
        this.onLayerModified = callback;
    }

    // ===== CALLBACK INTERFACES =====

    /**
     * Callback for when a layer is selected on the canvas.
     */
    @FunctionalInterface
    public interface LayerSelectionCallback {
        void onLayerSelected(CardLayer layer);
    }

    /**
     * Callback for when a layer is modified (e.g., position changed via drag).
     */
    @FunctionalInterface
    public interface LayerModifiedCallback {
        void onLayerModified(CardLayer layer);
    }
}
