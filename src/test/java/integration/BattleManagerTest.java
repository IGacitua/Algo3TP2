package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import game.core.BattleManager;
import game.core.BattleResult;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.cell.Cell;
import game.position.Position;
import game.units.Unit;
import game.units.UnitFactory;

public class BattleManagerTest {
    
    private GameMap gameMap;
    private ElectricalNetwork electricalNetwork;
    private BattleManager battleManager;
    
    private Unit combatMech;
    private Unit cannonMech;
    private Unit artilleryMech;

    @BeforeEach 
    public void setUp() {
        Cell[][] cells = new Cell[8][8];
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                cells[x][y] = new Cell(new Position(x, y));
            }
        }

        this.gameMap = new GameMap(cells);
        this.electricalNetwork = new ElectricalNetwork(5);

        this.combatMech = UnitFactory.createCombatMek();
        this.cannonMech = UnitFactory.createCannonMek();
        this.artilleryMech = UnitFactory.createArtilleryMek();

        this.gameMap.tryPlaceUnit(this.combatMech, new Position(1, 1));
        this.gameMap.tryPlaceUnit(this.cannonMech, new Position(1, 3));
        this.gameMap.tryPlaceUnit(this.artilleryMech, new Position(1, 5));

        this.battleManager = new BattleManager(this.gameMap, this.electricalNetwork);
    }

    @Test 
    public void completingFiveTurnsWithAliveMechsAndPowerRemainingResultsInVictory() {
        // Act
        for (int i = 1; i <= 5; i++) {
            assertEquals(BattleResult.ONGOING, this.battleManager.getBattleResult(), "Expected battle to be ongoing at turn " + i);
            this.battleManager.startTurn();
            this.battleManager.endPlayerTurn();
        }

        // Assert
        assertEquals(BattleResult.VICTORY, this.battleManager.getBattleResult(), "Expected battle to be won after 5 turns with alive mechs and power remaining");
    }

    @Test 
    public void electricalNetworkDepletionResultsInDefeat() {
        // Arrange & Act
        this.electricalNetwork.modifyPower(-5);

        // Assert
        assertEquals(0, this.electricalNetwork.getPower(), "Expected electrical network power to be 0 after depletion");
        assertEquals(BattleResult.DEFEAT, this.battleManager.getBattleResult(), "Expected battle to be lost due to electrical network depletion");
    }

    @Test 
    public void oneMechDestroyedResultsInOngoingBattle() {
        // Act
        this.combatMech.kill();

        // Assert
        assertEquals(BattleResult.ONGOING, this.battleManager.getBattleResult(), "Expected battle to be ongoing with one mech destroyed");
    }

    @Test 
    public void allMechsDestroyedResultsInDefeat() {
        // Act
        this.combatMech.kill();
        this.cannonMech.kill();
        this.artilleryMech.kill();

        // Assert
        assertEquals(BattleResult.DEFEAT, this.battleManager.getBattleResult(), "Expected battle to be lost due to all mechs being destroyed");
    }
}
