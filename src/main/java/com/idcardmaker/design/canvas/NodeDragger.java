package com.idcardmaker.design.canvas;

import javafx.scene.Node;

/**
 * NodeDragger is a unified mouse gesture controller utility for handling draggable nodes on the canvas.
 * 
 * This class implements error-free drag, drop, and boundary containment logic.
 * Key features:
 * - Prevents jumping bugs by caching initial mouse and node coordinates
 * - Clamps node positions to canvas boundaries
 * - Can be attached to any JavaFX Node for drag functionality
 * 
 * Usage:
 *   NodeDragger dragger = new NodeDragger(canvasWidth, canvasHeight);
 *   dragger.makeDraggable(node, onDragCallback);
 */
public class NodeDragger {

    private final double canvasWidth;
    private final double canvasHeight;

    // Cache variables to prevent jumping bugs
    private double mouseAnchorX;
    private double mouseAnchorY;
    private double nodeAnchorX;
    private double nodeAnchorY;

    /**
     * Constructor initializes the dragger with canvas boundaries.
     * 
     * @param canvasWidth  The maximum X boundary (in pixels)
     * @param canvasHeight The maximum Y boundary (in pixels)
     */
    public NodeDragger(double canvasWidth, double canvasHeight) {
        this.canvasWidth = canvasWidth;
        this.canvasHeight = canvasHeight;
    }

    /**
     * Makes a node draggable within canvas boundaries.
     * Handles all mouse events (pressed, dragged, released).
     * 
     * @param node           The JavaFX Node to make draggable
     * @param onDragCallback Callback invoked on each drag event (receives final X, Y coords)
     */
    public void makeDraggable(Node node, DragCallback onDragCallback) {
        node.setOnMousePressed(event -> {
            // CACHE the initial state to prevent jumping bugs
            this.mouseAnchorX = event.getSceneX();
            this.mouseAnchorY = event.getSceneY();
            this.nodeAnchorX = node.getLayoutX();
            this.nodeAnchorY = node.getLayoutY();
        });

        node.setOnMouseDragged(event -> {
            // Calculate delta from initial mouse position
            double deltaX = event.getSceneX() - this.mouseAnchorX;
            double deltaY = event.getSceneY() - this.mouseAnchorY;

            // Calculate new position relative to anchor point
            double newX = this.nodeAnchorX + deltaX;
            double newY = this.nodeAnchorY + deltaY;

            // Clamp to canvas boundaries
            newX = Math.max(0.0, Math.min(newX, this.canvasWidth - node.getBoundsInLocal().getWidth()));
            newY = Math.max(0.0, Math.min(newY, this.canvasHeight - node.getBoundsInLocal().getHeight()));

            // Update node position
            node.setLayoutX(newX);
            node.setLayoutY(newY);

            // Invoke callback with final coordinates
            if (onDragCallback != null) {
                onDragCallback.onDrag(newX, newY);
            }
        });

        node.setOnMouseReleased(event -> {
            // Optional: perform any cleanup or final updates
            if (onDragCallback != null) {
                onDragCallback.onDragComplete(node.getLayoutX(), node.getLayoutY());
            }
        });
    }

    /**
     * Callback interface for drag operations.
     * Implementations can react to drag and drop events.
     */
    @FunctionalInterface
    public interface DragCallback {
        /**
         * Called during dragging to notify about position changes.
         * 
         * @param x The current X coordinate
         * @param y The current Y coordinate
         */
        void onDrag(double x, double y);

        /**
         * Called when dragging is complete.
         * Default implementation does nothing.
         * 
         * @param finalX The final X coordinate
         * @param finalY The final Y coordinate
         */
        default void onDragComplete(double finalX, double finalY) {
            // Default: no action on drag complete
        }
    }
}
