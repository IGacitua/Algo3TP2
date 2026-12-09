package integration;

import game.battle.BattleManager;
import game.battle.BattleState;
import game.battle.TurnManager;
import game.battle.TurnPhase;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.cell.Cell;
import game.position.Position;
import game.units.Team;
import game.units.Unit;
import game.units.UnitFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BattleManagerTest {

    private ElectricalNetwork electricalNetwork;
    private BattleManager battleManager;

    private Unit combatMech;
    private Unit cannonMech;
    private Unit artilleryMech;

    private void startTurn(BattleManager battleManager) {
        TurnManager turnManager = battleManager.getTurnManager();
        while (!turnManager.isWaitingForPlayer()) {
            turnManager.step();
        }
    }

    private void endPlayerTurn(BattleManager battleManager) {
        battleManager.endPlayerTurn();
        TurnManager turnManager = battleManager.getTurnManager();
        while (turnManager.getCurrentPhase() != TurnPhase.ENEMY) {
            turnManager.step();
        }
    }

    private void clearEnemies(GameMap map) {
        for (OccupiedCell cell : map.getOccupiedCells()) {
            Unit unit = cell.getUnit();
            if (unit.isInTeam(Team.Enemy)) {
                unit.kill();
                map.getCellAt(cell.getPosition()).popUnit();
            }
        }
    }

    @BeforeEach
    public void setUp() {
        Cell[][] cells = new Cell[8][8];
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                cells[x][y] = new Cell(new Position(x, y));
            }
        }

        GameMap gameMap = new GameMap(cells);
        this.electricalNetwork = new ElectricalNetwork(5);

        this.combatMech = UnitFactory.createCombatMek();
        this.cannonMech = UnitFactory.createCannonMek();
        this.artilleryMech = UnitFactory.createArtilleryMek();

        gameMap.tryPlaceUnit(this.combatMech, new Position(1, 1));
        gameMap.tryPlaceUnit(this.cannonMech, new Position(1, 3));
        gameMap.tryPlaceUnit(this.artilleryMech, new Position(1, 5));

        this.battleManager = new BattleManager(gameMap, this.electricalNetwork);
    }

    @Test
    public void completingFiveTurnsWithAliveMechsAndPowerRemainingResultsInVictory() {
        // Act
        for (int i = 1; i <= 5; i++) {
            assertEquals(BattleState.ONGOING, this.battleManager.getBattleResult(), "Expected battle to be ongoing at turn " + i);
            startTurn(this.battleManager);
            endPlayerTurn(this.battleManager);
            clearEnemies(this.battleManager.getBattleMap());
        }

        // Assert
        assertEquals(BattleState.VICTORY, this.battleManager.getBattleResult(), "Expected battle to be won after 5 turns with alive mechs and power remaining");
    }

    @Test
    public void electricalNetworkDepletionResultsInDefeat() {
        // Arrange & Act
        this.electricalNetwork.modifyPower(-5);

        // Assert
        assertEquals(0, this.electricalNetwork.getPower(), "Expected electrical network power to be 0 after depletion");
        assertEquals(BattleState.DEFEAT, this.battleManager.getBattleResult(), "Expected battle to be lost due to electrical network depletion");
    }

    @Test
    public void oneMechDestroyedResultsInOngoingBattle() {
        // Act
        this.combatMech.kill();

        // Assert
        assertEquals(BattleState.ONGOING, this.battleManager.getBattleResult(), "Expected battle to be ongoing with one mech destroyed");
    }

    @Test
    public void allMechsDestroyedResultsInDefeat() {
        // Act
        this.combatMech.kill();
        this.cannonMech.kill();
        this.artilleryMech.kill();

        // Assert
        assertEquals(BattleState.DEFEAT, this.battleManager.getBattleResult(), "Expected battle to be lost due to all mechs being destroyed");
    }
}
