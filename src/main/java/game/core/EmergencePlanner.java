package game.core;

import java.util.ArrayList;
import java.util.List;

import game.map.GameMap;
import game.position.Position;
import game.position.PositionOutOfBoundsException;
import game.units.Unit;

public class EmergencePlanner {
    private final List<PlannedEmergence> plannedEmergences = new ArrayList<>();

    public void announceEmergence(Position position, Unit vek) {
        this.plannedEmergences.add(new PlannedEmergence(position, vek));
    }

    public List<PlannedEmergence> getPlannedEmergences() {
        return List.copyOf(this.plannedEmergences);
    }

    public void resolveAll(GameMap map) throws PositionOutOfBoundsException {
        List<PlannedEmergence> remaining = new ArrayList<>();
        boolean emerged = false;
        for (PlannedEmergence emergence : this.plannedEmergences) {
            emerged = emergence.tryEmerge(map);
            if (!emerged) {
                remaining.add(emergence);
            }
        }
        this.plannedEmergences.clear();
        this.plannedEmergences.addAll(remaining);
    }
}
