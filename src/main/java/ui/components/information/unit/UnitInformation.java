package ui.components.information.unit;

import game.units.Unit;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import ui.components.atoms.unit.*;

public class UnitInformation extends HBox {

    private static final double PADDING = 10;
    private static final double SPACING = 10;
    private static final double BAR_HEIGHT = 24;

    private static final String STYLE = "-fx-background-color: white;-fx-border-color: black; -fx-border-width: 2;";
    private static final String COMPONENT_STYLE = "-fx-border-color: dimgray; -fx-border-width: 1;";
    private static final double STAT_FONT_SIZE = 24;
    private static final String STAT_STYLE = COMPONENT_STYLE + " -fx-font-size: " + STAT_FONT_SIZE + "px; -fx-font-weight: bold;";

    public UnitInformation(Unit unit) {
        setPadding(new Insets(PADDING));
        setSpacing(SPACING);
        setAlignment(Pos.CENTER_LEFT);
        setStyle(STYLE);

        // Left: square label taking the whole height
        UnitLabel label = new UnitLabel(unit);
        label.setAlignment(Pos.CENTER);
        label.setStyle(COMPONENT_STYLE);
        label.setMaxHeight(Double.MAX_VALUE);
        var side = heightProperty().subtract(2 * PADDING);
        label.minWidthProperty().bind(side);
        label.prefWidthProperty().bind(side);
        label.maxWidthProperty().bind(side);

        // Right, top row: health label + movement label
        UnitHealth health = new UnitHealth(unit);
        health.setPadding(new Insets(2, 6, 2, 6));
        health.setStyle(STAT_STYLE);

        UnitMovement movement = new UnitMovement(unit);
        movement.setPadding(new Insets(2, 6, 2, 6));
        movement.setStyle(STAT_STYLE);

        HBox statsRow = new HBox(SPACING, health, movement);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        // Right, bottom row: bar spanning the full width
        UnitHealthBar bar = new UnitHealthBar(unit, BAR_HEIGHT);
        StackPane barBox = new StackPane(bar); // holds the border so it isn't painted over by the bar's rectangles
        barBox.setStyle(COMPONENT_STYLE);

        // Right, above the stats: contamination status (only shown while contaminated)
        UnitContamination contamination = new UnitContamination(unit);

        // Flexible gap that absorbs the leftover height and pushes everything below it down
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox right = new VBox(SPACING, spacer, contamination, statsRow, barBox);
        right.setMaxHeight(Double.MAX_VALUE); // fill the full height of the parent
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(label, right);
    }
}