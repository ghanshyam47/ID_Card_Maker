package com.idcardmaker.design.ui;

import com.idcardmaker.model.DesignTemplateModel;
import com.idcardmaker.service.TemplateRepository;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

import java.nio.file.Path;

public final class TemplateGalleryCell extends ListCell<Path> {

    private final TemplateRepository repository = new TemplateRepository();
    private final TemplateRenderer renderer = new TemplateRenderer();

    @Override
    protected void updateItem(Path item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setGraphic(null);
            setText(null);
            return;
        }

        DesignTemplateModel model;
        try {
            model = repository.load(item);
        } catch (Exception ex) {
            setGraphic(simpleCard(item.getFileName().toString(), "Unable to preview"));
            return;
        }

        StackPane preview = renderer.renderThumbnail(model);
        preview.setPrefSize(160, 100);
        preview.setMaxSize(160, 100);
        setGraphic(card(item.getFileName().toString(), preview));
        setText(null);
    }

    private BorderPane card(String title, StackPane preview) {
        Label label = new Label(title);
        label.setFont(Font.font(12));
        label.setWrapText(true);
        BorderPane card = new BorderPane();
        card.setPadding(new Insets(8));
        card.setTop(label);
        card.setCenter(preview);
        BorderPane.setAlignment(label, Pos.CENTER_LEFT);
        return card;
    }

    private BorderPane simpleCard(String title, String subtitle) {
        Label label = new Label(title);
        Label note = new Label(subtitle);
        note.setTextFill(Color.web("#64748b"));
        BorderPane card = new BorderPane();
        card.setPadding(new Insets(8));
        card.setTop(label);
        card.setCenter(note);
        return card;
    }

    private static final class TemplateRenderer {
        StackPane renderThumbnail(DesignTemplateModel model) {
            Rectangle bg = new Rectangle(model.getCanvasWidth() / 5.0, model.getCanvasHeight() / 5.0);
            bg.setFill(Color.web(model.getBackgroundColor()));
            Label label = new Label(model.getName());
            label.setTextFill(Color.web("#0f172a"));
            StackPane preview = new StackPane(bg, label);
            preview.setStyle("-fx-border-color: #cbd5e1; -fx-border-radius: 8; -fx-background-radius: 8;");
            return preview;
        }
    }
}
