package game.units;

import game.battle.planning.AttackPlanner;
import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.actions.AttackAction;
import game.units.actions.MoveAction;
import game.units.actions.UnitAction;
import game.units.behavior.Behavior;
import game.units.movement.Movement;
import game.units.weapons.Weapon;
import game.utils.observer.Observable;

import java.util.ArrayList;
import java.util.List;

public class Unit extends Observable<UnitData> {
    private final String label;
    private final Health health;
    private final Movement movement;
    private final Weapon weapon;
    private final Team team;
    private final Behavior behavior;

    private boolean contaminated = false;

    public Unit(String label, Team team, Weapon weapon, int maximumHealth, Movement movement, Behavior behavior) {
        if (movement == null) {
            throw new IllegalArgumentException("Movement type cannot be null");
        }

        this.label = label;
        this.team = team;
        this.health = new Health(maximumHealth);
        this.movement = movement;
        this.weapon = weapon;
        this.behavior = behavior;
    }

    public void executeBehavior(Position origin, GameMap map, AttackPlanner planner) throws PositionOutOfBoundsException {
        this.resetMovementDistance();
        if (behavior != null) {
            behavior.executePhase(this, origin, map, planner);
        }
    }

    public String getLabel() {
        return label;
    }

    // Team

    public boolean isInTeam(Team team) {
        return this.team.equals(team);
    }

    // Actions

    public UnitAction getAttackAction(Position origin, Position target) {
        return new AttackAction(weapon, origin, target);
    }

    public UnitAction getMovementAction(Position origin, Position destination) {
        return new MoveAction(this, origin, destination);
    }

    // HP

    public int getHealth() {
        return health.getValue();
    }

    public int getMaximumHealth() {
        return health.getMaximum();
    }

    public void dealDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }

        int effectiveDamage = !contaminated
                ? amount
                : amount * 2;

        health.receiveDamage(effectiveDamage);
        notifyObservers(getData());
    }

    public boolean isDamaged() {
        return health.isDamaged();
    }

    public boolean isAlive() {
        return health.isAlive();
    }

    public void kill() {
        health.kill();
        notifyObservers(getData());
    }

    // Status

    public void contaminate() {
        if (movement.canBeContaminated()) {
            contaminated = true;
        }

        notifyObservers(getData());
    }

    public boolean isContaminated() {
        return contaminated;
    }

    public void removeContamination() {
        contaminated = false;
        notifyObservers(getData());
    }

    // Movement

    private void resetMovementDistance() {
        this.movement.resetRemainingMovement();
        notifyObservers(getData());
    }

    public boolean canMoveToWater(boolean forced) {
        return movement.canMoveToWater(forced);
    }

    public void reduceMovement(double value) {
        this.movement.reduceMovement(value);
        notifyObservers(getData());
    }

    public boolean canMove(boolean forced, double movementCost) {
        return this.movement.canMove(forced, movementCost);
    }

    public boolean diesOnWater() {
        return this.movement.diesOnWater();
    }

    public boolean canAttackFromWater() {
        return this.movement.canAttackFromWater();
    }

    public double getRemainingMovement() {
        return this.movement.getRemainingMovement();
    }

    public List<Position> getTargetablePositions(GameMap map, Position origin, Position ignoredPos) {
        if (this.weapon == null) {
            return new ArrayList<>();
        }
        return this.weapon.getTargetablePositions(map, origin, ignoredPos);
    }

    // Observers

    public UnitData getData() {
        return new UnitData(
                this,
                getHealth(),
                getMaximumHealth(),
                getRemainingMovement(),
                isAlive(),
                isContaminated());
    }
}
