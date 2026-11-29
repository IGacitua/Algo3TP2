package game.units.behavior.enemy;

import game.map.GameMap;
import game.position.Position;
import game.units.Unit;
import game.units.actions.UnitAction;

import java.util.ArrayList;
import java.util.List;

public class ApproachingBuildingRule implements BehaviorRules {

    @Override
    public List<UnitAction> evaluate(Unit unit, Position unitPosition, GameMap map) {

        List<Position> positions = map.getReachablePositions(unitPosition, unit.getMovementRange());
        Position bestPos = findBestPosition(map, positions);
        if (bestPos == null) {
            return null;
        }

        List<UnitAction> bestPlan = new ArrayList<>();
        bestPlan.add(unit.getMovementAction(unitPosition, bestPos));
        return bestPlan;
    }

    private Position findBestPosition(GameMap map, Iterable<Position> positions) {
        Position bestPos = null;
        double minDistance = Double.MAX_VALUE;

        for (Position pos : positions) {
            Position targetBuilding = map.findClosestVekTarget(pos);
            if (targetBuilding == null) {
                return null;
            }

            double distance = pos.getOrthogonalDistance(targetBuilding);

            if (distance < minDistance) {
                minDistance = distance;
                bestPos = pos;
            } else if (distance == minDistance && (bestPos == null || pos.isCloserToOrigin(bestPos))) {
                bestPos = pos;
            }
        }

        return bestPos;
    }
}
