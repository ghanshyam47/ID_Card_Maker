package com.idcardmaker.design.export;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.transform.Scale;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * SnapshotExporter provides high-quality graphics export functionality.
 * 
 * Features:
 * - Export JavaFX nodes to PNG files
 * - Apply 3x scale transform for high-DPI output (300 DPI quality)
 * - Support for off-screen rendering (no display required)
 * - Automatic directory creation
 * 
 * Usage:
 *   SnapshotExporter exporter = new SnapshotExporter();
 *   exporter.exportNodeToPNG(canvasNode, "output/card_1.png");
 */
public class SnapshotExporter {

    // Scale multiplier for professional print-ready quality
    // 3.0x scale produces crisp 300 DPI output from screen resolution
    private static final double EXPORT_SCALE = 3.0;

    /**
     * Exports a JavaFX Node to a PNG file at 3x scale (300 DPI equivalent).
     * 
     * @param node     The JavaFX Node to export (e.g., DesignCanvas)
     * @param filePath The destination file path (e.g., "output/card.png")
     * @throws IOException If an I/O error occurs during writing
     */
    public void exportNodeToPNG(Node node, String filePath) throws IOException {
        if (node == null) {
            throw new IllegalArgumentException("Node cannot be null");
        }

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        // Create parent directories if they don't exist
        File file = new File(filePath);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        // Configure snapshot parameters with 3x scale for professional quality
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setTransform(new Scale(EXPORT_SCALE, EXPORT_SCALE));

        // Capture node as image
        WritableImage writableImage = node.snapshot(parameters, null);

        if (writableImage == null) {
            throw new IOException("Failed to capture snapshot from node");
        }

        // Convert to BufferedImage for PNG encoding
        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(writableImage, null);

        // Write to file
        if (!ImageIO.write(bufferedImage, "png", file)) {
            throw new IOException("Failed to write PNG file: " + filePath);
        }
    }

    /**
     * Exports a JavaFX Node to a PNG file with custom scale.
     * 
     * @param node     The JavaFX Node to export
     * @param filePath The destination file path
     * @param scale    The scale multiplier (e.g., 2.0 for 2x, 3.0 for 3x)
     * @throws IOException If an I/O error occurs during writing
     */
    public void exportNodeToPNG(Node node, String filePath, double scale) throws IOException {
        if (node == null) {
            throw new IllegalArgumentException("Node cannot be null");
        }

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        if (scale <= 0.0) {
            throw new IllegalArgumentException("Scale must be positive");
        }

        // Create parent directories if they don't exist
        File file = new File(filePath);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        // Configure snapshot parameters with custom scale
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setTransform(new Scale(scale, scale));

        // Capture node as image
        WritableImage writableImage = node.snapshot(parameters, null);

        if (writableImage == null) {
            throw new IOException("Failed to capture snapshot from node");
        }

        // Convert to BufferedImage for PNG encoding
        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(writableImage, null);

        // Write to file
        if (!ImageIO.write(bufferedImage, "png", file)) {
            throw new IOException("Failed to write PNG file: " + filePath);
        }
    }

    /**
     * Exports a JavaFX Node to a JPEG file at 3x scale.
     * 
     * @param node     The JavaFX Node to export
     * @param filePath The destination file path
     * @throws IOException If an I/O error occurs during writing
     */
    public void exportNodeToJPEG(Node node, String filePath) throws IOException {
        exportNodeToJPEG(node, filePath, EXPORT_SCALE);
    }

    /**
     * Exports a JavaFX Node to a JPEG file with custom scale.
     * 
     * @param node     The JavaFX Node to export
     * @param filePath The destination file path
     * @param scale    The scale multiplier
     * @throws IOException If an I/O error occurs during writing
     */
    public void exportNodeToJPEG(Node node, String filePath, double scale) throws IOException {
        if (node == null) {
            throw new IllegalArgumentException("Node cannot be null");
        }

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        if (scale <= 0.0) {
            throw new IllegalArgumentException("Scale must be positive");
        }

        // Create parent directories if they don't exist
        File file = new File(filePath);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        // Configure snapshot parameters with custom scale
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setTransform(new Scale(scale, scale));

        // Capture node as image
        WritableImage writableImage = node.snapshot(parameters, null);

        if (writableImage == null) {
            throw new IOException("Failed to capture snapshot from node");
        }

        // Convert to BufferedImage for JPEG encoding
        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(writableImage, null);

        // Write to file
        if (!ImageIO.write(bufferedImage, "jpg", file)) {
            throw new IOException("Failed to write JPEG file: " + filePath);
        }
    }

    /**
     * Returns the default export scale factor.
     * 
     * @return 3.0 (representing 3x scale for 300 DPI equivalent quality)
     */
    public static double getDefaultExportScale() {
        return EXPORT_SCALE;
    }
}
