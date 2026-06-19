package com.idcardmaker.engine;

import com.idcardmaker.model.CardRecord;
import com.idcardmaker.model.TemplateDocument;
import com.idcardmaker.service.TemplateBinder;
import com.idcardmaker.service.TemplateBinder.PhotoStyle;
import javafx.application.Platform;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.transform.Scale;

import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

public final class SnapshotRenderer {

    private final TemplateBinder binder;

    public SnapshotRenderer(TemplateBinder binder) {
        this.binder = binder;
    }

    public Image render(TemplateDocument template, CardRecord record, Path photoDirectory, PhotoStyle style, double scale) {
        AtomicReference<Image> imageRef = new AtomicReference<>();
        AtomicReference<RuntimeException> errorRef = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        Runnable action = () -> {
            try {
                binder.applyRecord(template, record, photoDirectory, style);
                template.getRoot().applyCss();
                template.getRoot().layout();

                SnapshotParameters parameters = new SnapshotParameters();
                parameters.setTransform(new Scale(scale, scale));

                double width = Math.max(1.0, template.getRoot().prefWidth(-1));
                double height = Math.max(1.0, template.getRoot().prefHeight(-1));
                WritableImage output = new WritableImage((int) Math.ceil(width * scale), (int) Math.ceil(height * scale));
                imageRef.set(template.getRoot().snapshot(parameters, output));
            } catch (RuntimeException ex) {
                errorRef.set(ex);
            } finally {
                latch.countDown();
            }
        };

        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
            try {
                latch.await();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Snapshot rendering interrupted", ex);
            }
        }

        if (errorRef.get() != null) {
            throw errorRef.get();
        }
        return imageRef.get();
    }
}
