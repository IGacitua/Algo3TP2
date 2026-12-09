package game.map.cell;

import game.units.Unit;
import game.utils.observer.Observable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class UnitSlot extends Observable<Unit> {
    private final int maximumUnits;
    private final List<Unit> containedUnits;

    public UnitSlot(int maximumUnits) {
        this.maximumUnits = maximumUnits;
        containedUnits = new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Unit Slot: " + containedUnits.size() + "/" + maximumUnits;
    }

    public boolean tryPlace(Unit unit) {
        if (isFull()) {
            return false;
        }
        containedUnits.add(unit);
        notifyObservers(unit);
        return true;
    }

    public Unit peekUnit() {
        if (containedUnits.isEmpty()) {
            return null;
        }
        return containedUnits.get(containedUnits.size() - 1);
    }

    public Unit popUnit() {
        if (containedUnits.isEmpty()) {
            return null;
        }

        Unit unit = containedUnits.get(containedUnits.size() - 1);
        containedUnits.remove(containedUnits.size() - 1);

        if (containedUnits.isEmpty()) {
            notifyObservers(null);
        }

        return unit;
    }

    public boolean isFull() {
        return containedUnits.size() >= maximumUnits;
    }

    public void damage(int damage) {
        for (Unit unit : new ArrayList<>(containedUnits)) {
            unit.dealDamage(damage);
        }
    }

    public boolean hasUnit() {
        return !containedUnits.isEmpty();
    }

    public boolean hasUnit(Predicate<Unit> predicate) {
        for (Unit unit : containedUnits) {
            if (predicate.test(unit)) {
                return true;
            }
        }
        return false;
    }
}
