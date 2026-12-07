package ui.components.atoms;

import javafx.scene.layout.Region;

public class PhaseMarker extends Region {

    private static final String STYLE =
            "-fx-background-color: gold;" +
                    "-fx-border-color: black;" +
                    "-fx-shape: 'M 1 0 L 2 1 L 1 2 L 0 1 Z';"; // Rhombus, scaled to the region's size

    public PhaseMarker() {
        setStyle(STYLE);
        setMarked(false);
    }

    /**
     * Hidden markers still take up their space, so nothing shifts when it moves.
     */
    public void setMarked(boolean marked) {
        setVisible(marked);
    }
}