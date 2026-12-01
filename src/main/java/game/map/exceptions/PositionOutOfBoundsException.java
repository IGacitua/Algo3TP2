package game.map.exceptions;

import game.position.Position;

public class PositionOutOfBoundsException extends RuntimeException {
    public PositionOutOfBoundsException(Position position) {
        super(position + "is out of bounds.");
    }

    public PositionOutOfBoundsException(int x, int y) {
        super(new Position(x, y) + "is out of bounds.");
    }
}
