package ui.components.board;

import game.map.cell.Cell;
import game.units.Unit;
import game.utils.observer.Observer;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.input.MouseButton;
import ui.controls.PlayerActionController;
import game.position.Position;

public class BoardCell extends StackPane implements Observer<Unit> {

    private static final double BORDER_WIDTH = 1;
    private static final double HIGHLIGHT_BORDER_WIDTH = 3;
    private static final Color MOVEMENT_COLOR = Color.LIMEGREEN;
    private static final Color ATTACK_COLOR = Color.RED;

    private final Cell cell;
    private final Rectangle background = new Rectangle();
    private final VBox content = new VBox(4);

    private double size;
    private Unit currentUnit;

    public BoardCell(Cell cell, double size) {
        this.cell = cell;

        background.setStroke(Color.BLACK);
        background.setStrokeWidth(BORDER_WIDTH);

        content.setAlignment(Pos.CENTER);
        content.setPickOnBounds(false);

        getChildren().addAll(background, content);

        applySize(size);
        updateColor();
        showUnit(cell.peekUnit());
        cell.observeUnit(this);
    }
    
    public void setCellSize(double newSize) {
        if (newSize == size)
            return;
        applySize(newSize);
        showUnit(currentUnit);
    }

    @Override
    public void notify(Unit unit) {
        updateColor();
        showUnit(unit);
    }

    private void applySize(double newSize) {
        this.size = newSize;
        setMinSize(newSize, newSize);
        setPrefSize(newSize, newSize);
        setMaxSize(newSize, newSize);
        background.setWidth(newSize);
        background.setHeight(newSize);
    }

    private void showUnit(Unit unit) {
        currentUnit = unit;
        content.getChildren().clear();
        if (unit == null)
            return;

        content.getChildren().add(new CellUnitData(unit, size));
    }

    private void updateColor() {
        background.setFill(Color.web(cell.getColorHex()));
    }

    public void connectController(PlayerActionController controller,
                                  Position position) {
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                controller.handleLeftClick(currentUnit, position);
            } else if (event.getButton() == MouseButton.SECONDARY) {
                controller.handleRightClick(currentUnit, position);
            }
        });
    }

    public void setHighlighted(boolean highlighted) {
        setHighlighted(highlighted, false);
    }

    public void setHighlighted(boolean highlighted, boolean attack) {
        if (highlighted) {
            background.setStroke(attack ? ATTACK_COLOR : MOVEMENT_COLOR);
            background.setStrokeWidth(HIGHLIGHT_BORDER_WIDTH);
        } else {
            background.setStroke(Color.BLACK);
            background.setStrokeWidth(BORDER_WIDTH);
        }
    }

    public boolean hasPosition(Position position) {
        return cell.hasPosition(position);
    }
}