package integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InOrder;
import org.mockito.Mockito;

import game.core.TurnManager;
import game.core.TurnPhase;
import game.core.planning.AttackPlanner;
import game.core.planning.EmergencePlanner;
import game.core.planning.PlannedAttack;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.cell.Building;
import game.map.cell.Cell;
import game.map.creation.InvalidMapFileException;
import game.position.Position;
import game.position.PositionOutOfBoundsException;
import game.position.direction.South;
import game.units.Team;
import game.units.Unit;
import game.units.UnitFactory;
import game.units.behavior.enemy.EnemyBehavior;
import game.units.movement.Grounded;
import game.units.weapons.Weapon;

public class TurnFlowTests {
    private static final Position BUILDING_POS1 = new Position(3, 2);
    private static final Position BUILDING_POS2 = new Position(5, 2);
    private static final Position VEK1_POS = new Position(0, 2);
    private static final Position VEK2_POS = new Position(4, 2);

    private GameMap gameMap;
    private ElectricalNetwork mockNetwork;
    private AttackPlanner attackPlanner;
    private EmergencePlanner emergencePlanner;
    private TurnManager turnManager;

    private Unit vek1;
    private Unit vek2;
    
    @BeforeEach 
    public void setUp() throws InvalidMapFileException, PositionOutOfBoundsException {
        this.mockNetwork = Mockito.mock(ElectricalNetwork.class);

        Cell[][] cells = new Cell[8][8];
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                cells[x][y] = new Cell(new Position(x, y));
            }
        }
        cells[3][2] = new Building(BUILDING_POS1, this.mockNetwork);
        cells[5][2] = new Building(BUILDING_POS2, this.mockNetwork);

        this.gameMap = new GameMap(cells);
        this.attackPlanner = new AttackPlanner();
        this.emergencePlanner = new EmergencePlanner();
        this.turnManager = new TurnManager(this.gameMap, this.attackPlanner, this.emergencePlanner);

        this.vek1 = UnitFactory.createFireflyVek();
        this.vek2 = UnitFactory.createFireflyVek();
    }

    @Test 
    public void veksAnnounceAttackInVekPhaseWithoutExecutingThem() throws PositionOutOfBoundsException {
        // Arrange
        this.gameMap.tryPlaceUnit(vek1, VEK1_POS);
        this.gameMap.tryPlaceUnit(vek2, VEK2_POS);

        // Act
        this.turnManager.executeEnemyPhase();

        // Assert
        assertEquals(2, this.attackPlanner.getPlannedAttacks().size(), "Both Vek units should have announced their attacks during the enemy phase.");
        Mockito.verifyNoInteractions(this.mockNetwork);
    }

    @Test 
    public void announcedAttacksExecuteInAnnouncedOrderInResolutionPhase() throws PositionOutOfBoundsException {
        // Arrange
        Weapon firstWeapon = Mockito.mock(Weapon.class);
        Weapon secondWeapon = Mockito.mock(Weapon.class);

        Unit mockVek1 = new Unit(Team.Enemy, firstWeapon, 3, new Grounded(3), new EnemyBehavior());
        Unit mockVek2 = new Unit(Team.Enemy, secondWeapon, 3, new Grounded(3), new EnemyBehavior());

        this.gameMap.tryPlaceUnit(mockVek1, VEK1_POS);
        this.gameMap.tryPlaceUnit(mockVek2, VEK2_POS);

        this.attackPlanner.announceAttack(new PlannedAttack(mockVek1, VEK1_POS, BUILDING_POS1));
        this.attackPlanner.announceAttack(new PlannedAttack(mockVek2, VEK2_POS, BUILDING_POS2));
        
        // Act
        this.turnManager.executeResolutionPhase();
        InOrder inOrder = Mockito.inOrder(firstWeapon, secondWeapon);
        
        // Assert
        inOrder.verify(firstWeapon).attack(this.gameMap, VEK1_POS, BUILDING_POS1);
        inOrder.verify(secondWeapon).attack(this.gameMap, VEK2_POS, BUILDING_POS2);
        assertTrue(this.attackPlanner.getPlannedAttacks().isEmpty(), "All planned attacks should have been executed and cleared from the planner.");
    }

    @Test 
    public void pushedVekShiftsAnnouncedAttackToNewPosition() throws PositionOutOfBoundsException {
        // Arrange
        this.gameMap.tryPlaceUnit(this.vek1, VEK1_POS);

        // Act
        this.turnManager.executeEnemyPhase();
        Position vekOrigin = this.attackPlanner.getPlannedAttacks().get(0).getOrigin();
        this.gameMap.pushUnit(vekOrigin, new South());
        this.turnManager.executeResolutionPhase();
        
        Position expectedPos = new Position(vekOrigin.getX(), vekOrigin.getY() + 1);

        // Assert
        assertTrue(this.gameMap.hasUnitAt(expectedPos), "The Vek should have been pushed to the new position.");
        Mockito.verifyNoInteractions(this.mockNetwork);
    }

    @Test 
    public void pushedVekDamagesAnotherVekWhenShiftedAttackPointsAtIt() throws PositionOutOfBoundsException {
        // Arrange
        this.gameMap.tryPlaceUnit(this.vek1, VEK1_POS);
        
        // Act
        this.turnManager.executeEnemyPhase();
        Position vekOrigin = this.attackPlanner.getPlannedAttacks().get(0).getOrigin();
        
        this.gameMap.tryPlaceUnit(this.vek2, new Position(3, vekOrigin.getY() + 1));
        this.gameMap.pushUnit(vekOrigin, new South());
        this.turnManager.executeResolutionPhase();

        // Assert
        assertEquals(2, this.vek2.getHealth(), "The second Vek should have taken damage from the shifted attack.");
        Mockito.verifyNoInteractions(this.mockNetwork);
    }

    @Test 
    public void unitOnEmergenceCellBlocksEmergenceAndTakesDamage() throws PositionOutOfBoundsException {
        // Arrange
        this.gameMap.tryPlaceUnit(this.vek1, VEK1_POS);

        this.emergencePlanner.announceEmergence(VEK1_POS, this.vek2);

        // Act
        this.turnManager.executeEmergencePhase();

        // Assert
        assertTrue(this.gameMap.hasUnitAt(VEK1_POS), "The first Vek should still be on the emergence cell.");
        assertEquals(2, this.vek1.getHealth(), "The first Vek should have taken damage from the blocked emergence.");
        assertEquals(1, this.emergencePlanner.getPlannedEmergences().size(), "The second Vek's emergence should still be planned for the next turn.");
    }

    @Test 
    public void fullTurnFollowsExactPhaseSequenceAndIncrementsTurnCount() throws PositionOutOfBoundsException {
        // Arrange
        Unit emergingVek = UnitFactory.createFireflyVek();
    
        this.gameMap.tryPlaceUnit(this.vek1, VEK1_POS);
        this.emergencePlanner.announceEmergence(VEK2_POS, emergingVek);

        assertEquals(1, this.turnManager.getTurnCount(), "Turn count should be 1 at the start of the first turn.");
        assertEquals(TurnPhase.ENEMY, this.turnManager.getCurrentPhase(), "At the start of the turn, it should be the enemy's phase.");

        // Act 1: Turn start
        this.turnManager.startTurn();

        // Assert 1

        assertEquals(TurnPhase.PLAYER, this.turnManager.getCurrentPhase(), "After starting the turn, it should be the player's phase.");
        assertEquals(1, this.attackPlanner.getPlannedAttacks().size(), "The Vek should have announced its attack during the enemy phase.");
        assertTrue(!this.gameMap.hasUnitAt(VEK2_POS), "The emerging Vek should not have appeared yet, as it is still in the emergence phase.");
        Mockito.verifyNoInteractions(this.mockNetwork);

        // Act 2: Player ends turn
        this.turnManager.endPlayerTurn();

        // Assert 2
        assertTrue(this.attackPlanner.getPlannedAttacks().isEmpty(), "All planned attacks should have been executed during the resolution phase.");
        assertTrue(this.gameMap.hasUnitAt(VEK2_POS), "The emerging Vek should have appeared on the map during the emergence phase.");
        assertEquals(2, this.turnManager.getTurnCount(), "Turn count should have incremented to 2 after the full turn.");
        assertEquals(TurnPhase.ENEMY, this.turnManager.getCurrentPhase(), "After the player ends their turn, it should be the enemy's phase again.");
    }
}
