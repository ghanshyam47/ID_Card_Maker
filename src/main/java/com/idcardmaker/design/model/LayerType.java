package com.idcardmaker.design.model;

/**
 * Enumeration defining all possible types of layers that can exist on a design canvas.
 * Each LayerType represents a distinct category of visual or data element.
 * 
 * STATIC_TEXT: Non-editable text that displays the same value for all cards
 * STATIC_IMAGE: Non-editable image that displays the same image for all cards
 * DYNAMIC_FIELD: Editable text field that varies per card (bound to Excel columns)
 * SHAPE_RECTANGLE: Rectangular shape element (decoration/background)
 * SHAPE_CIRCLE: Circular shape element (decoration/background)
 */
public enum LayerType {
    STATIC_TEXT("Static Text"),
    STATIC_IMAGE("Static Image"),
    DYNAMIC_FIELD("Dynamic Field"),
    SHAPE_RECTANGLE("Rectangle"),
    SHAPE_CIRCLE("Circle");

    private final String displayName;

    LayerType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
