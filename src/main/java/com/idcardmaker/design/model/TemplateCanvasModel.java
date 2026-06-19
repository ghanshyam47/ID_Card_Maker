package com.idcardmaker.design.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TemplateCanvasModel {

    private String name = "Untitled Template";
    private double canvasWidth = 1016;
    private double canvasHeight = 638;
    private String backgroundColor = "#ffffff";
    private final List<DesignElement> elements = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null || name.isBlank() ? "Untitled Template" : name;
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

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor == null ? "#ffffff" : backgroundColor;
    }

    public List<DesignElement> getElements() {
        return elements;
    }

    public void setElements(List<DesignElement> newElements) {
        elements.clear();
        if (newElements != null) {
            newElements.stream().map(DesignElement::copy).forEach(elements::add);
        }
    }

    public TemplateCanvasModel copy() {
        TemplateCanvasModel copy = new TemplateCanvasModel();
        copy.setName(name);
        copy.setCanvasWidth(canvasWidth);
        copy.setCanvasHeight(canvasHeight);
        copy.setBackgroundColor(backgroundColor);
        copy.setElements(elements);
        return copy;
    }
}
