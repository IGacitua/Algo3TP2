package integration;

import game.core.planning.AttackPlanner;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.cell.Building;
import game.map.cell.Cell;
import game.position.Position;
import game.position.PositionOutOfBoundsException;
import game.units.Unit;
import game.units.UnitFactory;
import game.units.behavior.enemy.EnemyBehavior;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EnemyBehaviorTest {

    private ElectricalNetwork network;
    private AttackPlanner planner;
    private EnemyBehavior enemyBehavior;
    private Unit firefly;

    @BeforeEach
    public void setUp() {
        this.network = new ElectricalNetwork(5);
        this.planner = new AttackPlanner();
        this.enemyBehavior = new EnemyBehavior();
        this.firefly = UnitFactory.createFireflyVek();
    }

    private Cell[][] createEmptyCells() {
        Cell[][] cells = new Cell[8][8];
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                cells[x][y] = new Cell(new Position(x, y));
            }
        }
        return cells;
    }

    @Test
    public void vekPrioritizesAttackingBuildingOverMech() throws PositionOutOfBoundsException {
    	// Arrange
        Cell[][] cells = createEmptyCells();
        Position buildingPos = new Position(5, 3);
        cells[5][3] = new Building(buildingPos, network);
        GameMap gameMap = new GameMap(cells);

        Position vekOrigin = new Position(3, 3);
        Position mechPos = new Position(3, 1);
        Unit combatMech = UnitFactory.createCombatMek();

        gameMap.tryPlaceUnit(firefly, vekOrigin);
        gameMap.tryPlaceUnit(combatMech, mechPos);

        int initialPower = network.getPower();

        // Act
        enemyBehavior.executePhase(firefly, vekOrigin, gameMap, planner);
        int plannedAttacksCount = planner.getPlannedAttacks().size();
        planner.resolveAll(gameMap);

        // Assert
        assertEquals(1, plannedAttacksCount, "The Vek should have announced an attack");
        assertTrue(gameMap.hasUnitAt(new Position(1, 3)), "The Vek should have moved to the cell with the lowest x in row 3");
        assertTrue(network.getPower() < initialPower, "The electrical network should have lost power from the attack on the building");
    }
    
    @Test
    public void vekAttacksMechWhenNoBuildingIsInRange() throws PositionOutOfBoundsException {
        // Arrange
        Cell[][] cells = createEmptyCells();
        Position buildingPos = new Position(7, 7);
        cells[7][7] = new Building(buildingPos, network);
        GameMap gameMap = new GameMap(cells);

        Position vekOrigin = new Position(1, 1);
        Position mechPos = new Position(5, 1);
        Unit combatMech = UnitFactory.createCombatMek();

        gameMap.tryPlaceUnit(firefly, vekOrigin);
        gameMap.tryPlaceUnit(combatMech, mechPos);

        int initialPower = network.getPower();

        // Act
        enemyBehavior.executePhase(firefly, vekOrigin, gameMap, planner);
        int plannedAttacksCount = planner.getPlannedAttacks().size();
        planner.resolveAll(gameMap);

        // Assert
        assertEquals(1, plannedAttacksCount, "The Vek should have announced an attack on the Mech");
        assertTrue(gameMap.hasUnitAt(new Position(0, 1)), "The Vek should have moved to (0, 1) to align with the Mech");
        assertEquals(initialPower, network.getPower(), "The building should not have taken damage");
        assertTrue(combatMech.isDamaged(), "The Mech should have taken damage from the Vek's attack");
    }
    
    @Test
    public void vekApproachesBuildingWhenNoTargetIsInRange() throws PositionOutOfBoundsException {
        // Arrange
        Cell[][] cells = createEmptyCells();
        Position buildingPos = new Position(7, 7);
        cells[7][7] = new Building(buildingPos, network);
        GameMap gameMap = new GameMap(cells);

        Position vekOrigin = new Position(0, 0);
        Position mechPos = new Position(6, 5);
        Unit combatMech = UnitFactory.createCombatMek();

        gameMap.tryPlaceUnit(firefly, vekOrigin);
        gameMap.tryPlaceUnit(combatMech, mechPos);

        int initialPower = network.getPower();

        // Act
        enemyBehavior.executePhase(firefly, vekOrigin, gameMap, planner);
        int plannedAttacksCount = planner.getPlannedAttacks().size();
        planner.resolveAll(gameMap);

        // Assert
        assertEquals(0, plannedAttacksCount, "The Vek should not have announced any attack");
        assertFalse(gameMap.hasUnitAt(vekOrigin), "The Vek should have moved from its initial position");
        assertTrue(gameMap.hasUnitAt(new Position(2, 0)), "The Vek should have approached the building toward (2, 0)");
        assertEquals(initialPower, network.getPower(), "The building should not have taken damage");
        assertFalse(combatMech.isDamaged(), "The Mech should not have taken damage");
    }
    
    @Test
    public void vekBreaksTiesByLowestRowThenLowestColumn() throws PositionOutOfBoundsException {
        // Arrange
        Cell[][] cells = createEmptyCells();
        Position northBuildingPos = new Position(5, 1);
        Position westBuildingPos = new Position(0, 5);
        cells[5][1] = new Building(northBuildingPos, network);
        cells[0][5] = new Building(westBuildingPos, network);
        GameMap gameMap = new GameMap(cells);

        Position vekOrigin = new Position(2, 2);
        gameMap.tryPlaceUnit(firefly, vekOrigin);

        int initialPower = network.getPower();

        // Act
        enemyBehavior.executePhase(firefly, vekOrigin, gameMap, planner);
        int plannedAttacksCount = planner.getPlannedAttacks().size();
        planner.resolveAll(gameMap);

        // Assert
        assertEquals(1, plannedAttacksCount, "The Vek should have announced an attack");
        assertTrue(gameMap.hasUnitAt(new Position(1, 1)), "The Vek should break ties by choosing the lowest row (y=1) and then the lowest column (x=1)");
        assertTrue(network.getPower() < initialPower, "The building should have taken damage");
    }
    
    @Test
    public void vekAttacksWithoutMovingWhenAlreadyInBestPosition() throws PositionOutOfBoundsException {
        // Arrange
        Cell[][] cells = createEmptyCells();
        Position buildingPos = new Position(4, 0);
        cells[4][0] = new Building(buildingPos, network);
        GameMap gameMap = new GameMap(cells);

        Position vekOrigin = new Position(0, 0);
        gameMap.tryPlaceUnit(firefly, vekOrigin);

        int initialPower = network.getPower();

        // Act
        enemyBehavior.executePhase(firefly, vekOrigin, gameMap, planner);
        int plannedAttacksCount = planner.getPlannedAttacks().size();
        planner.resolveAll(gameMap);

        // Assert
        assertEquals(1, plannedAttacksCount, "The Vek should have announced an attack without needing to move");
        assertTrue(gameMap.hasUnitAt(vekOrigin), "The Vek should remain at (0, 0)");
        assertTrue(network.getPower() < initialPower, "The building should have taken damage");
    }
}