package ui.components.information.network;

import game.battle.BattleManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class NetworkInformationSection extends VBox {
    private static final String BACKGROUND_COLOR = "white";

    public NetworkInformationSection(BattleManager battleManager) {
        setAlignment(Pos.CENTER);
        setPadding(new Insets(10));
        setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        NetworkInfo info = new NetworkInfo(battleManager.getElectricalNetwork());
        info.setMaxWidth(Double.MAX_VALUE);
        info.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(info, Priority.ALWAYS); // fill the section's height inside the padding

        getChildren().add(info);
    }
}