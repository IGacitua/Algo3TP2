package ui.components.atoms.unit;

import game.units.Unit;
import game.units.UnitData;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class UnitContamination extends Label implements Observer<UnitData> {

    private static final String STYLE =
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: darkgreen;"
                    + "-fx-border-color: darkgreen; -fx-border-width: 1;";

    public UnitContamination(Unit unit) {
        super("Contaminated");
        setStyle(STYLE);
        setPadding(new javafx.geometry.Insets(2, 6, 2, 6));

        if (unit != null) {
            unit.addObserver(this);
            notify(unit.getData());
        }
    }

    @Override
    public void notify(UnitData data) {
        setVisible(data.isContaminated());
        setManaged(data.isContaminated());
    }
}