package game.units.weapons.mekWeapons;

import java.util.ArrayList;
import java.util.List;

import game.map.GameMap;
import game.map.cell.Cell;
import game.position.Position;
import game.units.weapons.Weapon;

public class Artillery implements Weapon {

    private static final int DAMAGE = 1;
    private static final int MIN_RANGE = 2;

    @Override
    public boolean attack(GameMap map, Position origin, Position target) {
        if (!isInRange(origin, target)) {
            throw new IllegalArgumentException(
                    "Artillery can only target tiles in a straight line at distance 2 or more."
            );
        }

        map.attackCell(target, DAMAGE);
        map.pushAllAdjacent(target);

        return true;
    }

    private boolean isInRange(Position origin, Position target) {
        boolean straightLine = origin.getX() == target.getX()
                || origin.getY() == target.getY();

        return straightLine
                && origin.getOrthogonalDistance(target) >= MIN_RANGE;
    }

    @Override
    public List<Position> getTargetablePositions(GameMap map, Position origin) {
        List<Position> positions = new ArrayList<>();
        Cell[][] board = map.getBoard();

        for (int x = 0; x < board.length; x++) {
            for (int y = 0; y < board[x].length; y++) {
                Position target = new Position(x, y);

                if (isInRange(origin, target)) {
                    positions.add(target);
                }
            }
        }

        return positions;
    }
}
