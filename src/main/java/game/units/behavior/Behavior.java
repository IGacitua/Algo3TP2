package game.units.behavior;

import game.core.planning.AttackPlanner;
import game.map.GameMap;
import game.position.Position;
import game.position.PositionOutOfBoundsException;
import game.units.Unit;

public interface Behavior {
    void executePhase(Unit unit, Position origin, GameMap map, AttackPlanner planner) throws PositionOutOfBoundsException;
}
