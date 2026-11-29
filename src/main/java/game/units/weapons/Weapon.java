package game.units.weapons;

import java.util.List;

import game.map.GameMap;
import game.position.Position;

public interface Weapon {
    boolean attack(GameMap map, Position origin, Position target);
    
    List<Position> getTargetablePositions(GameMap map, Position origin);
    
    default List<Position> getTargetablePositions(GameMap map, Position origin, Position ignoredPos) {
    	return getTargetablePositions(map, origin);
    }
}
