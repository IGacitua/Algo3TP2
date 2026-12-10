package ui.components.atoms;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class ThreatIndicator extends Label {

    private static final String STYLE =
            "-fx-background-color: orange;"
                    + "-fx-text-fill: black;"
                    + "-fx-font-weight: bold;"
                    + "-fx-font-size: 16px;"
                    + "-fx-background-radius: 4;"
                    + "-fx-padding: 2 6 2 6;";

    public ThreatIndicator() {
        super("!");
        setStyle(STYLE);
        setMouseTransparent(true);
        setActive(false);

        StackPane.setAlignment(this, Pos.TOP_RIGHT);
        StackPane.setMargin(this, new Insets(4));
    }

    public void setActive(boolean active) {
        setVisible(active);
    }
}