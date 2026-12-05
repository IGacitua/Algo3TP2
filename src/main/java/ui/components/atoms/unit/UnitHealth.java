package ui.components.atoms.unit;

import game.units.Unit;
import game.utils.observer.Observer;
import javafx.scene.control.Label;

public class UnitHealth extends Label implements Observer<Integer> {
    protected final int maximumHealth; // No debería cambiar nunca.

    public UnitHealth(Unit unit) {
        this.maximumHealth = unit.getMaximumHealth();
        unit.observeHealth(this);
    }

    @Override
    public void notify(Integer data) {
        this.setText(data + "/" + maximumHealth + " HP");
    }
}
