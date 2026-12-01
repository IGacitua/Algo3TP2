package game.battle.planning;

import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class EmergencePlanner {
    private final Collection<PlannedEmergence> plannedEmergences = new ArrayList<>();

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
}
