package ui.components;

import game.battle.BattleManager;
import game.units.Unit;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import ui.components.information.LeftButtonsSection;
import ui.components.information.network.NetworkInformationSection;
import ui.components.information.phases.TurnInfo;
import ui.components.information.unit.MekInformationSection;

public class InfoPane extends GridPane {

    private static final double MEK_RATIO = 5;
    private static final double NETWORK_RATIO = 1;
    private static final double PHASE_RATIO = 3;
    private static final double BUTTON_RATIO = 1;

    // Space in pixels between the sections
    private static final double SECTION_GAP = 10;
    private static final double OUTER_PADDING = 10;
    private static final String SECTION_BORDER = "-fx-border-color: black; -fx-border-width: 2;";

    private final LeftButtonsSection leftButtonsSection;

    public InfoPane(BattleManager battleManager) {
        setVgap(SECTION_GAP);
        setPadding(new Insets(OUTER_PADDING));

        double total = MEK_RATIO + NETWORK_RATIO + PHASE_RATIO + BUTTON_RATIO;
        this.leftButtonsSection = new LeftButtonsSection(battleManager);

        addSection(new MekInformationSection(battleManager), 0, MEK_RATIO / total);
        addSection(new NetworkInformationSection(battleManager), 1, NETWORK_RATIO / total);
        addSection(new TurnInfo(battleManager), 2, PHASE_RATIO / total);
        addSection(this.leftButtonsSection, 3, BUTTON_RATIO / total);
    }

    public void selectUnit(Unit unit) {
        this.leftButtonsSection.selectUnit(unit);
    }

    public void refreshUndoButton() {
        this.leftButtonsSection.refreshUndoButton();
    }

    private void addSection(Region section, int row, double fraction) {
        RowConstraints constraints = new RowConstraints();
        constraints.setPercentHeight(fraction * 100);
        getRowConstraints().add(constraints);

        section.setMaxWidth(Double.MAX_VALUE);
        section.setMaxHeight(Double.MAX_VALUE);
        section.setStyle(section.getStyle() + SECTION_BORDER);
        GridPane.setHgrow(section, Priority.ALWAYS);
        GridPane.setVgrow(section, Priority.ALWAYS);

        add(section, 0, row);
    }
}