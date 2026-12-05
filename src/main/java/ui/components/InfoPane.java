package ui.components;

import game.battle.BattleManager;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import ui.components.information.LeftButtonsSection;
import ui.components.information.PhaseInformationSection;
import ui.components.information.network.NetworkInformationSection;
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

    public InfoPane(BattleManager battleManager) {
        setVgap(SECTION_GAP);
        setPadding(new Insets(OUTER_PADDING));

        double total = MEK_RATIO + NETWORK_RATIO + PHASE_RATIO + BUTTON_RATIO;

        addSection(new MekInformationSection(battleManager), 0, MEK_RATIO / total);
        addSection(new NetworkInformationSection(battleManager), 1, NETWORK_RATIO / total);
        addSection(new PhaseInformationSection(), 2, PHASE_RATIO / total);
        addSection(new LeftButtonsSection(), 3, BUTTON_RATIO / total);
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