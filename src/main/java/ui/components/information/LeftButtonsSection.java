package ui.components.information;

import game.battle.BattleManager;
import game.battle.BattleState;
import game.battle.TurnManager;
import game.battle.TurnPhase;
import game.units.Unit;
import game.units.behavior.player.PlayerBehavior;
import game.utils.observer.Observer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import game.battle.BattleState;
import ui.components.BattleResultDialog;

public class LeftButtonsSection extends VBox implements Observer<Integer> {

    private static final String BACKGROUND_COLOR = "white";

    private static final double PADDING = 5;
    private static final double BUTTON_SPACING = 10;
    private static final double HEIGHT_RATIO = 0.8; // fraction of the section's height
    private static final String BUTTON_STYLE = "-fx-font-size: 12px;";

    private final Button undoButton = new Button("Undo Movement");
    private final Button endTurnButton = new Button("End Turn");
    private final BattleManager battleManager;
    private final TurnManager turnManager;
    
    private PlayerBehavior selectedMech;

    private boolean resultShown = false;

    public LeftButtonsSection(BattleManager battleManager) {
        this.battleManager = battleManager;
        this.turnManager = battleManager.getTurnManager();

        setAlignment(Pos.CENTER);
        setPadding(new Insets(PADDING));
        setStyle("-fx-background-color: " + BACKGROUND_COLOR + ";");

        Button quitButton = new Button("Quit Game");
        quitButton.setOnAction(e -> Platform.exit());
        undoButton.setOnAction(e -> undoSelectedMechMovement());
        endTurnButton.setOnAction(e -> endPlayerTurn());

        HBox row = new HBox(
                BUTTON_SPACING,
                quitButton,
                undoButton,
                endTurnButton
        );
        row.setAlignment(Pos.CENTER);
        row.setMinHeight(0);
        row.prefHeightProperty().bind(heightProperty().multiply(HEIGHT_RATIO));
        row.setMaxHeight(USE_PREF_SIZE);

        for (Button button : new Button[]{
                quitButton, undoButton, endTurnButton}) {
            button.setStyle(BUTTON_STYLE);
            button.setMinSize(0, 0);
            button.setPrefWidth(0); // equal starting size, so the growth splits evenly
            button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        getChildren().add(row);

        this.turnManager.addObserver(this);
        setUndoDisabled(true);
        refreshEndTurnButton();
    }

    public void selectUnit(Unit unit) {
        this.selectedMech = findPlayerBehavior(unit);
        refreshUndoButton();
    }

    public void refreshUndoButton() {
        setUndoDisabled(!canUndoSelectedMechMovement());
        refreshEndTurnButton();
    }

    @Override
    public void notify(Integer phaseIndex) {
        if (!isPlayerTurn()) {
            this.selectedMech = null;
        }

        refreshUndoButton();
        refreshEndTurnButton();

        BattleState battleResult = battleManager.getBattleResult();
        if (!resultShown && battleResult != BattleState.ONGOING) {
            resultShown = true;
            Platform.runLater(() -> BattleResultDialog.show(battleResult));
        }
    }

    public void undoSelectedMechMovement() {
        if (!canUndoSelectedMechMovement()) {
            return;
        }
        this.selectedMech.undoMovement(battleManager.getBattleMap());
        refreshUndoButton();
    }

    /**
     * Enables or disables the "Undo Movement" button.
     */
    public void setUndoDisabled(boolean disabled) {
        undoButton.setDisable(disabled);
    }

    private boolean canUndoSelectedMechMovement() {
        if (!isPlayerTurn()) {
            return false;
        }
        if (this.selectedMech == null) {
            return false;
        }
        return this.selectedMech.canUndoMovement();
    }

    private boolean isPlayerTurn() {
        return turnManager.getCurrentPhase() == TurnPhase.PLAYER
                && battleManager.getBattleResult() == BattleState.ONGOING;
    }

    /**
     * Finds the PlayerBehavior associated with the given unit.
     */
    private PlayerBehavior findPlayerBehavior(Unit unit) {
        for (PlayerBehavior behavior : battleManager.getPlayerBehaviors()) {
            if (behavior.belongsTo(unit)) {
                return behavior;
            }
        }
        return null;
    }

    private void endPlayerTurn() {
        if (!isPlayerTurn()) {
            return;
        }

        battleManager.endPlayerTurn();

        refreshEndTurnButton();
        refreshUndoButton();
    }

    private void refreshEndTurnButton() {
        boolean canEndTurn = isPlayerTurn()
                && battleManager.getBattleResult() == BattleState.ONGOING;

        endTurnButton.setDisable(!canEndTurn);
    }
}