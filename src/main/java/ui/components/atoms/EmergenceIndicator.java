package ui.components.atoms;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class EmergenceIndicator extends Label {

    private static final String STYLE =
            "-fx-background-color: #7B2CBF;"
                    + "-fx-text-fill: white;"
                    + "-fx-font-weight: bold;"
                    + "-fx-font-size: 14px;"
                    + "-fx-background-radius: 4;"
                    + "-fx-padding: 2 5 2 5;";

    public EmergenceIndicator() {
        super("E");
        setStyle(STYLE);
        setMouseTransparent(true);
        setActive(false);

        StackPane.setAlignment(this, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(this, new Insets(4));
    }

    public void setActive(boolean active) {
        setVisible(active);
    }
}