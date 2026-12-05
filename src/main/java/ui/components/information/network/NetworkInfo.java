package ui.components.information.network;

import game.electricalNetwork.ElectricalNetwork;
import game.utils.observer.Observer;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import ui.components.atoms.PowerCell;

import java.util.ArrayList;
import java.util.List;

public class NetworkInfo extends HBox implements Observer<Integer> {

    private static final double SPACING = 6;
    private static final double LABEL_FONT_SIZE = 28;

    private final List<PowerCell> cells = new ArrayList<>();

    public NetworkInfo(ElectricalNetwork network) {
        setSpacing(SPACING);
        setAlignment(Pos.CENTER_LEFT);

        Label label = new Label("Network Power:");
        label.setStyle("-fx-font-size: " + LABEL_FONT_SIZE + "px; -fx-font-weight: bold;");
        label.setMinWidth(USE_PREF_SIZE); // the label keeps its size; the cells absorb the rest
        getChildren().add(label);

        for (int i = 0; i < network.getMaximumPower(); i++) {
            PowerCell cell = new PowerCell();
            HBox.setHgrow(cell, Priority.ALWAYS);
            cells.add(cell);
            getChildren().add(cell);
        }

        network.addObserver(this);
    }

    @Override
    public void notify(Integer data) {
        // Cell i is "present" while the current power is above its index
        for (int i = 0; i < cells.size(); i++) {
            cells.get(i).setActive(i < data);
        }
    }
}