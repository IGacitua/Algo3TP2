package ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class BoardPane extends VBox {

    public BoardPane() {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(10));
        getChildren().add(new Label("Right side"));
    }
}