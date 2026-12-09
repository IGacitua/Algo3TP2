package game.units;

public class UnitData {
    private final int health;
    private final int maxHealth;
    private final double remainingMovement;
    private final boolean isAlive;
    private final boolean isContaminated;
    private final Unit unit;

    public UnitData(Unit unit, int health, int maxHealth, double remainingMovement, boolean isAlive, boolean isContaminated) {
        this.unit = unit;
        this.health = health;
        this.maxHealth = maxHealth;
        this.remainingMovement = remainingMovement;
        this.isAlive = isAlive;
        this.isContaminated = isContaminated;
    }

    public boolean isSameUnit(Unit other) {
        return this.unit == other;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public double getMovement() {
        return remainingMovement;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public boolean isContaminated() {
        return isContaminated;
    }
}
