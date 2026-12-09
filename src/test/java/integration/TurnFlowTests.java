package integration;

import game.battle.TurnManager;
import game.battle.TurnPhase;
import game.battle.planning.AttackPlanner;
import game.battle.planning.EmergencePlanner;
import game.battle.planning.PlannedAttack;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.cell.Building;
import game.map.cell.Cell;
import game.map.exceptions.InvalidMapFileException;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.position.direction.South;
import game.units.Team;
import game.units.Unit;
import game.units.UnitFactory;
import game.units.behavior.enemy.EnemyBehavior;
import game.units.movement.Grounded;
import game.units.weapons.Weapon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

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

    // Runs the Vek phase and the Mek phase's units, stopping where the old startTurn()/executeEnemyPhase() did.
    private void startTurn() {
        while (!this.turnManager.isWaitingForPlayer()) {
            this.turnManager.step();
        }
    }

    // Ends the player phase and runs Resolution -> Emergence until the turn is over.
    private void endPlayerTurn() {
        this.turnManager.endPlayerTurn();
        while (this.turnManager.getCurrentPhase() != TurnPhase.ENEMY) {
            this.turnManager.step();
        }
    }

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
        this.emergencePlanner = Mockito.spy(new EmergencePlanner());
        Mockito.doNothing().when(this.emergencePlanner).planNextEmergence(Mockito.any());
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
        startTurn();

        // Assert
        assertEquals(2, this.attackPlanner.getPlannedAttacks().size(), "Both Vek units should have announced their attacks during the enemy phase.");
        Mockito.verifyNoInteractions(this.mockNetwork);
    }

    @Test
    public void announcedAttacksExecuteInAnnouncedOrderInResolutionPhase() throws PositionOutOfBoundsException {
        // Arrange
        Weapon firstWeapon = Mockito.mock(Weapon.class);
        Weapon secondWeapon = Mockito.mock(Weapon.class);

        startTurn();

        Unit mockVek1 = new Unit("T", Team.Enemy, firstWeapon, 3, new Grounded(3), new EnemyBehavior());
        Unit mockVek2 = new Unit("T", Team.Enemy, secondWeapon, 3, new Grounded(3), new EnemyBehavior());

        this.gameMap.tryPlaceUnit(mockVek1, VEK1_POS);
        this.gameMap.tryPlaceUnit(mockVek2, VEK2_POS);

        this.attackPlanner.announceAttack(new PlannedAttack(mockVek1, VEK1_POS, BUILDING_POS1));
        this.attackPlanner.announceAttack(new PlannedAttack(mockVek2, VEK2_POS, BUILDING_POS2));

        // Act
        endPlayerTurn();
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
        startTurn();
        Position vekOrigin = this.attackPlanner.getPlannedAttacks().get(0).getOrigin();
        this.gameMap.pushUnit(vekOrigin, new South());
        endPlayerTurn();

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
        startTurn();
        Position vekOrigin = this.attackPlanner.getPlannedAttacks().get(0).getOrigin();

        this.gameMap.tryPlaceUnit(this.vek2, new Position(3, vekOrigin.getY() + 1));
        this.gameMap.pushUnit(vekOrigin, new South());
        endPlayerTurn();

        // Assert
        assertEquals(2, this.vek2.getHealth(), "The second Vek should have taken damage from the shifted attack.");
        Mockito.verifyNoInteractions(this.mockNetwork);
    }

    @Test
    public void unitOnEmergenceCellBlocksEmergenceAndTakesDamage() throws PositionOutOfBoundsException {
        // Arrange
        startTurn();
        this.gameMap.tryPlaceUnit(this.vek1, VEK1_POS);
        this.emergencePlanner.announceEmergence(VEK1_POS, this.vek2);

        // Act
        endPlayerTurn();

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
        startTurn();

        // Assert 1

        assertEquals(TurnPhase.PLAYER, this.turnManager.getCurrentPhase(), "After starting the turn, it should be the player's phase.");
        assertEquals(1, this.attackPlanner.getPlannedAttacks().size(), "The Vek should have announced its attack during the enemy phase.");
        assertFalse(this.gameMap.hasUnitAt(VEK2_POS), "The emerging Vek should not have appeared yet, as it is still in the emergence phase.");
        Mockito.verifyNoInteractions(this.mockNetwork);

        // Act 2: Player ends turn
        endPlayerTurn();

        // Assert 2
        assertTrue(this.attackPlanner.getPlannedAttacks().isEmpty(), "All planned attacks should have been executed during the resolution phase.");
        assertTrue(this.gameMap.hasUnitAt(VEK2_POS), "The emerging Vek should have appeared on the map during the emergence phase.");
        assertEquals(2, this.turnManager.getTurnCount(), "Turn count should have incremented to 2 after the full turn.");
        assertEquals(TurnPhase.ENEMY, this.turnManager.getCurrentPhase(), "After the player ends their turn, it should be the enemy's phase again.");
    }
}
