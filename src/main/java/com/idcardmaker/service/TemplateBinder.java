package com.idcardmaker.service;

import com.idcardmaker.model.CardRecord;
import com.idcardmaker.model.TemplateDocument;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.control.TextInputControl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

public final class TemplateBinder {

    public enum PhotoStyle {
        SQUARE_RECTANGLE,
        PERFECT_CIRCLE,
        OCTAGON,
        ROUNDED_RECTANGLE
    }

    public void applyRecord(TemplateDocument template, CardRecord record, Path photoDirectory, PhotoStyle photoStyle) {
        Map<String, Node> namespace = template.getNamespace();
        namespace.forEach((fxId, node) -> applyValue(node, ""));
        record.getFields().forEach((fxId, value) -> applyValue(namespace.get(fxId), value));

        Node photoNode = namespace.get("idPhoto");
        if (photoNode instanceof ImageView imageView) {
            setPhoto(imageView, resolvePhoto(record, photoDirectory), photoStyle);
        }
    }

    public Path resolvePhoto(CardRecord record, Path photoDirectory) {
        if (photoDirectory == null) return null;
        String baseName = sanitize(record.getIdValue());
        String[] extensions = {".jpg", ".jpeg", ".png", ".bmp"};
        for (String ext : extensions) {
            Path candidate = photoDirectory.resolve(baseName + ext);
            if (Files.exists(candidate)) return candidate;
        }
        return null;
    }

    public void setPhoto(ImageView view, Path imagePath, PhotoStyle style) {
        if (view == null) return;
        if (imagePath != null) {
            view.setImage(new Image(imagePath.toUri().toString(), false));
        } else {
            view.setImage(null);
            view.setClip(null);
        }
        applyMask(view, style);
        view.setPreserveRatio(true);
    }

    private void applyValue(Node node, String value) {
        if (node == null) return;
        String text = value == null ? "" : value;
        if (node instanceof Labeled labeled) {
            labeled.setText(text);
        } else if (node instanceof Text txt) {
            txt.setText(text);
        } else if (node instanceof TextInputControl input) {
            input.setText(text);
        }
    }

    private void applyMask(ImageView imageView, PhotoStyle style) {
        double width = imageView.getFitWidth() > 0 ? imageView.getFitWidth() : 160;
        double height = imageView.getFitHeight() > 0 ? imageView.getFitHeight() : 160;

        switch (style) {
            case PERFECT_CIRCLE -> {
                Circle circle = new Circle(width / 2.0, height / 2.0, Math.min(width, height) / 2.0);
                imageView.setClip(circle);
            }
            case OCTAGON -> {
                double inset = Math.min(width, height) * 0.22;
                Polygon polygon = new Polygon(
                        inset, 0.0,
                        width - inset, 0.0,
                        width, inset,
                        width, height - inset,
                        width - inset, height,
                        inset, height,
                        0.0, height - inset,
                        0.0, inset
                );
                imageView.setClip(polygon);
            }
            case ROUNDED_RECTANGLE -> {
                Rectangle rectangle = new Rectangle(width, height);
                rectangle.setArcWidth(Math.max(18.0, width * 0.12));
                rectangle.setArcHeight(Math.max(18.0, height * 0.12));
                imageView.setClip(rectangle);
            }
            default -> imageView.setClip(new Rectangle(width, height));
        }
    }

    private String sanitize(String value) {
        if (value == null || value.isBlank()) return "record";
        return value.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9._-]", "_");
    }
}
