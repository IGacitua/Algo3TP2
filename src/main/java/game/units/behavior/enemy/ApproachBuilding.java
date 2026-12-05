package game.units.behavior.enemy;

import game.map.GameMap;
import game.position.Position;
import game.units.Unit;
import game.units.actions.UnitAction;

import java.util.List;

public class ApproachBuilding implements BehaviorRule {

    @Override
    public List<UnitAction> evaluate(Unit unit, Position unitPosition, GameMap map) {
        List<Position> positions = map.getReachablePositions(unitPosition, unit.getRemainingMovement());
        Position bestPos = findClosestPositionToTarget(map, positions);

        return bestPos == null
                ? null
                : List.of(unit.getMovementAction(unitPosition, bestPos));
    }

    private Position findClosestPositionToTarget(GameMap map, Iterable<Position> positions) {
        Position bestPos = null;
        double minDistance = Double.MAX_VALUE;

        for (Position pos : positions) {
            Position target = map.findClosestVekTarget(pos);
            if (target == null) {
                return null; // No targets left anywhere
            }

            double distance = pos.getOrthogonalDistance(target);
            boolean isBetter = bestPos == null
                    || distance < minDistance
                    || (distance == minDistance && pos.isCloserToOrigin(bestPos));

            if (isBetter) {
                bestPos = pos;
                minDistance = distance;
            }
        }
        return bestPos;
    }
}