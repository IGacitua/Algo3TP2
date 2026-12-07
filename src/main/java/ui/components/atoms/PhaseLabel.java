package ui.components.atoms;

import javafx.geometry.Pos;
import javafx.scene.control.Label;

public class PhaseLabel extends Label {

    private static final String BASE_STYLE = "-fx-border-color: black; -fx-border-width: 1; -fx-font-size: 18px;";
    private static final String OFF_STYLE = BASE_STYLE + "-fx-background-color: lightgray;";
    private static final String ON_STYLE = BASE_STYLE + "-fx-background-color: gold; -fx-font-weight: bold;";

    public PhaseLabel(String name) {
        super(name);
        setAlignment(Pos.CENTER);
        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);
        turnOff();
    }

    public void turnOn() {
        setStyle(ON_STYLE);
    }

    public void turnOff() {
        setStyle(OFF_STYLE);
    }
}