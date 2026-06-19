package com.idcardmaker.model;

public class DesignElementModel {

    private String id;
    private TemplateElementType type = TemplateElementType.STATIC_TEXT;
    private double x;
    private double y;
    private double width = 120;
    private double height = 40;
    private double rotate;
    private String text = "";
    private String bindingKey = "";
    private String fontFamily = "System";
    private double fontSize = 18;
    private boolean bold;
    private boolean italic;
    private String textColor = "#111827";
    private String fillColor = "#ffffff";
    private String strokeColor = "#111827";
    private double strokeWidth = 1.0;
    private String assetPath = "";
    private double arcWidth = 0;
    private double arcHeight = 0;
    private double opacity = 1.0;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public TemplateElementType getType() { return type; }
    public void setType(TemplateElementType type) { this.type = type == null ? TemplateElementType.STATIC_TEXT : type; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getWidth() { return width; }
    public void setWidth(double width) { this.width = width; }
    public double getHeight() { return height; }
    public void setHeight(double height) { this.height = height; }
    public double getRotate() { return rotate; }
    public void setRotate(double rotate) { this.rotate = rotate; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text == null ? "" : text; }
    public String getBindingKey() { return bindingKey; }
    public void setBindingKey(String bindingKey) { this.bindingKey = bindingKey == null ? "" : bindingKey; }
    public String getFontFamily() { return fontFamily; }
    public void setFontFamily(String fontFamily) { this.fontFamily = fontFamily == null || fontFamily.isBlank() ? "System" : fontFamily; }
    public double getFontSize() { return fontSize; }
    public void setFontSize(double fontSize) { this.fontSize = fontSize; }
    public boolean isBold() { return bold; }
    public void setBold(boolean bold) { this.bold = bold; }
    public boolean isItalic() { return italic; }
    public void setItalic(boolean italic) { this.italic = italic; }
    public String getTextColor() { return textColor; }
    public void setTextColor(String textColor) { this.textColor = textColor == null ? "#111827" : textColor; }
    public String getFillColor() { return fillColor; }
    public void setFillColor(String fillColor) { this.fillColor = fillColor == null ? "#ffffff" : fillColor; }
    public String getStrokeColor() { return strokeColor; }
    public void setStrokeColor(String strokeColor) { this.strokeColor = strokeColor == null ? "#111827" : strokeColor; }
    public double getStrokeWidth() { return strokeWidth; }
    public void setStrokeWidth(double strokeWidth) { this.strokeWidth = strokeWidth; }
    public String getAssetPath() { return assetPath; }
    public void setAssetPath(String assetPath) { this.assetPath = assetPath == null ? "" : assetPath; }
    public double getArcWidth() { return arcWidth; }
    public void setArcWidth(double arcWidth) { this.arcWidth = arcWidth; }
    public double getArcHeight() { return arcHeight; }
    public void setArcHeight(double arcHeight) { this.arcHeight = arcHeight; }
    public double getOpacity() { return opacity; }
    public void setOpacity(double opacity) { this.opacity = opacity; }

    public DesignElementModel copy() {
        DesignElementModel copy = new DesignElementModel();
        copy.setId(id);
        copy.setType(type);
        copy.setX(x);
        copy.setY(y);
        copy.setWidth(width);
        copy.setHeight(height);
        copy.setRotate(rotate);
        copy.setText(text);
        copy.setBindingKey(bindingKey);
        copy.setFontFamily(fontFamily);
        copy.setFontSize(fontSize);
        copy.setBold(bold);
        copy.setItalic(italic);
        copy.setTextColor(textColor);
        copy.setFillColor(fillColor);
        copy.setStrokeColor(strokeColor);
        copy.setStrokeWidth(strokeWidth);
        copy.setAssetPath(assetPath);
        copy.setArcWidth(arcWidth);
        copy.setArcHeight(arcHeight);
        copy.setOpacity(opacity);
        return copy;
    }
}
