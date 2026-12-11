package game.battle.planning;

import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;
import game.units.UnitData;
import game.utils.observer.Observable;
import game.utils.observer.Observer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

/**
 * Notifies: When an attack is announced or resolved.
 * Recieves: When an unit is updated, to remove any planned attacks from that unit if it is dead.
 */
public class AttackPlanner extends Observable<List<PlannedAttack>> implements Observer<UnitData> {
    private final List<PlannedAttack> plannedAttacks = new ArrayList<>();
    private final Collection<Unit> observedUnits = new HashSet<>(); // To ensure we subscribe only once

    public void announceAttack(PlannedAttack attack) {
        if (attack == null) {
            return;
        }

        plannedAttacks.add(attack);

        Unit attacker = attack.getAttacker();
        if (observedUnits.add(attacker)) {
            attacker.addObserver(this);
        }

        notifyObservers(getPlannedAttacks());
    }

    public void resolveAll(GameMap map) {
        List<OccupiedCell> occupiedCells = map.getOccupiedCells();

        for (PlannedAttack attack : new ArrayList<>(plannedAttacks)) {
            if (!attack.shouldResolve()) {
                continue;
            }

            Position currentPosition = findUnitPosition(attack.getAttacker(), occupiedCells);
            try {
                attack.executeFrom(currentPosition, map);
            } catch (PositionOutOfBoundsException e) {
                // Ignore attacks that go out of bounds.
            }
        }

        plannedAttacks.clear();
        notifyObservers(getPlannedAttacks());
    }

    private Position findUnitPosition(Unit targetUnit, Iterable<OccupiedCell> occupiedCells) {
        for (OccupiedCell cell : occupiedCells) {
            if (cell.getUnit().equals(targetUnit)) {
                return cell.getPosition();
            }
        }
        return null;
    }

    public List<PlannedAttack> getPlannedAttacks() {
        return List.copyOf(plannedAttacks);
    }

    public List<Position> getThreatenedPositions(GameMap map) {
        List<Position> positions = new ArrayList<>();
        List<OccupiedCell> occupiedCells = map.getOccupiedCells();

        for (PlannedAttack attack : plannedAttacks) {
            if (!attack.shouldResolve()) {
                continue;
            }

            Position currentPosition = findUnitPosition(attack.getAttacker(), occupiedCells);
            if (currentPosition != null) {
                positions.add(attack.getTargetFrom(currentPosition));
            }
        }

        return positions;
    }

    @Override
    public void notify(UnitData data) {
        if (data.isAlive()) {
            return;
        }

        boolean removed = plannedAttacks.removeIf(attack -> data.isSameUnit(attack.getAttacker()));
        if (removed) {
            notifyObservers(getPlannedAttacks());
        }
    }
}