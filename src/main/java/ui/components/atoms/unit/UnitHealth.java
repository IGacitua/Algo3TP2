package ui.components.atoms.unit;

import game.units.Unit;
import game.units.UnitData;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class UnitHealth extends Label implements Observer<UnitData> {

    public UnitHealth(Unit unit) {
        unit.addObserver(this);
        notify(unit.getData());
    }

    @Override
    public void notify(UnitData data) {
        this.setText(data.getHealth() + "/" + data.getMaxHealth() + " HP");
    }
}
