package game.units.behavior.enemy;

import game.map.GameMap;
import game.map.cell.Cell;
import game.position.Position;
import game.units.Team;
import game.units.Unit;
import game.units.actions.UnitAction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class MechAttackRule implements BehaviorRules {
    @Override
    public List<UnitAction> evaluate(Unit unit, Position unitPosition, GameMap map) {

        Collection<Position> positions = new ArrayList<>(map.getReachablePositions(unitPosition, unit.getMovementRange()));
        if (!positions.contains(unitPosition)) {
            positions.add(unitPosition);
        }
        Position bestPos = null;
        Position bestTarget = null;

        for (Position pos : positions) {
            List<Position> targets = unit.getTargetablePositions(map, pos);

            for (Position target : targets) {
                Cell cell = map.getCellAt(target);
                if (cell.hasUnit(u -> u.isInTeam(Team.Player)) && cell.canDamage()) {
                    if (bestPos == null || pos.isCloserToOrigin(bestPos)) {
                        bestPos = pos;
                        bestTarget = target;
                    } else if (pos.equals(bestPos) && target.isCloserToOrigin(bestTarget)) {
                        bestTarget = target;
                    }
                }
            }
        }
        if (bestPos == null) {
            return null;
        }

        List<UnitAction> bestPlan = new ArrayList<>();
        if (!bestPos.equals(unitPosition)) {
            bestPlan.add(unit.getMovementAction(unitPosition, bestPos));
        }
        bestPlan.add(unit.getAttackAction(bestPos, bestTarget));
        return bestPlan;
    }
}
