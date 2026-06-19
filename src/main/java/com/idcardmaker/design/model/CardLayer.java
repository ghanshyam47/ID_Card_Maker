package com.idcardmaker.design.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.UUID;

/**
 * CardLayer represents a single visual element on the ID card design canvas.
 * This class is completely flexible and supports user-defined custom attributes.
 * 
 * Each layer holds:
 * - Unique identification (id, layerName)
 * - Type classification (LayerType enum)
 * - Geometric properties (position, size, rotation)
 * - Visual styling (colors, fonts, strokes)
 * - Content binding (value property for data mapping)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardLayer {

    // ===== IDENTIFICATION =====
    private String id;
    private String layerName;

    // ===== TYPE CLASSIFICATION =====
    private LayerType type;

    // ===== GEOMETRIC PROPERTIES =====
    private double layoutX;
    private double layoutY;
    private double width;
    private double height;
    private double rotation;

    // ===== VISUAL STYLING =====
    private String fontFamily;
    private double fontSize;
    private String textColor;
    private String fillColor;
    private String strokeColor;
    private double strokeWidth;
    private boolean isBold;
    private boolean isItalic;
    private boolean isUnderline;

    // ===== CONTENT BINDING =====
    /**
     * For STATIC_TEXT: holds the static text value
     * For DYNAMIC_FIELD: holds the Excel column header name (e.g., "Employee Name")
     * For STATIC_IMAGE: holds the image file path
     */
    private String value;

    // ===== ADDITIONAL PROPERTIES =====
    private double opacity;
    private boolean visible;
    private boolean locked;

    /**
     * Default constructor initializes a CardLayer with sensible defaults.
     */
    public CardLayer() {
        this.id = UUID.randomUUID().toString();
        this.layerName = "New Layer";
        this.type = LayerType.STATIC_TEXT;
        this.layoutX = 0.0;
        this.layoutY = 0.0;
        this.width = 150.0;
        this.height = 40.0;
        this.rotation = 0.0;
        this.fontFamily = "System";
        this.fontSize = 14.0;
        this.textColor = "#000000";
        this.fillColor = "#FFFFFF";
        this.strokeColor = "#000000";
        this.strokeWidth = 1.0;
        this.isBold = false;
        this.isItalic = false;
        this.isUnderline = false;
        this.value = "";
        this.opacity = 1.0;
        this.visible = true;
        this.locked = false;
    }

    /**
     * Constructor to create a CardLayer with specified type and name.
     */
    public CardLayer(String layerName, LayerType type) {
        this();
        this.layerName = layerName;
        this.type = type;
    }

    /**
     * Creates a deep copy of this CardLayer.
     */
    public CardLayer copy() {
        CardLayer copy = new CardLayer();
        copy.id = this.id;
        copy.layerName = this.layerName;
        copy.type = this.type;
        copy.layoutX = this.layoutX;
        copy.layoutY = this.layoutY;
        copy.width = this.width;
        copy.height = this.height;
        copy.rotation = this.rotation;
        copy.fontFamily = this.fontFamily;
        copy.fontSize = this.fontSize;
        copy.textColor = this.textColor;
        copy.fillColor = this.fillColor;
        copy.strokeColor = this.strokeColor;
        copy.strokeWidth = this.strokeWidth;
        copy.isBold = this.isBold;
        copy.isItalic = this.isItalic;
        copy.isUnderline = this.isUnderline;
        copy.value = this.value;
        copy.opacity = this.opacity;
        copy.visible = this.visible;
        copy.locked = this.locked;
        return copy;
    }

    // ===== GETTERS & SETTERS =====

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null && !id.isBlank() ? id : UUID.randomUUID().toString();
    }

    public String getLayerName() {
        return layerName;
    }

    public void setLayerName(String layerName) {
        this.layerName = layerName != null ? layerName : "New Layer";
    }

    public LayerType getType() {
        return type;
    }

    public void setType(LayerType type) {
        this.type = type != null ? type : LayerType.STATIC_TEXT;
    }

    public double getLayoutX() {
        return layoutX;
    }

    public void setLayoutX(double layoutX) {
        this.layoutX = layoutX;
    }

    public double getLayoutY() {
        return layoutY;
    }

    public void setLayoutY(double layoutY) {
        this.layoutY = layoutY;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = Math.max(1.0, width);
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = Math.max(1.0, height);
    }

    public double getRotation() {
        return rotation;
    }

    public void setRotation(double rotation) {
        this.rotation = rotation;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily != null && !fontFamily.isBlank() ? fontFamily : "System";
    }

    public double getFontSize() {
        return fontSize;
    }

    public void setFontSize(double fontSize) {
        this.fontSize = Math.max(1.0, fontSize);
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = isValidHexColor(textColor) ? textColor : "#000000";
    }

    public String getFillColor() {
        return fillColor;
    }

    public void setFillColor(String fillColor) {
        this.fillColor = isValidHexColor(fillColor) ? fillColor : "#FFFFFF";
    }

    public String getStrokeColor() {
        return strokeColor;
    }

    public void setStrokeColor(String strokeColor) {
        this.strokeColor = isValidHexColor(strokeColor) ? strokeColor : "#000000";
    }

    public double getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeWidth(double strokeWidth) {
        this.strokeWidth = Math.max(0.0, strokeWidth);
    }

    public boolean isBold() {
        return isBold;
    }

    public void setBold(boolean bold) {
        isBold = bold;
    }

    public boolean isItalic() {
        return isItalic;
    }

    public void setItalic(boolean italic) {
        isItalic = italic;
    }

    public boolean isUnderline() {
        return isUnderline;
    }

    public void setUnderline(boolean underline) {
        isUnderline = underline;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value != null ? value : "";
    }

    public double getOpacity() {
        return opacity;
    }

    public void setOpacity(double opacity) {
        this.opacity = Math.max(0.0, Math.min(1.0, opacity));
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    // ===== HELPER METHODS =====

    /**
     * Validates if a string is a valid hexadecimal color code.
     */
    private static boolean isValidHexColor(String color) {
        return color != null && color.matches("^#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?$");
    }

    @Override
    public String toString() {
        return "CardLayer{" +
                "id='" + id + '\'' +
                ", layerName='" + layerName + '\'' +
                ", type=" + type +
                ", layoutX=" + layoutX +
                ", layoutY=" + layoutY +
                ", width=" + width +
                ", height=" + height +
                '}';
    }
}
