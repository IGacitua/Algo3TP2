package ui.components;

import game.battle.BattleState;
import javafx.scene.control.Alert;

public class BattleResultDialog {

    public static void show(BattleState result) {
        if (result == BattleState.ONGOING) {
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");

        if (result == BattleState.VICTORY) {
            alert.setHeaderText("Victory!");
            alert.setContentText(
                    "You successfully defended the island."
            );
        } else {
            alert.setHeaderText("Defeat!");
            alert.setContentText(
                    "You failed to defend the island."
            );
        }

        alert.showAndWait();
    }
}