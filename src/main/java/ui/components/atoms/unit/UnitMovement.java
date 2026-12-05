package ui.components.atoms.unit;

import game.units.Unit;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class UnitMovement extends Label implements Observer<Double> {

    public UnitMovement(Unit unit) {
        unit.observeMovement(this);
    }

    @Override
    public void notify(Double data) {
        this.setText(data.toString() + "m");
    }
}
