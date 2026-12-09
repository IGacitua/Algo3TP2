package ui.components.atoms.unit;

import game.units.Unit;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class UnitContamination extends Label implements Observer<Unit> {

    private static final String STYLE =
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: darkgreen;"
                    + "-fx-border-color: darkgreen; -fx-border-width: 1;";

    public UnitContamination(Unit unit) {
        super("Contaminated");
        setStyle(STYLE);
        setPadding(new javafx.geometry.Insets(2, 6, 2, 6));

        notify(unit);          // sync with the current state right away
        unit.addObserver(this);
    }

    @Override
    public void notify(Unit unit) {
        boolean contaminated = unit != null && unit.isContaminated();
        setVisible(contaminated);
        setManaged(contaminated); // when hidden, it takes no space either
    }
}