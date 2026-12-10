package game.battle.planning;

import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;

public class PlannedAttack {
    private final Unit attacker;
    private final Position origin;
    private final int dx;
    private final int dy;

    public PlannedAttack(Unit attacker, Position origin, Position target) {
        this.attacker = attacker;
        this.origin = origin;
        this.dx = target.getX() - origin.getX();
        this.dy = target.getY() - origin.getY();
    }

    public boolean shouldResolve() {
        return this.attacker.isAlive();
    }

    public Unit getAttacker() {
        return attacker;
    }

    public Position getOrigin() {
        return this.origin;
    }

    public void executeFrom(Position currentPosition, GameMap map)
            throws PositionOutOfBoundsException {

        if (!attacker.isAlive() || currentPosition == null) {
            return;
        }

        Position currentTarget = getTargetFrom(currentPosition);

        attacker.getAttackAction(currentPosition, currentTarget)
                .tryExecute(map);
    }

    public Position getTargetFrom(Position currentPosition) {
        return currentPosition.getMoved(dx, dy);
    }

}
