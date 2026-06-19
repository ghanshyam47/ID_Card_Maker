package com.idcardmaker.design.service;

import com.idcardmaker.model.DesignTemplateModel;
import com.idcardmaker.model.DesignElementModel;
import com.idcardmaker.model.TemplateElementType;
import com.idcardmaker.model.CardRecord;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class TemplateDesignRenderer {

    public Pane createPreview(DesignTemplateModel template, CardRecord record, Image profileImage) {
        Pane canvas = new Pane();
        canvas.setPrefSize(template.getCanvasWidth(), template.getCanvasHeight());
        canvas.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        canvas.setBackground(new Background(new BackgroundFill(color(template.getBackgroundColor()), CornerRadii.EMPTY, javafx.geometry.Insets.EMPTY)));

        for (DesignElementModel element : template.getElements()) {
            Node node = createNode(element, record, profileImage);
            node.setLayoutX(element.getX());
            node.setLayoutY(element.getY());
            node.setRotate(element.getRotate());
            node.setOpacity(element.getOpacity());
            canvas.getChildren().add(node);
        }
        return canvas;
    }

    public String resolveFieldValue(DesignElementModel element, CardRecord record) {
        if (element == null) return "";
        if (element.getType() == TemplateElementType.PROFILE_IMAGE) {
            return element.getText();
        }
        if (element.getType() == TemplateElementType.DATA_FIELD) {
            String key = element.getBindingKey();
            if (record != null && key != null && !key.isBlank()) {
                String value = record.getField(key);
                if (value != null && !value.isBlank()) {
                    return value;
                }
            }
            return key == null || key.isBlank() ? "FIELD" : key;
        }
        return element.getText();
    }

    private Node createNode(DesignElementModel element, CardRecord record, Image profileImage) {
        return switch (element.getType()) {
            case BACKGROUND_BLOCK, SHAPE_RECTANGLE -> rectangleNode(element);
            case SHAPE_CIRCLE -> circleNode(element);
            case SHAPE_LINE -> lineNode(element);
            case STATIC_TEXT, DATA_FIELD -> textNode(element, resolveFieldValue(element, record));
            case STATIC_IMAGE, PROFILE_IMAGE -> imageNode(element, profileImage);
        };
    }

    private Node rectangleNode(DesignElementModel element) {
        Rectangle rectangle = new Rectangle(element.getWidth(), element.getHeight());
        rectangle.setArcWidth(element.getArcWidth());
        rectangle.setArcHeight(element.getArcHeight());
        rectangle.setFill(color(element.getFillColor()));
        rectangle.setStroke(color(element.getStrokeColor()));
        rectangle.setStrokeWidth(element.getStrokeWidth());
        if (element.getType() == TemplateElementType.STATIC_IMAGE) {
            rectangle.getStrokeDashArray().setAll(8.0, 6.0);
            Label label = new Label(element.getText().isBlank() ? "LOGO" : element.getText());
            label.setTextFill(Color.web("#64748b"));
            return wrap(rectangle, label);
        }
        return rectangle;
    }

    private Node circleNode(DesignElementModel element) {
        Circle circle = new Circle(Math.min(element.getWidth(), element.getHeight()) / 2.0);
        circle.setFill(color(element.getFillColor()));
        circle.setStroke(color(element.getStrokeColor()));
        circle.setStrokeWidth(element.getStrokeWidth());
        return circle;
    }

    private Node lineNode(DesignElementModel element) {
        Line line = new Line(0, 0, element.getWidth(), element.getHeight());
        line.setStroke(color(element.getStrokeColor()));
        line.setStrokeWidth(Math.max(1.0, element.getStrokeWidth()));
        return line;
    }

    private Node textNode(DesignElementModel element, String textValue) {
        Label label = new Label(textValue == null ? "" : textValue);
        label.setWrapText(true);
        label.setTextFill(color(element.getTextColor()));
        label.setFont(fontFor(element));
        label.setTextAlignment(textAlignment(null));
        label.setAlignment(alignment(null));
        label.setPrefSize(element.getWidth(), element.getHeight());
        label.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        label.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        label.setStyle("-fx-background-color: transparent;");
        return label;
    }

    private Node imageNode(DesignElementModel element, Image profileImage) {
        if (profileImage != null) {
            ImageView view = new ImageView(profileImage);
            view.setFitWidth(element.getWidth());
            view.setFitHeight(element.getHeight());
            view.setPreserveRatio(true);
            view.setSmooth(true);
            return view;
        }

        Rectangle rectangle = new Rectangle(element.getWidth(), element.getHeight());
        rectangle.setArcWidth(element.getArcWidth());
        rectangle.setArcHeight(element.getArcHeight());
        rectangle.setFill(color(element.getFillColor()));
        rectangle.setStroke(color(element.getStrokeColor()));
        rectangle.setStrokeWidth(element.getStrokeWidth());
        rectangle.getStrokeDashArray().setAll(8.0, 6.0);
        Label label = new Label(element.getText().isBlank() ? "PHOTO" : element.getText());
        label.setTextFill(Color.web("#64748b"));
        return wrap(rectangle, label);
    }

    private Node wrap(Node base, Node overlay) {
        StackPane stack = new StackPane(base, overlay);
        double width = 160;
        double height = 160;
        
        if (base instanceof Region region) {
            if (region.getPrefWidth() > 0) width = region.getPrefWidth();
            if (region.getPrefHeight() > 0) height = region.getPrefHeight();
        } else if (base instanceof javafx.scene.shape.Rectangle rect) {
            width = rect.getWidth() > 0 ? rect.getWidth() : 160;
            height = rect.getHeight() > 0 ? rect.getHeight() : 160;
        }
        
        stack.setPrefSize(width, height);
        StackPane.setAlignment(overlay, Pos.CENTER);
        return stack;
    }

    private Font fontFor(DesignElementModel element) {
        FontWeight weight = element.isBold() ? FontWeight.BOLD : FontWeight.NORMAL;
        FontPosture posture = element.isItalic() ? FontPosture.ITALIC : FontPosture.REGULAR;
        String family = element.getFontFamily() == null || element.getFontFamily().isBlank() ? "System" : element.getFontFamily();
        return Font.font(family, weight, posture, element.getFontSize());
    }

    private TextAlignment textAlignment(String alignment) {
        return switch (alignment == null ? "CENTER" : alignment.toUpperCase(Locale.ROOT)) {
            case "LEFT" -> TextAlignment.LEFT;
            case "RIGHT" -> TextAlignment.RIGHT;
            default -> TextAlignment.CENTER;
        };
    }

    private Pos alignment(String alignment) {
        return switch (alignment == null ? "CENTER" : alignment.toUpperCase(Locale.ROOT)) {
            case "LEFT" -> Pos.CENTER_LEFT;
            case "RIGHT" -> Pos.CENTER_RIGHT;
            default -> Pos.CENTER;
        };
    }

    private Color color(String value) {
        try {
            return value == null || value.isBlank() ? Color.TRANSPARENT : Color.web(value);
        } catch (Exception ex) {
            return Color.TRANSPARENT;
        }
    }

    public Image resolveImageFromPath(String pathValue) {
        if (pathValue == null || pathValue.isBlank()) {
            return null;
        }
        Path path = Path.of(pathValue);
        if (!Files.exists(path)) {
            return null;
        }
        return new Image(path.toUri().toString(), false);
    }
}
