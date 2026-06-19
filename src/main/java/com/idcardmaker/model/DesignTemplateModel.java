package com.idcardmaker.model;

import java.util.ArrayList;
import java.util.List;

public class DesignTemplateModel {

    private String name = "Untitled Template";
    private double canvasWidth = 1011;
    private double canvasHeight = 638;
    private String backgroundColor = "#ffffff";
    private String notes = "";
    private final List<DesignElementModel> elements = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null || name.isBlank() ? "Untitled Template" : name; }
    public double getCanvasWidth() { return canvasWidth; }
    public void setCanvasWidth(double canvasWidth) { this.canvasWidth = canvasWidth; }
    public double getCanvasHeight() { return canvasHeight; }
    public void setCanvasHeight(double canvasHeight) { this.canvasHeight = canvasHeight; }
    public String getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(String backgroundColor) { this.backgroundColor = backgroundColor == null ? "#ffffff" : backgroundColor; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }
    public List<DesignElementModel> getElements() { return elements; }
    public void setElements(List<DesignElementModel> items) {
        elements.clear();
        if (items != null) {
            items.forEach(item -> elements.add(item == null ? null : item.copy()));
            elements.removeIf(item -> item == null);
        }
    }

    public DesignTemplateModel copy() {
        DesignTemplateModel copy = new DesignTemplateModel();
        copy.setName(name);
        copy.setCanvasWidth(canvasWidth);
        copy.setCanvasHeight(canvasHeight);
        copy.setBackgroundColor(backgroundColor);
        copy.setNotes(notes);
        copy.setElements(elements);
        return copy;
    }
}
