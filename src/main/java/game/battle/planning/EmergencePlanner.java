package game.battle.planning;

import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;
import game.units.UnitFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

public class EmergencePlanner {
    private final Collection<PlannedEmergence> plannedEmergences = new ArrayList<>();
    private final Random random = new Random();

    public void announceEmergence(Position position, Unit vek) {
        this.plannedEmergences.add(new PlannedEmergence(position, vek));
    }

    public List<PlannedEmergence> getPlannedEmergences() {
        return List.copyOf(this.plannedEmergences);
    }

    public void resolveAll(GameMap map) throws PositionOutOfBoundsException {
        Collection<PlannedEmergence> remaining = new ArrayList<>();
        for (PlannedEmergence emergence : this.plannedEmergences) {
            if (!emergence.tryEmerge(map)) {
                remaining.add(emergence);
            }
        }
        this.plannedEmergences.clear();
        this.plannedEmergences.addAll(remaining);
    }

    public void planNextEmergence(GameMap map) throws PositionOutOfBoundsException {
        Unit nextVek = UnitFactory.createRandomVek();
        List<Position> availablePositions = map.getAvailablePositions(nextVek);
        availablePositions.removeAll(getEmergencePositions());

        if (availablePositions.isEmpty()) {
            return;
        }

        Position emergencePosition = availablePositions.get(random.nextInt(availablePositions.size()));
        announceEmergence(emergencePosition, nextVek);
    }

    public List<Position> getEmergencePositions() {
        List<Position> positions = new ArrayList<>();
        for (PlannedEmergence emergence : this.plannedEmergences) {
            positions.add(emergence.getPosition());
        }
        return positions;
    }
}
