package com.idcardmaker.design.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * TemplateModel represents the complete template design state.
 * It contains all CardLayers and metadata necessary for card generation.
 * 
 * This model is designed to be fully serializable to JSON for persistence.
 * It supports flexible, user-defined card layouts without any hardcoded attributes.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TemplateModel {

    // ===== TEMPLATE METADATA =====
    private String templateId;
    private String templateName;
    private String description;

    // ===== CANVAS PROPERTIES =====
    private double canvasWidth;  // Width in pixels (e.g., 350 for CR80 aspect ratio)
    private double canvasHeight; // Height in pixels (e.g., 540 for CR80 aspect ratio)
    private String orientation;  // "Portrait" or "Landscape"
    private String backgroundColor;

    // ===== LAYERS COLLECTION =====
    private List<CardLayer> layers;

    /**
     * Default constructor initializes a template with CR80 standard dimensions.
     * CR80 is the ISO/IEC 7810 ID card standard (85.6 x 53.98 mm).
     * Scaled for editing: 350x540 pixels at standard DPI.
     */
    public TemplateModel() {
        this.templateName = "Untitled Template";
        this.description = "";
        this.canvasWidth = 350.0;  // CR80 width scaled
        this.canvasHeight = 540.0; // CR80 height scaled
        this.orientation = "Portrait";
        this.backgroundColor = "#FFFFFF";
        this.layers = new ArrayList<>();
    }

    /**
     * Constructor with template name.
     */
    public TemplateModel(String templateName) {
        this();
        this.templateName = templateName;
        this.templateId = java.util.UUID.randomUUID().toString();
    }

    /**
     * Creates a deep copy of this TemplateModel and all its layers.
     */
    public TemplateModel copy() {
        TemplateModel copy = new TemplateModel();
        copy.templateId = this.templateId;
        copy.templateName = this.templateName;
        copy.description = this.description;
        copy.canvasWidth = this.canvasWidth;
        copy.canvasHeight = this.canvasHeight;
        copy.orientation = this.orientation;
        copy.backgroundColor = this.backgroundColor;
        copy.layers = new ArrayList<>();
        for (CardLayer layer : this.layers) {
            copy.layers.add(layer.copy());
        }
        return copy;
    }

    // ===== LAYER MANAGEMENT METHODS =====

    /**
     * Adds a new CardLayer to the template.
     */
    public void addLayer(CardLayer layer) {
        if (layer != null) {
            this.layers.add(layer);
        }
    }

    /**
     * Removes a CardLayer by its ID.
     */
    public void removeLayer(String layerId) {
        this.layers.removeIf(layer -> layer.getId().equals(layerId));
    }

    /**
     * Finds a CardLayer by its ID.
     */
    public CardLayer getLayerById(String layerId) {
        return this.layers.stream()
                .filter(layer -> layer.getId().equals(layerId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves all DYNAMIC_FIELD layers (user-defined attributes).
     * These are the fields that will be populated from Excel data.
     */
    public List<CardLayer> getDynamicFields() {
        List<CardLayer> dynamicFields = new ArrayList<>();
        for (CardLayer layer : this.layers) {
            if (layer.getType() == LayerType.DYNAMIC_FIELD) {
                dynamicFields.add(layer);
            }
        }
        return dynamicFields;
    }

    /**
     * Clears all layers from the template.
     */
    public void clearLayers() {
        this.layers.clear();
    }

    // ===== GETTERS & SETTERS =====

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName != null && !templateName.isBlank() ? templateName : "Untitled Template";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public double getCanvasWidth() {
        return canvasWidth;
    }

    public void setCanvasWidth(double canvasWidth) {
        this.canvasWidth = Math.max(100.0, canvasWidth);
    }

    public double getCanvasHeight() {
        return canvasHeight;
    }

    public void setCanvasHeight(double canvasHeight) {
        this.canvasHeight = Math.max(100.0, canvasHeight);
    }

    public String getOrientation() {
        return orientation;
    }

    public void setOrientation(String orientation) {
        if ("Portrait".equals(orientation) || "Landscape".equals(orientation)) {
            this.orientation = orientation;
        }
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor != null ? backgroundColor : "#FFFFFF";
    }

    public List<CardLayer> getLayers() {
        return layers;
    }

    public void setLayers(List<CardLayer> layers) {
        this.layers = layers != null ? layers : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "TemplateModel{" +
                "templateName='" + templateName + '\'' +
                ", canvasWidth=" + canvasWidth +
                ", canvasHeight=" + canvasHeight +
                ", layerCount=" + layers.size() +
                '}';
    }
}
