package game.units.behavior.player;

import game.battle.planning.AttackPlanner;
import game.map.GameMap;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;
import game.units.actions.AttackAction;
import game.units.actions.MoveAction;
import game.units.actions.UnitAction;
import game.units.behavior.Behavior;
import game.units.behavior.player.state.ReadyState;
import game.units.behavior.player.state.TurnState;

public class PlayerBehavior implements Behavior {
    private final TurnUndoTracker undoTracker;
    private TurnState state;
    private Unit unit;

    public PlayerBehavior() {
        this(new TurnUndoTracker());
    }

    public PlayerBehavior(TurnUndoTracker undoTracker) throws IllegalArgumentException {
        if (undoTracker == null) {
            throw new IllegalArgumentException("Undo tracker cannot be null");
        }
        this.undoTracker = undoTracker;
        this.state = new ReadyState();
    }

    public void setUnit(Unit unit) throws IllegalArgumentException {
        if (unit == null) {
            throw new IllegalArgumentException("Unit cannot be null");
        }
        this.unit = unit;
    }

    public boolean belongsTo(Unit unit) {
        return this.unit == unit;
    }

    @Override
    public void executePhase(Unit unit, Position origin, GameMap map, AttackPlanner planner) throws PositionOutOfBoundsException {
        // Resetea el estado al inicio del turno
        this.state = new ReadyState();
        this.undoTracker.reset();
    }

    public void executeAction(UnitAction action, GameMap map) throws IllegalStateException {
        try {
            action.executeWith(this, map);
        } catch (PositionOutOfBoundsException e) {
            throw new IllegalStateException("Position out of bounds during action execution: " + e.getMessage());
        }
    }

    public void executeMove(MoveAction action, GameMap map) throws PositionOutOfBoundsException {
        this.state = this.state.move(action, map);
    }

    public void executeAttack(AttackAction action, GameMap map) throws PositionOutOfBoundsException {
        this.state = this.state.attack(action, map);
    }

    public void undoMovement(GameMap map) throws IllegalStateException {
        try {
            this.state = this.state.undo(map, this.undoTracker);
        } catch (PositionOutOfBoundsException e) {
            throw new IllegalStateException("Position out of bounds during undo movement: " + e.getMessage());
        }
    }

    public boolean canUndoMovement() {
        return this.state.canUndo(this.undoTracker);
    }

    public boolean canMove() {
        return this.state.canMove();
    }

    public boolean canAttack() {
        return this.state.canAttack();
    }

}
