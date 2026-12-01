package game.units.actions;

import game.battle.planning.AttackPlanner;
import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.units.Unit;
import game.units.behavior.enemy.EnemyBehavior;
import game.units.behavior.player.PlayerBehavior;

public interface UnitAction {
    boolean tryExecute(GameMap map) throws PositionOutOfBoundsException;

    void executeWith(PlayerBehavior behavior, GameMap map) throws PositionOutOfBoundsException;

    void executeWith(EnemyBehavior behavior, Unit unit, GameMap map, AttackPlanner planner) throws PositionOutOfBoundsException;
}
