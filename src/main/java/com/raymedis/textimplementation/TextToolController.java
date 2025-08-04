package com.raymedis.textimplementation;

import com.raymedis.textimplementation.utils.CustomPane;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.MenuItem;
import com.raymedis.textimplementation.modules.TextLabel;

public class TextToolController {


    @FXML
    private Canvas canvas;

    @FXML
    private CustomPane customPane;

    @FXML
    private Group canvasGroup;

    @FXML
    private MenuItem textLabelItem;

    private TextLabel textLabelTool;

    @FXML
    public void initialize() {
        textLabelTool = new TextLabel(canvasGroup);

        customPane.setPickOnBounds(false);
        customPane.setMouseTransparent(false);

        customPane.prefWidthProperty().bind(canvas.widthProperty());
        customPane.prefHeightProperty().bind(canvas.heightProperty());

        textLabelItem.setOnAction(e -> textLabelTool.enable());
    }

}
