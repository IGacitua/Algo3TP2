package ui.components.information.unit;

import game.units.Unit;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import ui.components.atoms.unit.UnitHealth;
import ui.components.atoms.unit.UnitHealthBar;
import ui.components.atoms.unit.UnitLabel;
import ui.components.atoms.unit.UnitMovement;

public class UnitInformation extends HBox {

    private static final double PADDING = 10;
    private static final double SPACING = 10;
    private static final double BAR_HEIGHT = 12;

    private static final String STYLE = "-fx-border-color: black; -fx-border-width: 2;";
    private static final String COMPONENT_STYLE = "-fx-border-color: dimgray; -fx-border-width: 1;";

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
        health.setStyle(COMPONENT_STYLE);

        UnitMovement movement = new UnitMovement(unit);
        movement.setPadding(new Insets(2, 6, 2, 6));
        movement.setStyle(COMPONENT_STYLE);

        HBox statsRow = new HBox(SPACING, health, movement);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        // Right, bottom row: bar spanning the full width
        UnitHealthBar bar = new UnitHealthBar(unit, BAR_HEIGHT);
        StackPane barBox = new StackPane(bar); // holds the border so it isn't painted over by the bar's rectangles
        barBox.setStyle(COMPONENT_STYLE);

        VBox right = new VBox(SPACING, statsRow, barBox);
        right.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(right, Priority.ALWAYS);

        getChildren().addAll(label, right);
    }
}