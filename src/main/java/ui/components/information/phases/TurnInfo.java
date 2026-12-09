package ui.components.information.phases;

import game.battle.BattleManager;
import game.battle.TurnManager;
import game.utils.observer.Observer;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import ui.components.atoms.PhaseLabel;
import ui.components.atoms.PhaseMarker;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.List;

public class TurnInfo extends VBox implements Observer<Integer> {

    private static final double MARKER_COLUMN_PERCENT = 20;
    private static final double LABEL_COLUMN_PERCENT = 80;
    private static final double MARKER_SCALE = 0.6; // Marker size relative to its cell
    private static final double ROW_GAP = 4;

    private final List<PhaseLabel> labels = new ArrayList<>();
    private final List<PhaseMarker> markers = new ArrayList<>();
    private final Label turnLabel = new Label();
    private final TurnManager turnManager;
    private final int maxTurns;

    public TurnInfo(BattleManager battleManager) {
        setSpacing(ROW_GAP);

        this.turnManager = battleManager.getTurnManager();
        this.maxTurns = battleManager.getMaxTurns();

        turnLabel.setStyle(
                "-fx-font-size: 16px;"
                        + "-fx-font-weight: bold;"
        );

        turnLabel.setMaxWidth(Double.MAX_VALUE);
        turnLabel.setAlignment(Pos.CENTER);

        getChildren().add(turnLabel);

        for (String name : turnManager.getPhaseNames()) {
            addPhaseRow(name);
        }

        turnManager.addObserver(this);
        notify(turnManager.getCurrentPhase().ordinal());
    }

    private void addPhaseRow(String name) {
        PhaseMarker marker = new PhaseMarker();
        PhaseLabel label = new PhaseLabel(name);

        // Left cell: diamond, kept square and right-aligned next to the label
        StackPane markerCell = new StackPane(marker);
        markerCell.setAlignment(Pos.CENTER_RIGHT);
        markerCell.setPadding(new Insets(0, ROW_GAP, 0, 0));
        var size = Bindings.min(markerCell.widthProperty(), markerCell.heightProperty())
                .multiply(MARKER_SCALE);
        marker.prefWidthProperty().bind(size);
        marker.prefHeightProperty().bind(size);
        marker.setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);

        GridPane row = new GridPane();
        ColumnConstraints markerCol = new ColumnConstraints();
        markerCol.setPercentWidth(MARKER_COLUMN_PERCENT);
        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setPercentWidth(LABEL_COLUMN_PERCENT);
        row.getColumnConstraints().addAll(markerCol, labelCol);

        RowConstraints rowConstraints = new RowConstraints();
        rowConstraints.setVgrow(Priority.ALWAYS);
        rowConstraints.setMinHeight(0);
        row.getRowConstraints().add(rowConstraints);

        row.add(markerCell, 0, 0);
        row.add(label, 1, 0);

        // Every row takes an equal share of the height
        row.setMaxHeight(Double.MAX_VALUE);
        row.setPrefHeight(0);
        VBox.setVgrow(row, Priority.ALWAYS);

        labels.add(label);
        markers.add(marker);
        getChildren().add(row);
    }

    @Override
    public void notify(Integer data) {
        refreshTurnLabel();

        for (int i = 0; i < labels.size(); i++) {
            boolean isCurrent = (data != null) && (i == data);
            markers.get(i).setMarked(isCurrent);

            if (isCurrent) {
                labels.get(i).turnOn();
            } else {
                labels.get(i).turnOff();
            }
        }
    }

    private void refreshTurnLabel() {
        turnLabel.setText(
                "Turn " + turnManager.getTurnCount()
                        + " / " + maxTurns
        );
    }
}