package game.units.behavior.enemy;

import game.map.GameMap;
import game.map.cell.Cell;
import game.position.Position;
import game.units.Unit;
import game.units.actions.UnitAction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public abstract class AttackRule implements BehaviorRule {

    protected abstract boolean isValidTarget(Cell cell);

    @Override
    public List<UnitAction> evaluate(Unit unit, Position unitPosition, GameMap map) {
        Position bestPos = null;
        Position bestTarget = null;

        for (Position pos : getCandidatePositions(unit, unitPosition, map)) {
            for (Position target : unit.getTargetablePositions(map, pos, unitPosition)) {
                if (!isValidTarget(map.getCellAt(target))) {
                    continue;
                }

                if (bestPos == null || pos.isCloserToOrigin(bestPos)) {
                    bestPos = pos;
                    bestTarget = target;
                } else if (pos.equals(bestPos) && target.isCloserToOrigin(bestTarget)) {
                    bestTarget = target;
                }
            }
        }

        return bestPos == null ? null : buildPlan(unit, unitPosition, bestPos, bestTarget);
    }
    
    private Collection<Position> getCandidatePositions(Unit unit, Position unitPosition, GameMap map) {
        Collection<Position> positions = new ArrayList<>(map.getReachablePositions(unitPosition, unit.getMovementRange()));
        if (!positions.contains(unitPosition)) {
            positions.add(unitPosition);
        }
        return positions;
    }

    private List<UnitAction> buildPlan(Unit unit, Position from, Position attackFrom, Position target) {
        List<UnitAction> plan = new ArrayList<>();
        if (!attackFrom.equals(from)) {
            plan.add(unit.getMovementAction(from, attackFrom));
        }
        plan.add(unit.getAttackAction(attackFrom, target));
        return plan;
    }
}