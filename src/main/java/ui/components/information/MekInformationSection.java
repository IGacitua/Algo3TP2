package ui.components.information;

import game.battle.BattleManager;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.units.Team;
import game.units.Unit;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import ui.components.information.unit.UnitInformation;

public class MekInformationSection extends GridPane {
    private static final String BACKGROUND_COLOR = "powderblue";

    // The pane is divided into at least this many slots; more units make the slots shrink.
    private static final int DEFAULT_SLOTS = 3;
    private static final double PADDING = 10;
    private static final double UNIT_GAP = 10;

    public MekInformationSection(BattleManager battleManager) {
        setPadding(new Insets(PADDING));
        setVgap(UNIT_GAP);
        setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        Unit[] units = getMeks(battleManager.getBattleMap());
        int slots = Math.max(DEFAULT_SLOTS, units.length);

        // Every row gets an equal share of the height, whether it is filled or not
        for (int i = 0; i < slots; i++) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / slots);
            getRowConstraints().add(row);
        }

        for (int i = 0; i < units.length; i++) {
            UnitInformation info = new UnitInformation(units[i]);

            // Let the pane be shrunk to its row instead of keeping its preferred size
            info.setMinHeight(0);
            info.setMaxWidth(Double.MAX_VALUE);
            info.setMaxHeight(Double.MAX_VALUE);
            GridPane.setHgrow(info, Priority.ALWAYS);
            GridPane.setVgrow(info, Priority.ALWAYS);

            add(info, 0, i);
        }
    }

    private Unit[] getMeks(GameMap map) {
        return map.getOccupiedCells(u -> u.isInTeam(Team.Player))
                .stream()
                .map(OccupiedCell::getUnit)
                .toArray(Unit[]::new);
    }
}