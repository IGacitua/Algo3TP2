package game.units.weapons;

import java.util.ArrayList;
import java.util.List;

import game.map.GameMap;
import game.position.Position;
import game.position.direction.OrthogonalDirection;
import game.position.direction.*;

public abstract class LineWeapon implements Weapon {
	
	private static final OrthogonalDirection[] DIRECTIONS = {
			new North(), new South(), new East(), new West()
	};

    @Override
    public boolean attack(GameMap map, Position origin, Position target) {
        OrthogonalDirection fireDirection = origin.getDirectionTo(target);
        return fireAlongLine(map, origin, fireDirection);
    }
    
    @Override
    public List<Position> getTargetablePositions(GameMap map, Position origin) {
        return getTargetablePositions(map, origin, null);
    }
    
    @Override
    public List<Position> getTargetablePositions(GameMap map, Position origin, Position ignoredPos) {
    	List<Position> targets = new ArrayList<>();

        for (OrthogonalDirection dir : DIRECTIONS) {
        	Position hit = map.findFirstObstacle(origin, dir, ignoredPos);
            if (hit != null) {
                targets.add(hit);
            }
        }
        return targets;
    }

    protected boolean fireAlongLine(GameMap map, Position origin, OrthogonalDirection fireDirection) {
        Position current = origin.getAdjacent(fireDirection);
        Position found = map.findFirstObstacle(current, fireDirection);

        if (found == null) {
            return false; // TODO: Cambiar a que devuelva una excepción y hacer try/catch
        }

        onHit(map, found, fireDirection);
        return true;
    }

    protected abstract void onHit(GameMap map, Position hit, OrthogonalDirection fireDirection);
}