package ui.components.atoms.unit;

import game.units.Unit;
import game.units.UnitData;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class UnitMovement extends Label implements Observer<UnitData> {

    public UnitMovement(Unit unit) {
        unit.addObserver(this);
    }

    @Override
    public void notify(UnitData data) {
        this.setText(data.getMovement() + "m");
    }
}
