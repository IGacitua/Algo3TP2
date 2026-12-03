package ui.components.board;

import game.map.cell.Cell;
import game.units.Unit;
import game.utils.observer.Observer;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import ui.components.atoms.unit.UnitHealthBar;
import ui.components.atoms.unit.UnitLabel;

public class BoardCell extends StackPane implements Observer<Unit> {

    private final Cell cell;
    private final double size;
    private final Rectangle background;
    private final VBox content = new VBox(4);

    public BoardCell(Cell cell, double size) {
        this.cell = cell;
        this.size = size;

        // Make the cell a fixed square
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);

        background = new Rectangle(size, size);
        background.setStroke(javafx.scene.paint.Color.GRAY);

        content.setAlignment(Pos.CENTER);
        content.setPickOnBounds(false);

        getChildren().addAll(background, content);

        updateColor();
        showUnit(cell.peekUnit());
        cell.observeUnit(this);
    }

    @Override
    public void notify(Unit unit) {
        updateColor();
        showUnit(unit);
    }

    private void showUnit(Unit unit) {
        content.getChildren().clear();
        if (unit == null)
            return;

        double barWidth = size * 0.8;
        UnitHealthBar bar = new UnitHealthBar(unit, barWidth, 8);
        bar.setMaxWidth(barWidth);

        content.getChildren().addAll(new UnitLabel(unit), bar);
    }

    private void updateColor() {
        background.setFill(Color.web(cell.getColorHex()));
    }
}