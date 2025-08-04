package com.raymedis.textimplementation.utils;

import com.raymedis.textimplementation.utils.Point;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class CustomPane extends StackPane {

    public CustomPane(int width, int height) {
        setPrefSize(width, height);
        setStyle("-fx-background-color: black; -fx-border-color: transparent; -fx-padding: 0;");
    }

    public CustomPane() {
        this(1080, 600); // default size
    }

    public void clear() {
        getChildren().clear();
    }

    // ✅ Add this method
    public void setOnClick(Consumer<Point> pointConsumer) {
        this.setOnMouseClicked((MouseEvent event) -> {
            Point point = new Point(event.getX(), event.getY());
            pointConsumer.accept(point);
        });
    }

    public void setOnPress(BiConsumer<Point, MouseEvent> consumer) {
        this.setOnMousePressed(event -> {
            Point point = new Point(event.getX(), event.getY());
            consumer.accept(point, event);
        });
    }


    // ✅ Add this method
    public void setOnDrag(Consumer<Point> pointConsumer) {
        this.setOnMouseDragged((MouseEvent event) -> {
            Point point = new Point(event.getX(), event.getY());
            pointConsumer.accept(point);
        });
    }
}
