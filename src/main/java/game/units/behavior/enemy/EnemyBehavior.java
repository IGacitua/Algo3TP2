package game.units.behavior.enemy;

import game.battle.planning.AttackPlanner;
import game.battle.planning.PlannedAttack;
import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;
import game.units.actions.UnitAction;
import game.units.behavior.Behavior;

import java.util.ArrayList;
import java.util.List;

public class EnemyBehavior implements Behavior {
    private final List<BehaviorRule> rules;

    public EnemyBehavior() {
        this.rules = new ArrayList<>();
        rules.add(new AttackBuilding());
        rules.add(new AttackPlayer());
        rules.add(new ApproachBuilding());
    }

    @Override
    public void executePhase(Unit unit, Position origin, GameMap map, AttackPlanner planner) throws PositionOutOfBoundsException {
        List<UnitAction> actionsToExecute = evaluatePriorityRules(unit, origin, map);
        if (actionsToExecute != null) {
            for (UnitAction action : actionsToExecute) {
                action.executeWith(this, unit, map, planner);
            }
        }
    }

    public void announceAttack(Unit unit, Position origin, Position target, AttackPlanner planner) {
        planner.announceAttack(new PlannedAttack(unit, origin, target));
    }

    private List<UnitAction> evaluatePriorityRules(Unit unit, Position origin, GameMap map) {
        for (BehaviorRule rule : rules) {
            List<UnitAction> actions = rule.evaluate(unit, origin, map);
            if (actions != null) {
                return actions;
            }
        }
        return null;
    }
}
	