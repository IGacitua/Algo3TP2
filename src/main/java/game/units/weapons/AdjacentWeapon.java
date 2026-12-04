package game.units.weapons;

import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.position.direction.*;

import java.util.ArrayList;
import java.util.List;

public abstract class AdjacentWeapon implements Weapon {

    private static final OrthogonalDirection[] DIRECTIONS = {
            new North(), new South(), new East(), new West()
    };

    private final int damage;

    protected AdjacentWeapon(int damage) {
        this.damage = damage;
    }

    @Override
    public boolean attack(GameMap map, Position origin, Position target) {
        if (origin.getOrthogonalDistance(target) != 1.0) {
            throw new IllegalArgumentException(
                    "Weapon can only target an orthogonally adjacent tile."
            );
        }

        map.attackCell(target, this.damage);
        onHit(map, origin, target);

        return true;
    }

    @Override
    public List<Position> getTargetablePositions(GameMap map, Position origin) {
        List<Position> targets = new ArrayList<>();

        for (OrthogonalDirection direction : DIRECTIONS) {
            Position target = origin.getAdjacent(direction);

            try {
                map.getCellAt(target);
                targets.add(target);
            } catch (PositionOutOfBoundsException e) {
                // Skip positions outside the map.
            }
        }

        return targets;
    }

    protected void onHit(GameMap map, Position origin, Position target) {
        // No additional effect by default.
    }
}