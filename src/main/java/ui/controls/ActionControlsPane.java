package ui.controls;

import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class ActionControlsPane extends HBox {

    private final Button startGameButton = new Button("Start");
    private final Button moveButton = new Button("Move");
    private final Button attackButton = new Button("Atack");
    private final Button undoMoveButton = new Button("Undo Move");

    public ActionControlsPane() {
        // TODO: Acomodar botones en el layout y conectar sus eventos.
        getChildren().addAll(startGameButton, moveButton, attackButton, undoMoveButton);
    }

    public void setUndoEnabled(boolean enabled) {
        undoMoveButton.setDisable(!enabled);
    }
}
