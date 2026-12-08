package ui.components;

import game.battle.BattleManager;
import game.map.cell.Cell;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import ui.components.board.BoardDisplay;
import ui.controls.PlayerActionController;

public class BoardPane extends VBox {

    private static final double PADDING = 10;

    public BoardPane(BattleManager battleManager,
                     PlayerActionController controller) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(PADDING));

        Cell[][] board = battleManager.getBoard();

        BoardDisplay display = new BoardDisplay(board, controller);
        controller.connectBoard(display);

        VBox.setVgrow(display, Priority.ALWAYS);
        display.setMaxWidth(Double.MAX_VALUE);

        getChildren().add(display);
    }
}