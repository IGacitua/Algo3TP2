package ui.components.information;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class NetworkInformationSection extends VBox {

    private static final String BACKGROUND_COLOR = "white";

    public NetworkInformationSection() {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(10));
        setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        getChildren().add(new Label("Middle section"));
    }
}