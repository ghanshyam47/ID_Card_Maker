package com.idcardmaker.design.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DesignElement {

    private String id = UUID.randomUUID().toString();
    private DesignElementType type = DesignElementType.TEXT;
    private double x;
    private double y;
    private double width = 160;
    private double height = 48;
    private double rotate;
    private double opacity = 1.0;
    private String text = "New Text";
    private String fieldKey = "";
    private String imagePath = "";
    private String fillColor = "#FFFFFF";
    private String strokeColor = "#111827";
    private double strokeWidth = 1.0;
    private String fontFamily = "System";
    private double fontSize = 18.0;
    private boolean bold;
    private boolean italic;
    private boolean underline;
    private String textFill = "#111827";
    private String alignment = "CENTER";
    private double arcWidth = 12.0;
    private double arcHeight = 12.0;
    private boolean editable = true;
    private boolean visible = true;

    public DesignElement() {
    }

    public DesignElement copy() {
        DesignElement copy = new DesignElement();
        copy.setId(id);
        copy.setType(type);
        copy.setX(x);
        copy.setY(y);
        copy.setWidth(width);
        copy.setHeight(height);
        copy.setRotate(rotate);
        copy.setOpacity(opacity);
        copy.setText(text);
        copy.setFieldKey(fieldKey);
        copy.setImagePath(imagePath);
        copy.setFillColor(fillColor);
        copy.setStrokeColor(strokeColor);
        copy.setStrokeWidth(strokeWidth);
        copy.setFontFamily(fontFamily);
        copy.setFontSize(fontSize);
        copy.setBold(bold);
        copy.setItalic(italic);
        copy.setUnderline(underline);
        copy.setTextFill(textFill);
        copy.setAlignment(alignment);
        copy.setArcWidth(arcWidth);
        copy.setArcHeight(arcHeight);
        copy.setEditable(editable);
        copy.setVisible(visible);
        return copy;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id != null && !id.isBlank()) {
            this.id = id;
        }
    }

    public DesignElementType getType() {
        return type;
    }

    public void setType(DesignElementType type) {
        this.type = type == null ? DesignElementType.TEXT : type;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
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

    public double getRotate() {
        return rotate;
    }

    public void setRotate(double rotate) {
        this.rotate = rotate;
    }

    public double getOpacity() {
        return opacity;
    }

    public void setOpacity(double opacity) {
        this.opacity = opacity;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text == null ? "" : text;
    }

    public String getFieldKey() {
        return fieldKey;
    }

    public void setFieldKey(String fieldKey) {
        this.fieldKey = fieldKey == null ? "" : fieldKey;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath == null ? "" : imagePath;
    }

    public String getFillColor() {
        return fillColor;
    }

    public void setFillColor(String fillColor) {
        this.fillColor = fillColor == null ? "#FFFFFF" : fillColor;
    }

    public String getStrokeColor() {
        return strokeColor;
    }

    public void setStrokeColor(String strokeColor) {
        this.strokeColor = strokeColor == null ? "#111827" : strokeColor;
    }

    public double getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeWidth(double strokeWidth) {
        this.strokeWidth = Math.max(0.0, strokeWidth);
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily == null || fontFamily.isBlank() ? "System" : fontFamily;
    }

    public double getFontSize() {
        return fontSize;
    }

    public void setFontSize(double fontSize) {
        this.fontSize = Math.max(1.0, fontSize);
    }

    public boolean isBold() {
        return bold;
    }

    public void setBold(boolean bold) {
        this.bold = bold;
    }

    public boolean isItalic() {
        return italic;
    }

    public void setItalic(boolean italic) {
        this.italic = italic;
    }

    public boolean isUnderline() {
        return underline;
    }

    public void setUnderline(boolean underline) {
        this.underline = underline;
    }

    public String getTextFill() {
        return textFill;
    }

    public void setTextFill(String textFill) {
        this.textFill = textFill == null ? "#111827" : textFill;
    }

    public String getAlignment() {
        return alignment;
    }

    public void setAlignment(String alignment) {
        this.alignment = alignment == null ? "CENTER" : alignment;
    }

    public double getArcWidth() {
        return arcWidth;
    }

    public void setArcWidth(double arcWidth) {
        this.arcWidth = Math.max(0.0, arcWidth);
    }

    public double getArcHeight() {
        return arcHeight;
    }

    public void setArcHeight(double arcHeight) {
        this.arcHeight = Math.max(0.0, arcHeight);
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }
}
