package ui.components;

import game.battle.BattleManager;
import game.map.cell.Cell;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ui.components.board.BoardDisplay;

public class BoardPane extends VBox {

    private static final double PADDING = 10;

    public BoardPane(BattleManager battleManager) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(PADDING));

        Cell[][] board = battleManager.getBoard();

        BoardDisplay display = new BoardDisplay(board);
        VBox.setVgrow(display, Priority.ALWAYS); // take all the height inside the padding
        display.setMaxWidth(Double.MAX_VALUE);   // and all the width

        getChildren().add(display);
    }
}