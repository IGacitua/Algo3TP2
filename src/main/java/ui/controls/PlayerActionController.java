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
import game.battle.BattleState;
import ui.components.BattleResultDialog;

public class PlayerActionController implements Observer<Integer> {

    private final BattleManager battleManager;
    private final InfoPane infoPane;

    private Unit selectedUnit;
    private PlayerBehavior selectedBehavior;
    private Position selectedOrigin;
    private BoardDisplay boardDisplay;
    private List<Position> movementPositions = new ArrayList<>();
    private List<Position> attackPositions = new ArrayList<>();

    public PlayerActionController(BattleManager battleManager,
                                  InfoPane infoPane) {
        this.battleManager = battleManager;
        this.infoPane = infoPane;

        battleManager.getTurnManager().addObserver(this);
    }

    private boolean selectUnit(Unit unit, Position origin) {
        if (!isPlayerTurn() || unit == null) {
            return false;
        }

        if (!unit.isInTeam(Team.Player) || !unit.isAlive()) {
            return false;
        }

        PlayerBehavior behavior = findPlayerBehavior(unit);

        if (behavior == null) {
            return false;
        }

        this.selectedUnit = unit;
        this.selectedBehavior = behavior;
        this.selectedOrigin = origin;

        infoPane.selectUnit(unit);

        return true;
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
                == TurnPhase.PLAYER
                && battleManager.getBattleResult()
                == BattleState.ONGOING;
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
        attackPositions.clear();
    }

    @Override
    public void notify(Integer phaseIndex) {
        clearSelection();
        refreshThreatenedPositions();
        refreshEmergencePositions();
    }

    public void connectBoard(BoardDisplay boardDisplay) {
        this.boardDisplay = boardDisplay;
    }

    private void showMovementPositions() {
        attackPositions.clear();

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

        if (attackPositions.contains(position)) {
            attackSelectedUnit(position);
        } else if (movementPositions.contains(position)) {
            moveSelectedUnit(position);
        } else if (selectUnit(unit, position)) {
            showMovementPositions();
        }
    }

    public void handleRightClick(Unit unit, Position position) {
        if (!isPlayerTurn()) {
            return;
        }

        if (selectUnit(unit, position)) {
            showAttackPositions();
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
        checkBattleResult();
    }

    private void showAttackPositions() {
        movementPositions.clear();
        attackPositions = new ArrayList<>();

        if (selectedBehavior.canAttack()
                && battleManager.getBattleMap()
                .getCellAt(selectedOrigin)
                .hasUnitThatCanAttack()) {

            attackPositions = selectedUnit.getTargetablePositions(
                    battleManager.getBattleMap(),
                    selectedOrigin,
                    null
            );
        }

        boardDisplay.highlightPositions(attackPositions, true);
    }

    private void attackSelectedUnit(Position target) {
        if (selectedBehavior == null
                || !selectedBehavior.canAttack()) {
            return;
        }

        if (battleManager.getBattleMap()
                .getCellAt(selectedOrigin).peekUnit() != selectedUnit) {
            clearSelection();
            return;
        }

        UnitAction action = selectedUnit.getAttackAction(
                selectedOrigin,
                target
        );

        selectedBehavior.executeAction(
                action,
                battleManager.getBattleMap()
        );

        clearSelection();
        refreshThreatenedPositions();
        checkBattleResult();
    }

    private void refreshThreatenedPositions() {
        if (boardDisplay == null) {
            return;
        }

        List<Position> threatenedPositions = new ArrayList<>();

        if (isPlayerTurn()) {
            threatenedPositions = battleManager.getAttackPlanner()
                    .getThreatenedPositions(
                            battleManager.getBattleMap()
                    );
        }

        boardDisplay.showThreatenedPositions(threatenedPositions);
    }

    private void refreshEmergencePositions() {
        if (boardDisplay == null) {
            return;
        }

        List<Position> emergencePositions = new ArrayList<>();

        if (battleManager.getBattleResult() == BattleState.ONGOING) {
            emergencePositions = battleManager.getEmergencePlanner()
                    .getEmergencePositions();
        }

        boardDisplay.showEmergencePositions(emergencePositions);
    }

    private void checkBattleResult() {
        BattleState result = battleManager.getBattleResult();

        if (result != BattleState.ONGOING) {
            clearSelection();
            refreshThreatenedPositions();
            refreshEmergencePositions();
            infoPane.refreshUndoButton();

            BattleResultDialog.show(result);
        }
    }
}
