package game.battle.planning;

import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;

public class PlannedEmergence {
    private static final int BLOCK_DAMAGE = 1;

    private final Position position;
    private final Unit vek;

    public PlannedEmergence(Position position, Unit vek) {
        this.position = position;
        this.vek = vek;
    }

    public Position getPosition() {
        return position;
    }

    public Unit getVek() {
        return vek;
    }

    public boolean tryEmerge(GameMap map) throws PositionOutOfBoundsException {
        if (map.hasUnitAt(this.position)) {
            map.attackCell(this.position, BLOCK_DAMAGE);
            return false;
        }
        
        return map.tryPlaceUnit(this.vek, this.position);
    }

}
