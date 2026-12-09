package ui.components.board;

import game.map.cell.Cell;
import game.map.cell.CellData;
import game.position.Position;
import game.units.Unit;
import game.utils.observer.Observer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import ui.controls.PlayerActionController;

public class BoardCell extends StackPane implements Observer<CellData> {

    private static final double BORDER_WIDTH = 1;
    private static final double HIGHLIGHT_BORDER_WIDTH = 3;
    private static final Color MOVEMENT_COLOR = Color.LIMEGREEN;
    private static final Color ATTACK_COLOR = Color.RED;

    private final Position position;
    private final Rectangle background = new Rectangle();
    private final Label threatIndicator = new Label("!");
    private final Label emergenceIndicator = new Label("E");
    private final VBox content = new VBox(4);

    private double size;
    private Unit currentUnit;

    public BoardCell(Cell cell, double size) {
        this.position = cell.getPosition();

        background.setStroke(Color.BLACK);
        background.setStrokeWidth(BORDER_WIDTH);

        content.setAlignment(Pos.CENTER);
        content.setPickOnBounds(false);

        configureThreatIndicator();
        configureEmergenceIndicator();

        getChildren().addAll(background, content, threatIndicator, emergenceIndicator);

        applySize(size);
        updateColor(cell.getColorHex());
        showUnit(cell.peekUnit());
        cell.addObserver(this);
    }

    public void setCellSize(double newSize) {
        if (newSize == size)
            return;
        applySize(newSize);
        showUnit(currentUnit);
    }

    @Override
    public void notify(CellData data) {
        updateColor(data.getColorHex());
        showUnit(data.getUnit());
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

    private void updateColor(String colorHex) {
        background.setFill(Color.web(colorHex));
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
        return this.position.equals(position);
    }

    private void configureThreatIndicator() {
        threatIndicator.setStyle(
                "-fx-background-color: orange;"
                        + "-fx-text-fill: black;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 16px;"
                        + "-fx-background-radius: 4;"
                        + "-fx-padding: 2 6 2 6;"
        );

        threatIndicator.setVisible(false);
        threatIndicator.setMouseTransparent(true);

        StackPane.setAlignment(threatIndicator, Pos.TOP_RIGHT);
        StackPane.setMargin(threatIndicator, new Insets(4));
    }

    public void setThreatened(boolean threatened) {
        threatIndicator.setVisible(threatened);
    }

    private void configureEmergenceIndicator() {
        emergenceIndicator.setStyle(
                "-fx-background-color: #7B2CBF;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 14px;"
                        + "-fx-background-radius: 4;"
                        + "-fx-padding: 2 5 2 5;"
        );

        emergenceIndicator.setVisible(false);
        emergenceIndicator.setMouseTransparent(true);

        StackPane.setAlignment(emergenceIndicator, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(emergenceIndicator, new Insets(4));
    }
    
    public void setEmergence(boolean emerging) {
        emergenceIndicator.setVisible(emerging);
    }
}