package com.idcardmaker.model;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class TemplateDocument {
    private final Path templatePath;
    private final Parent root;
    private final Scene scene;
    private final Map<String, Node> namespace;
    private final List<TemplateFieldDescriptor> textFields;
    private final String orientation;
    private final boolean dualSided;

    public TemplateDocument(Path templatePath, Parent root, Scene scene, Map<String, Node> namespace,
                            List<TemplateFieldDescriptor> textFields, String orientation, boolean dualSided) {
        this.templatePath = templatePath;
        this.root = root;
        this.scene = scene;
        this.namespace = namespace;
        this.textFields = textFields;
        this.orientation = orientation;
        this.dualSided = dualSided;
    }

    public Path getTemplatePath() { return templatePath; }
    public Parent getRoot() { return root; }
    public Scene getScene() { return scene; }
    public Map<String, Node> getNamespace() { return namespace; }
    public List<TemplateFieldDescriptor> getTextFields() { return Collections.unmodifiableList(textFields); }
    public List<String> getTextFieldIds() { return textFields.stream().map(TemplateFieldDescriptor::fxId).toList(); }
    public String getOrientation() { return orientation; }
    public boolean isDualSided() { return dualSided; }
}

