package com.raymedis.textimplementation.modules;

import com.raymedis.textimplementation.utils.CustomPane;
import com.raymedis.textimplementation.utils.Point;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;

public class TextLabel {

    private final Group canvasGroup;
    private final Canvas canvas;
    private final CustomPane customPane;

    private final List<LabelData> labels = new ArrayList<>();
    private LabelData selectedLabel = null;
    private Point dragOffset = null;

    public TextLabel(Group canvasGroup) {
        this.canvasGroup = canvasGroup;

        // Find Canvas and CustomPane inside the Group
        Canvas foundCanvas = null;
        CustomPane foundPane = null;


        for (Node child : canvasGroup.getChildren()) {
            if (child instanceof CustomPane cp) {
                foundPane = cp;

                // Search inside CustomPane for Canvas
                for (Node paneChild : cp.getChildren()) {
                    if (paneChild instanceof Canvas canvasChild) {
                        foundCanvas = canvasChild;
                        break;
                    }
                }
            }
        }


        if (foundCanvas == null || foundPane == null) {
            throw new IllegalArgumentException("Group must contain both a Canvas and a CustomPane.");
        }

        this.canvas = foundCanvas;
        this.customPane = foundPane;

        // 👇 Ensure proper layering
        canvas.toBack();
        customPane.toFront();

        // 👇 Make canvas ignore mouse events
        canvas.setMouseTransparent(true);

        // 👇 CustomPane should receive events
        customPane.setPickOnBounds(true);
        customPane.setMouseTransparent(false);
    }

    public void enable() {
        customPane.setOnPress((point, event) -> {
            Point localPoint = convertToPaneCoordinates(event);  // 🔁 FIXED: use CustomPane local coords

            for (LabelData label : labels) {
                if (label.contains(localPoint)) {
                    selectedLabel = label;
                    dragOffset = new Point(
                            localPoint.getX() - label.x,
                            localPoint.getY() - label.y
                    );
                    return;
                }
            }

            enableTextField(localPoint);
        });

        customPane.setOnClick(point -> selectedLabel = null);

        customPane.setOnDrag(point -> {
            if (selectedLabel != null && dragOffset != null) {
                selectedLabel.x = point.getX() - dragOffset.getX();
                selectedLabel.y = point.getY() - dragOffset.getY();
                redrawLabels();
            }
        });
    }

    private Point convertToPaneCoordinates(MouseEvent event) {
        Point2D paneLocal = customPane.sceneToLocal(event.getSceneX(), event.getSceneY());
        return new Point(paneLocal.getX(), paneLocal.getY());
    }

    private void enableTextField(Point point) {
        TextField textField = new TextField();
        textField.setFont(Font.font("Arial", 30));
        textField.setPromptText("Enter text...");
        textField.setPrefWidth(200);
        textField.setStyle("-fx-background-color: yellow; -fx-border-color: transparent; -fx-text-fill: black; -fx-font-size: 30;");

        textField.setLayoutX(point.getX());
        textField.setLayoutY(point.getY());

        System.out.println("TextField added at: " + point.getX() + ", " + point.getY());
        System.out.println("Children in pane: " + customPane.getChildren());

        System.out.println("Pane size: " + customPane.getWidth() + ", " + customPane.getHeight());
        System.out.println("TextField translate: " + textField.getTranslateX() + ", " + textField.getTranslateY());



        customPane.getChildren().add(textField);
        textField.toFront();

        Platform.runLater(textField::requestFocus);

        textField.setOnAction(e -> {
            String input = textField.getText();
            if (!input.trim().isEmpty()) {
                labels.add(new LabelData(input, point.getX(), point.getY()));
                redrawLabels();
            }
            customPane.getChildren().remove(textField);
        });

        textField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                customPane.getChildren().remove(textField);
            }
        });
    }

    private void redrawLabels() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (LabelData label : labels) {
            gc.setFill(Color.TRANSPARENT);
            double width = label.text.length() * 7.5;
            double height = 40;
            gc.fillRect(label.x - 3, label.y - height + 3, width + 6, height);

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", 30));
            gc.fillText(label.text, label.x, label.y);
        }
    }

    private static class LabelData {
        String text;
        double x, y;

        LabelData(String text, double x, double y) {
            this.text = text;
            this.x = x;
            this.y = y;
        }

        boolean contains(Point point) {
            double width = text.length() * 7.5;
            double height = 40;
            return point.getX() >= x && point.getX() <= x + width
                    && point.getY() <= y && point.getY() >= y - height;
        }
    }
}
