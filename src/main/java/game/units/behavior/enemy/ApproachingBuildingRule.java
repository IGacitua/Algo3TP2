package game.units.behavior.enemy;

import game.map.GameMap;
import game.position.Position;
import game.position.PositionOutOfBoundsException;
import game.units.Unit;
import game.units.actions.UnitAction;

import java.util.ArrayList;
import java.util.List;

public class ApproachingBuildingRule implements BehaviorRules {

	private List<UnitAction> getBestPlan(Unit unit, Position unitPosition, GameMap map) throws PositionOutOfBoundsException {
    	Position bestPos = null;
        double minDistance = Double.MAX_VALUE;

        List<Position> positions = map.getReachablePositions(unitPosition, unit.getMovementRange());
        for (Position pos : positions) {
            Position targetBuilding = map.findClosestVekTarget(pos);
            if (targetBuilding == null) {
                return null;
            }

            double distance = pos.getOrthogonalDistance(targetBuilding);

            if (distance < minDistance) {
                minDistance = distance;
                bestPos = pos;
                
            } else if (distance == minDistance) {
                if (bestPos == null || pos.isCloserToOrigin(bestPos)) {
                    bestPos = pos;
                }
            }
        }

        if (bestPos == null) {
            return null;
        }

        List<UnitAction> bestPlan = new ArrayList<>();
        bestPlan.add(unit.getMovementAction(unitPosition, bestPos));
        return bestPlan;
    }

    @Override
    public List<UnitAction> evaluate(Unit unit, Position unitPosition, GameMap map) {
    	try {
            return getBestPlan(unit, unitPosition, map);
        } catch (PositionOutOfBoundsException e) {
            throw new RuntimeException(e);
        }
    }
}
