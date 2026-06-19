package com.idcardmaker.design.ui;

import javafx.beans.binding.Bindings;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Optional;

public final class PhotoCropDialog {

    public Optional<Image> showAndCrop(Stage owner, Image image) {
        if (owner == null || image == null) {
            return Optional.empty();
        }

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle("Photo Editor & Cropper");

        ImageView imageView = new ImageView(image);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setFitWidth(Math.min(760, image.getWidth()));
        imageView.setFitHeight(Math.min(540, image.getHeight()));

        Slider zoom = new Slider(0.5, 2.5, 1.0);
        Slider rotate = new Slider(-180, 180, 0);
        Slider brightness = new Slider(-1, 1, 0);
        Slider contrast = new Slider(-1, 1, 0);

        ColorAdjust effect = new ColorAdjust();
        effect.brightnessProperty().bind(brightness.valueProperty());
        effect.contrastProperty().bind(contrast.valueProperty());
        imageView.setEffect(effect);
        imageView.scaleXProperty().bind(zoom.valueProperty());
        imageView.scaleYProperty().bind(zoom.valueProperty());
        imageView.rotateProperty().bind(rotate.valueProperty());

        Rectangle cropBox = new Rectangle(image.getWidth() * 0.45, image.getHeight() * 0.65);
        cropBox.setFill(Color.color(0.15, 0.45, 0.95, 0.18));
        cropBox.setStroke(Color.web("#2563eb"));
        cropBox.setStrokeWidth(2);
        cropBox.setArcWidth(8);
        cropBox.setArcHeight(8);
        cropBox.setManaged(false);
        cropBox.setX(0);
        cropBox.setY(0);

        Pane overlay = new Pane(cropBox);
        overlay.setPickOnBounds(false);

        StackPane imageLayer = new StackPane(imageView, overlay);
        imageLayer.setAlignment(Pos.CENTER);
        imageLayer.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        imageLayer.setPrefSize(imageView.getFitWidth(), imageView.getFitHeight());

        double[] dragAnchor = new double[2];
        cropBox.setOnMousePressed(event -> {
            if (event.getButton() != MouseButton.PRIMARY) return;
            dragAnchor[0] = event.getX() - cropBox.getX();
            dragAnchor[1] = event.getY() - cropBox.getY();
            event.consume();
        });
        cropBox.setOnMouseDragged(event -> {
            if (event.getButton() != MouseButton.PRIMARY && !event.isPrimaryButtonDown()) return;
            cropBox.setX(clamp(event.getX() - dragAnchor[0], 0, imageView.getBoundsInParent().getWidth() - cropBox.getWidth()));
            cropBox.setY(clamp(event.getY() - dragAnchor[1], 0, imageView.getBoundsInParent().getHeight() - cropBox.getHeight()));
            event.consume();
        });

        Rectangle resizeHandle = new Rectangle(16, 16, Color.WHITE);
        resizeHandle.setStroke(Color.web("#2563eb"));
        resizeHandle.setArcWidth(4);
        resizeHandle.setArcHeight(4);
        resizeHandle.setTranslateX(cropBox.getWidth() - 8);
        resizeHandle.setTranslateY(cropBox.getHeight() - 8);
        resizeHandle.setManaged(false);
        overlay.getChildren().add(resizeHandle);
        resizeHandle.layoutXProperty().bind(cropBox.xProperty().add(cropBox.widthProperty()).subtract(8));
        resizeHandle.layoutYProperty().bind(cropBox.yProperty().add(cropBox.heightProperty()).subtract(8));

        final double[] resizeAnchor = new double[2];
        resizeHandle.setOnMousePressed(event -> {
            if (event.getButton() != MouseButton.PRIMARY) return;
            resizeAnchor[0] = event.getSceneX();
            resizeAnchor[1] = event.getSceneY();
            event.consume();
        });
        resizeHandle.setOnMouseDragged(event -> {
            if (event.getButton() != MouseButton.PRIMARY && !event.isPrimaryButtonDown()) return;
            double dx = event.getSceneX() - resizeAnchor[0];
            double dy = event.getSceneY() - resizeAnchor[1];
            cropBox.setWidth(clamp(cropBox.getWidth() + dx, 40, imageView.getBoundsInParent().getWidth() - cropBox.getX()));
            cropBox.setHeight(clamp(cropBox.getHeight() + dy, 40, imageView.getBoundsInParent().getHeight() - cropBox.getY()));
            resizeAnchor[0] = event.getSceneX();
            resizeAnchor[1] = event.getSceneY();
            event.consume();
        });

        VBox controls = new VBox(10,
                sliderRow("Zoom", zoom),
                sliderRow("Rotate", rotate),
                sliderRow("Brightness", brightness),
                sliderRow("Contrast", contrast));
        controls.setPadding(new Insets(12));
        controls.setPrefWidth(320);

        Button apply = new Button("Apply Crop");
        Button cancel = new Button("Cancel");
        HBox buttons = new HBox(10, apply, cancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        controls.getChildren().add(buttons);

        final Image[] result = new Image[1];
        apply.setOnAction(evt -> {
            result[0] = crop(image, cropBox, imageView);
            dialog.close();
        });
        cancel.setOnAction(evt -> dialog.close());

        BorderPane root = new BorderPane();
        root.setCenter(imageLayer);
        root.setRight(controls);
        BorderPane.setMargin(imageLayer, new Insets(16));
        Scene scene = new Scene(root, 1120, 760);
        dialog.setScene(scene);
        dialog.showAndWait();
        return Optional.ofNullable(result[0]);
    }

    private VBox sliderRow(String title, Slider slider) {
        Label label = new Label(title);
        slider.setPrefWidth(220);
        return new VBox(4, label, slider);
    }

    private Image crop(Image source, Rectangle cropBox, ImageView view) {
        Bounds bounds = view.getBoundsInParent();
        double sourceWidth = source.getWidth();
        double sourceHeight = source.getHeight();
        double ratioX = sourceWidth / bounds.getWidth();
        double ratioY = sourceHeight / bounds.getHeight();
        int x = (int) Math.max(0, Math.round(cropBox.getX() * ratioX));
        int y = (int) Math.max(0, Math.round(cropBox.getY() * ratioY));
        int w = (int) Math.max(1, Math.round(cropBox.getWidth() * ratioX));
        int h = (int) Math.max(1, Math.round(cropBox.getHeight() * ratioY));

        PixelReader reader = source.getPixelReader();
        if (reader == null) {
            return source;
        }
        WritableImage cropped = new WritableImage(reader, clampInt(x, 0, (int) sourceWidth - 1), clampInt(y, 0, (int) sourceHeight - 1), clampInt(w, 1, (int) sourceWidth - x), clampInt(h, 1, (int) sourceHeight - y));
        return cropped;
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
