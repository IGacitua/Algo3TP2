package game.units.behavior;

import game.battle.planning.AttackPlanner;
import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;

public interface Behavior {
    void executePhase(Unit unit, Position origin, GameMap map, AttackPlanner planner) throws PositionOutOfBoundsException;
}
