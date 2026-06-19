package com.idcardmaker.engine;

import com.idcardmaker.model.TemplateBundle;
import com.idcardmaker.model.TemplateDocument;
import com.idcardmaker.model.TemplateFieldDescriptor;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class TemplateLoaderEngine {

    public TemplateDocument load(Path fxmlFile) throws IOException {
        FXMLLoader loader = createLoader(fxmlFile);
        Parent root = loader.load();
        Scene scene = new Scene(root);
        Map<String, Node> namespace = new HashMap<>();
        loader.getNamespace().forEach((key, value) -> {
            if (value instanceof Node node) {
                namespace.put(key, node);
            }
        });
        List<TemplateFieldDescriptor> fields = discoverFields(namespace);
        String orientation = root.prefWidth(-1) >= root.prefHeight(-1) ? "LANDSCAPE" : "PORTRAIT";
        return new TemplateDocument(fxmlFile, root, scene, namespace, fields, orientation, false);
    }

    public TemplateBundle loadDual(Path frontFxml, Path backFxml) throws IOException {
        return new TemplateBundle(load(frontFxml), load(backFxml));
    }

    public List<TemplateFieldDescriptor> discoverFields(Map<String, Node> namespace) {
        List<TemplateFieldDescriptor> fields = new ArrayList<>();
        namespace.forEach((key, node) -> {
            if (key == null || key.isBlank()) return;
            String type = node == null ? "Unknown" : node.getClass().getSimpleName();
            if (isTextualNode(node) || key.startsWith("lbl") || key.startsWith("txt") || key.startsWith("field")) {
                fields.add(new TemplateFieldDescriptor(key, type));
            }
        });
        return fields;
    }

    private FXMLLoader createLoader(Path fxmlFile) throws IOException {
        URL url = fxmlFile.toUri().toURL();
        FXMLLoader loader = new FXMLLoader(url);
        loader.setClassLoader(getClass().getClassLoader());
        return loader;
    }

    private boolean isTextualNode(Node node) {
        return node instanceof javafx.scene.control.Labeled
                || node instanceof javafx.scene.text.Text
                || node instanceof javafx.scene.control.TextInputControl;
    }
}
