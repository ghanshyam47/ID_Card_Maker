package com.idcardmaker.design.ui;

import com.idcardmaker.model.DesignElementModel;
import com.idcardmaker.model.DesignTemplateModel;
import com.idcardmaker.model.TemplateElementType;
import com.idcardmaker.service.TemplateRepository;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

public final class DesignWorkspacePane extends StackPane {

    private final ScrollPane scrollPane = new ScrollPane();
    private final Pane surface = new Pane();
    private final Map<String, Node> nodeMap = new LinkedHashMap<>();
    private final TemplateRepository repository = new TemplateRepository();
    private DesignTemplateModel template = new DesignTemplateModel();
    private String selectedElementId;
    private Consumer<DesignElementModel> selectionListener = element -> {};
    private Runnable changeListener = () -> {};

    public DesignWorkspacePane() {
        surface.setPrefSize(template.getCanvasWidth(), template.getCanvasHeight());
        surface.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, javafx.geometry.Insets.EMPTY)));
        scrollPane.setContent(surface);
        scrollPane.setFitToHeight(false);
        scrollPane.setFitToWidth(false);
        scrollPane.setPannable(true);
        getChildren().add(scrollPane);
        redraw();
    }

    public ScrollPane getScrollPane() {
        return scrollPane;
    }

    public Pane getSurface() {
        return surface;
    }

    public DesignTemplateModel getTemplate() {
        return template;
    }

    public void setTemplate(DesignTemplateModel template) {
        this.template = template == null ? new DesignTemplateModel() : template.copy();
        this.selectedElementId = null;
        redraw();
    }

    public void setSelectionListener(Consumer<DesignElementModel> listener) {
        this.selectionListener = listener == null ? element -> {} : listener;
    }

    public void setChangeListener(Runnable changeListener) {
        this.changeListener = changeListener == null ? () -> {} : changeListener;
    }

    public DesignElementModel getSelectedElement() {
        if (selectedElementId == null) {
            return null;
        }
        return template.getElements().stream().filter(element -> selectedElementId.equals(element.getId())).findFirst().orElse(null);
    }

    public void select(DesignElementModel element) {
        selectedElementId = element == null ? null : element.getId();
        selectionListener.accept(element);
        redraw();
    }

    public DesignElementModel addElement(TemplateElementType type) {
        DesignElementModel element = new DesignElementModel();
        element.setId(UUID.randomUUID().toString());
        element.setType(type);
        element.setX(48 + template.getElements().size() * 16.0);
        element.setY(48 + template.getElements().size() * 14.0);
        switch (type) {
            case SHAPE_RECTANGLE, BACKGROUND_BLOCK -> {
                element.setWidth(220);
                element.setHeight(90);
                element.setFillColor(type == TemplateElementType.BACKGROUND_BLOCK ? "#dbeafe" : "#ffffff");
            }
            case SHAPE_CIRCLE -> {
                element.setWidth(120);
                element.setHeight(120);
                element.setFillColor("#ffffff");
            }
            case SHAPE_LINE -> {
                element.setWidth(200);
                element.setHeight(0);
                element.setStrokeWidth(2.0);
            }
            case STATIC_IMAGE, PROFILE_IMAGE -> {
                element.setWidth(120);
                element.setHeight(120);
                element.setText("IMAGE");
            }
            case DATA_FIELD -> {
                element.setWidth(180);
                element.setHeight(42);
                element.setText("[Field]");
                element.setBindingKey("name");
                element.setFillColor("#ffffff");
            }
            case STATIC_TEXT -> {
                element.setWidth(240);
                element.setHeight(40);
                element.setText("Organization Name");
            }
        }
        template.getElements().add(element);
        select(element);
        fireChanged();
        return element;
    }

    public void deleteSelected() {
        DesignElementModel selected = getSelectedElement();
        if (selected == null) {
            return;
        }
        template.getElements().removeIf(element -> Objects.equals(element.getId(), selected.getId()));
        selectedElementId = null;
        fireChanged();
        redraw();
    }

    public void redraw() {
        surface.getChildren().clear();
        surface.setPrefSize(template.getCanvasWidth(), template.getCanvasHeight());
        surface.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        surface.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        surface.setBackground(new Background(new BackgroundFill(Color.web(template.getBackgroundColor()), CornerRadii.EMPTY, javafx.geometry.Insets.EMPTY)));
        nodeMap.clear();

        for (DesignElementModel element : template.getElements()) {
            Node node = createNode(element);
            nodeMap.put(element.getId(), node);
            surface.getChildren().add(node);
            installDragResizeHandlers(node, element);
            if (Objects.equals(element.getId(), selectedElementId)) {
                surface.getChildren().add(createSelectionOverlay(element));
            }
        }
    }

    public void loadFrom(PathAccessor accessor) {
        DesignTemplateModel loaded = accessor.load();
        if (loaded != null) {
            setTemplate(loaded);
        }
    }

    public void setCanvasSize(double width, double height) {
        template.setCanvasWidth(width);
        template.setCanvasHeight(height);
        fireChanged();
        redraw();
    }

    public void setBackgroundColor(String color) {
        template.setBackgroundColor(color);
        fireChanged();
        redraw();
    }

    public void refreshSelection() {
        if (getSelectedElement() != null) {
            selectionListener.accept(getSelectedElement());
        }
        redraw();
    }

    public void applySelected(Consumer<DesignElementModel> mutator) {
        DesignElementModel selected = getSelectedElement();
        if (selected == null || mutator == null) {
            return;
        }
        mutator.accept(selected);
        fireChanged();
        redraw();
    }

    public DesignTemplateModel snapshotTemplate() {
        return template.copy();
    }

    private Node createNode(DesignElementModel element) {
        return switch (element.getType()) {
            case SHAPE_RECTANGLE, BACKGROUND_BLOCK -> rectangle(element, false);
            case SHAPE_CIRCLE -> circle(element);
            case SHAPE_LINE -> line(element);
            case STATIC_TEXT, DATA_FIELD -> text(element);
            case STATIC_IMAGE, PROFILE_IMAGE -> placeholderImage(element);
        };
    }

    private Node rectangle(DesignElementModel element, boolean dashed) {
        Rectangle rectangle = new Rectangle(element.getWidth(), element.getHeight());
        rectangle.setArcWidth(element.getArcWidth());
        rectangle.setArcHeight(element.getArcHeight());
        rectangle.setFill(Color.web(element.getFillColor()));
        rectangle.setStroke(Color.web(element.getStrokeColor()));
        rectangle.setStrokeWidth(element.getStrokeWidth());
        if (dashed) {
            rectangle.getStrokeDashArray().setAll(10.0, 6.0);
        }
        return rectangle;
    }

    private Node circle(DesignElementModel element) {
        Circle circle = new Circle(Math.min(element.getWidth(), element.getHeight()) / 2.0);
        circle.setFill(Color.web(element.getFillColor()));
        circle.setStroke(Color.web(element.getStrokeColor()));
        circle.setStrokeWidth(element.getStrokeWidth());
        return circle;
    }

    private Node line(DesignElementModel element) {
        Line line = new Line(0, 0, element.getWidth(), element.getHeight());
        line.setStroke(Color.web(element.getStrokeColor()));
        line.setStrokeWidth(Math.max(1.0, element.getStrokeWidth()));
        return line;
    }

    private Node text(DesignElementModel element) {
        Label label = new Label();
        label.setText(element.getType() == TemplateElementType.DATA_FIELD ? fieldPreviewText(element) : element.getText());
        label.setWrapText(true);
        label.setPrefSize(element.getWidth(), element.getHeight());
        label.setAlignment(Pos.CENTER);
        label.setFont(Font.font(element.getFontFamily(), element.isBold() ? FontWeight.BOLD : FontWeight.NORMAL, element.getFontSize()));
        label.setTextFill(Color.web(element.getTextColor()));
        label.setBackground(Background.EMPTY);
        return label;
    }

    private Node placeholderImage(DesignElementModel element) {
        StackPane pane = new StackPane();
        pane.setPrefSize(element.getWidth(), element.getHeight());
        Rectangle rectangle = new Rectangle(element.getWidth(), element.getHeight());
        rectangle.setArcWidth(element.getArcWidth() <= 0 ? 12 : element.getArcWidth());
        rectangle.setArcHeight(element.getArcHeight() <= 0 ? 12 : element.getArcHeight());
        rectangle.setFill(Color.web(element.getFillColor()));
        rectangle.setStroke(Color.web(element.getStrokeColor()));
        rectangle.getStrokeDashArray().setAll(8.0, 6.0);
        Label label = new Label(element.getType() == TemplateElementType.PROFILE_IMAGE ? "PROFILE PHOTO" : "IMAGE SLOT");
        label.setTextFill(Color.web("#64748b"));
        pane.getChildren().addAll(rectangle, label);
        return pane;
    }

    private String fieldPreviewText(DesignElementModel element) {
        if (element.getBindingKey() == null || element.getBindingKey().isBlank()) {
            return "[Field]";
        }
        return "{" + element.getBindingKey() + "}";
    }

    private void installDragResizeHandlers(Node node, DesignElementModel element) {
        final double[] offset = new double[2];
        node.setOnMousePressed(event -> {
            if (event.getButton() != MouseButton.PRIMARY) return;
            select(element);
            offset[0] = event.getSceneX() - element.getX();
            offset[1] = event.getSceneY() - element.getY();
            event.consume();
        });
        node.setOnMouseDragged(event -> {
            if (event.getButton() != MouseButton.PRIMARY && !event.isPrimaryButtonDown()) return;
            element.setX(clamp(event.getSceneX() - offset[0], 0, template.getCanvasWidth() - Math.max(8, element.getWidth())));
            element.setY(clamp(event.getSceneY() - offset[1], 0, template.getCanvasHeight() - Math.max(8, element.getHeight())));
            fireChanged();
            redraw();
            event.consume();
        });
    }

    private Node createSelectionOverlay(DesignElementModel element) {
        Rectangle overlay = new Rectangle(element.getWidth(), element.getHeight());
        overlay.setFill(Color.TRANSPARENT);
        overlay.setStroke(Color.web("#2563eb"));
        overlay.getStrokeDashArray().setAll(6.0, 4.0);
        overlay.setMouseTransparent(true);
        Group group = new Group(overlay);
        group.setLayoutX(element.getX());
        group.setLayoutY(element.getY());
        return group;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void fireChanged() {
        changeListener.run();
    }

    public interface PathAccessor {
        DesignTemplateModel load();
    }
}
