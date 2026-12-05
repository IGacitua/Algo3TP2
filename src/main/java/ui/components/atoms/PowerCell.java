package ui.components.atoms;

import javafx.scene.layout.Region;

public class PowerCell extends Region {

    private static final double MIN_SIZE = 4;
    private static final double ACTIVE_OPACITY = 1.0;
    private static final double REMOVED_OPACITY = 0.4;

    private static final String BORDER = "-fx-border-color: black; -fx-border-width: 1;";
    private static final String ACTIVE_BACKGROUND = "-fx-background-color: steelblue;";
    private static final String REMOVED_BACKGROUND = "-fx-background-color: red;";

    public PowerCell() {
        setMinSize(MIN_SIZE, MIN_SIZE);
        setPrefSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setActive(true);
    }

    public void setActive(boolean active) {
        setOpacity(active ? ACTIVE_OPACITY : REMOVED_OPACITY);
        setStyle(BORDER + (active ? ACTIVE_BACKGROUND : REMOVED_BACKGROUND));
    }
}