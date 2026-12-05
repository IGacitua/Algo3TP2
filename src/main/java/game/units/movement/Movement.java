package game.units.movement;

import game.utils.observer.Observable;

public abstract class Movement extends Observable<Double> {

    protected final double maximum;
    protected double current;

    public Movement(int maxDistance) {
        this.maximum = maxDistance;
        this.current = maxDistance;
    }

    public void resetRemainingMovement() {
        this.current = maximum;
    }

    public boolean canMove(boolean forced, double movementCost) {
        if (forced) {
            return true;
        }

        return (current - movementCost) >= 0;
    }

    public void reduceMovement(double value) {
        current -= value;
    }

    public abstract boolean canBeContaminated();

    public abstract boolean canMoveToWater(boolean pushed);

    public abstract boolean diesOnWater();

    public abstract boolean canAttackFromWater();

    public double getRemainingMovement() {
        return this.current;
    }
}
