package ui.components.board;

import game.units.Unit;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import ui.components.atoms.unit.UnitHealthBar;
import ui.components.atoms.unit.UnitLabel;
import ui.components.atoms.unit.UnitMovement;

public class CellUnitData extends VBox {
    private static final double WIDTH_RATIO = 0.85;
    private static final double LABEL_FONT_RATIO = 0.20;
    private static final double MOVEMENT_FONT_RATIO = 0.14;
    private static final double BAR_HEIGHT_RATIO = 0.12;
    private static final double SPACING_RATIO = 0.04;

    public CellUnitData(Unit unit, double cellSize) {
        setAlignment(Pos.CENTER);
        setSpacing(cellSize * SPACING_RATIO);

        // Never larger than the cell
        double width = cellSize * WIDTH_RATIO;
        setMinSize(0, 0);
        setPrefWidth(width);
        setMaxSize(width, cellSize);

        // Unit label with the movement as an "exponent" at its top right
        UnitLabel label = new UnitLabel(unit);
        label.setStyle("-fx-font-size: " + cellSize * LABEL_FONT_RATIO + "px; -fx-font-weight: bold;");

        UnitMovement movement = new UnitMovement(unit);
        movement.setStyle("-fx-font-size: " + cellSize * MOVEMENT_FONT_RATIO + "px;");

        HBox top = new HBox(label, movement);
        top.setAlignment(Pos.TOP_CENTER);

        // Health bar below, as wide as this box
        UnitHealthBar bar = new UnitHealthBar(unit, cellSize * BAR_HEIGHT_RATIO);
        bar.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(bar, Priority.NEVER);

        getChildren().addAll(top, bar);

        // Safety net: anything that still overflows is cut off at the cell's edge
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
    }
}