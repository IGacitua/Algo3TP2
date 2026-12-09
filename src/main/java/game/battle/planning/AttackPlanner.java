package game.battle.planning;

import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class AttackPlanner {
    private final Collection<PlannedAttack> plannedAttacks = new ArrayList<>();

    public void announceAttack(PlannedAttack attack) {
        if (attack != null) {
            plannedAttacks.add(attack);
        }
    }

    public void resolveAll(GameMap map) throws PositionOutOfBoundsException {
        List<OccupiedCell> occupiedCells = map.getOccupiedCells();

        for (PlannedAttack attack : plannedAttacks) {
            Position currentPosition = findUnitPosition(attack.getAttacker(), occupiedCells);
            try {
                attack.executeFrom(currentPosition, map);
            } catch (PositionOutOfBoundsException e) {
                // Ignore attacks that go out of bounds.
            }
        }
        plannedAttacks.clear();
    }

    public List<PlannedAttack> getPlannedAttacks() {
        return List.copyOf(plannedAttacks);
    }

    private Position findUnitPosition(Unit targetUnit, Iterable<OccupiedCell> occupiedCells) {
        for (OccupiedCell cell : occupiedCells) {
            if (cell.getUnit().equals(targetUnit)) {
                return cell.getPosition();
            }
        }
        return null;
    }

    public List<Position> getThreatenedPositions(GameMap map) {
        List<Position> positions = new ArrayList<>();

        for (PlannedAttack attack : plannedAttacks) {
            if (attack.getAttacker().isAlive()) {
                Position currentPosition = findUnitPosition(
                        attack.getAttacker(),
                        map.getOccupiedCells()
                );

                if (currentPosition != null) {
                    Position target = attack.getTargetFrom(currentPosition);
                    positions.add(target);
                }
            }
        }

        return positions;
    }

}
