package ui.components.atoms.unit;

import game.units.Unit;
import javafx.scene.control.Label;

public class UnitLabel extends Label {
    public UnitLabel(Unit unit) {
        super(unit.getLabel());
    }
}
