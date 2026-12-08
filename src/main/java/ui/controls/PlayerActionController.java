package ui.controls;

import game.battle.BattleManager;
import game.battle.TurnPhase;
import game.units.Team;
import game.units.Unit;
import game.units.behavior.player.PlayerBehavior;
import game.utils.observer.Observer;
import ui.components.InfoPane;
import game.position.Position;
import java.util.ArrayList;
import java.util.List;
import ui.components.board.BoardDisplay;
import game.units.actions.UnitAction;
public class PlayerActionController implements Observer<Integer> {

    private final BattleManager battleManager;
    private final InfoPane infoPane;

    private Unit selectedUnit;
    private PlayerBehavior selectedBehavior;
    private Position selectedOrigin;
    private BoardDisplay boardDisplay;
    private List<Position> movementPositions = new ArrayList<>();

    public PlayerActionController(BattleManager battleManager,
                                  InfoPane infoPane) {
        this.battleManager = battleManager;
        this.infoPane = infoPane;

        battleManager.getTurnManager().addObserver(this);
    }

    public void selectUnit(Unit unit, Position origin) {
        if (!isPlayerTurn() || unit == null) {
            return;
        }

        if (!unit.isInTeam(Team.Player) || !unit.isAlive()) {
            return;
        }

        PlayerBehavior behavior = findPlayerBehavior(unit);

        if (behavior == null) {
            return;
        }

        this.selectedUnit = unit;
        this.selectedBehavior = behavior;
        this.selectedOrigin = origin;

        infoPane.selectUnit(unit);

        showMovementPositions();
    }

    private PlayerBehavior findPlayerBehavior(Unit unit) {
        for (PlayerBehavior behavior : battleManager.getPlayerBehaviors()) {
            if (behavior.belongsTo(unit)) {
                return behavior;
            }
        }

        return null;
    }

    private boolean isPlayerTurn() {
        return battleManager.getTurnManager().getCurrentPhase()
                == TurnPhase.PLAYER;
    }

    private void clearSelection() {
        this.selectedUnit = null;
        this.selectedBehavior = null;
        this.selectedOrigin = null;

        infoPane.selectUnit(null);

        if (boardDisplay != null) {
            boardDisplay.highlightPositions(new ArrayList<>());
        }

        movementPositions.clear();
    }

    @Override
    public void notify(Integer phaseIndex) {
        clearSelection();
    }

    public void connectBoard(BoardDisplay boardDisplay) {
        this.boardDisplay = boardDisplay;
    }

    private void showMovementPositions() {
        movementPositions = new ArrayList<>();

        if (selectedBehavior.canMove()) {
            movementPositions = battleManager.getBattleMap()
                    .getReachablePositions(
                            selectedOrigin,
                            selectedUnit.getRemainingMovement()
                    );
        }

        boardDisplay.highlightPositions(movementPositions);
    }

    public void handleLeftClick(Unit unit, Position position) {
        if (!isPlayerTurn()) {
            return;
        }

        if (movementPositions.contains(position)) {
            moveSelectedUnit(position);
        } else {
            selectUnit(unit, position);
        }
    }

    private void moveSelectedUnit(Position destination) {
        if (selectedBehavior == null
                || !selectedBehavior.canMove()) {
            return;
        }

        UnitAction action = selectedUnit.getMovementAction(
                selectedOrigin,
                destination
        );

        selectedBehavior.executeAction(
                action,
                battleManager.getBattleMap()
        );

        if (battleManager.getBattleMap()
                .getCellAt(destination).peekUnit() == selectedUnit) {

            selectedOrigin = destination;
        }

        showMovementPositions();
        infoPane.refreshUndoButton();
    }
}
