package integration;

import game.map.GameMap;
import game.map.cell.Cell;
import game.position.Position;
import game.units.Unit;
import game.units.UnitFactory;
import game.units.actions.UnitAction;
import game.units.weapons.vekWeapons.Bite;
import game.units.weapons.vekWeapons.Sting;
import game.battle.planning.AttackPlanner;
import game.electricalNetwork.ElectricalNetwork;
import game.map.cell.Building;
import game.units.behavior.enemy.EnemyBehavior;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VekMeleeWeaponsTest {

    private GameMap gameMap;

    @BeforeEach
    public void setUp() {
        gameMap = new GameMap(createEmptyCells());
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
    public void biteDealsTwoDamageWithoutPushingTarget() {
        // Arrange
        Unit hopper = UnitFactory.createHopperVek();
        Unit mech = UnitFactory.createCombatMek();

        Position origin = new Position(2, 2);
        Position target = new Position(2, 3);
        Position behindTarget = new Position(2, 4);

        assertTrue(gameMap.tryPlaceUnit(hopper, origin));
        assertTrue(gameMap.tryPlaceUnit(mech, target));

        UnitAction attack = hopper.getAttackAction(origin, target);

        // Act
        boolean hit = attack.tryExecute(gameMap);

        // Assert
        assertTrue(hit);
        assertEquals(1, mech.getHealth());
        assertTrue(mech.isAlive());
        assertTrue(gameMap.hasUnitAt(target));
        assertFalse(gameMap.hasUnitAt(behindTarget));
        assertFalse(mech.isContaminated());
    }

    @Test
    public void stingDealsOneDamageWithoutPushingTarget() {
        // Arrange
        Unit hornet = UnitFactory.createHornetVek();
        Unit mech = UnitFactory.createCombatMek();

        Position origin = new Position(2, 2);
        Position target = new Position(2, 3);
        Position behindTarget = new Position(2, 4);

        assertTrue(gameMap.tryPlaceUnit(hornet, origin));
        assertTrue(gameMap.tryPlaceUnit(mech, target));

        UnitAction attack = hornet.getAttackAction(origin, target);

        // Act
        boolean hit = attack.tryExecute(gameMap);

        // Assert
        assertTrue(hit);
        assertEquals(2, mech.getHealth());
        assertTrue(mech.isAlive());
        assertTrue(gameMap.hasUnitAt(target));
        assertFalse(gameMap.hasUnitAt(behindTarget));
        assertFalse(mech.isContaminated());
    }

    @Test
    public void biteRejectsDiagonalTarget() {
        // Arrange
        Bite bite = new Bite();
        Unit mech = UnitFactory.createCombatMek();

        Position origin = new Position(2, 2);
        Position target = new Position(3, 3);

        assertTrue(gameMap.tryPlaceUnit(mech, target));

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> bite.attack(gameMap, origin, target));

        assertEquals(3, mech.getHealth());
    }

    @Test
    public void stingRejectsDiagonalTarget() {
        // Arrange
        Sting sting = new Sting();
        Unit mech = UnitFactory.createCombatMek();

        Position origin = new Position(2, 2);
        Position target = new Position(3, 3);

        assertTrue(gameMap.tryPlaceUnit(mech, target));

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> sting.attack(gameMap, origin, target));

        assertEquals(3, mech.getHealth());
    }

    @Test
    public void biteRejectsDistantTarget() {
        // Arrange
        Bite bite = new Bite();
        Unit mech = UnitFactory.createCombatMek();

        Position origin = new Position(2, 2);
        Position target = new Position(2, 4);

        assertTrue(gameMap.tryPlaceUnit(mech, target));

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> bite.attack(gameMap, origin, target));

        assertEquals(3, mech.getHealth());
    }

    @Test
    public void stingRejectsDistantTarget() {
        // Arrange
        Sting sting = new Sting();
        Unit mech = UnitFactory.createCombatMek();

        Position origin = new Position(2, 2);
        Position target = new Position(2, 4);

        assertTrue(gameMap.tryPlaceUnit(mech, target));

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> sting.attack(gameMap, origin, target));

        assertEquals(3, mech.getHealth());
    }

    @Test
    public void biteTargetsOnlyOrthogonallyAdjacentPositions() {
        // Arrange
        Bite bite = new Bite();
        Position origin = new Position(3, 3);

        // Act
        List<Position> targets =
                bite.getTargetablePositions(gameMap, origin);

        // Assert
        assertEquals(4, targets.size());
        assertTrue(targets.contains(new Position(3, 2)));
        assertTrue(targets.contains(new Position(3, 4)));
        assertTrue(targets.contains(new Position(2, 3)));
        assertTrue(targets.contains(new Position(4, 3)));
    }

    @Test
    public void stingDoesNotTargetPositionsOutsideMap() {
        // Arrange
        Sting sting = new Sting();
        Position origin = new Position(0, 0);

        // Act
        List<Position> targets =
                sting.getTargetablePositions(gameMap, origin);

        // Assert
        assertEquals(2, targets.size());
        assertTrue(targets.contains(new Position(0, 1)));
        assertTrue(targets.contains(new Position(1, 0)));
    }

    @Test
    public void biteDestroysBuildingAndReducesNetworkPower() {
        // Arrange
        ElectricalNetwork network = new ElectricalNetwork(5);

        Position origin = new Position(2, 2);
        Position target = new Position(2, 3);

        Cell[][] cells = createEmptyCells();

        cells[2][3] = new Building(target, network);
        gameMap = new GameMap(cells);

        Unit hopper = UnitFactory.createHopperVek();

        assertTrue(gameMap.tryPlaceUnit(hopper, origin));

        UnitAction attack = hopper.getAttackAction(origin, target);

        // Act
        boolean hit = attack.tryExecute(gameMap);

        // Assert
        assertTrue(hit);
        assertEquals(4, network.getPower());
        assertFalse(gameMap.getCellAt(target).canDamage());
    }

    @Test
    public void stingDestroysBuildingAndReducesNetworkPower() {
        // Arrange
        ElectricalNetwork network = new ElectricalNetwork(5);

        Position origin = new Position(2, 2);
        Position target = new Position(2, 3);

        Cell[][] cells = createEmptyCells();

        cells[2][3] = new Building(target, network);
        gameMap = new GameMap(cells);

        Unit hornet = UnitFactory.createHornetVek();

        assertTrue(gameMap.tryPlaceUnit(hornet, origin));

        UnitAction attack = hornet.getAttackAction(origin, target);

        // Act
        boolean hit = attack.tryExecute(gameMap);

        // Assert
        assertTrue(hit);
        assertEquals(4, network.getPower());
        assertFalse(gameMap.getCellAt(target).canDamage());
    }

    @Test
    public void hopperAnnouncesAndResolvesBiteAttack() {
        // Arrange
        Unit hopper = UnitFactory.createHopperVek();
        Unit mech = UnitFactory.createCombatMek();

        EnemyBehavior behavior = new EnemyBehavior();
        AttackPlanner planner = new AttackPlanner();

        Position origin = new Position(1, 1);
        Position target = new Position(4, 1);

        assertTrue(gameMap.tryPlaceUnit(hopper, origin));
        assertTrue(gameMap.tryPlaceUnit(mech, target));

        // Act
        behavior.executePhase(hopper, origin, gameMap, planner);

        // Assert announcement
        assertEquals(1, planner.getPlannedAttacks().size());
        assertEquals(3, mech.getHealth());
        assertFalse(gameMap.hasUnitAt(origin));

        // Resolve attack
        planner.resolveAll(gameMap);

        // Assert resolution
        assertEquals(1, mech.getHealth());
        assertTrue(gameMap.hasUnitAt(target));
        assertTrue(planner.getPlannedAttacks().isEmpty());
    }

    @Test
    public void hornetAnnouncesAndResolvesStingAttack() {
        // Arrange
        Unit hornet = UnitFactory.createHornetVek();
        Unit mech = UnitFactory.createCombatMek();

        EnemyBehavior behavior = new EnemyBehavior();
        AttackPlanner planner = new AttackPlanner();

        Position origin = new Position(1, 1);
        Position target = new Position(4, 1);

        assertTrue(gameMap.tryPlaceUnit(hornet, origin));
        assertTrue(gameMap.tryPlaceUnit(mech, target));

        // Act
        behavior.executePhase(hornet, origin, gameMap, planner);

        // Assert announcement
        assertEquals(1, planner.getPlannedAttacks().size());
        assertEquals(3, mech.getHealth());
        assertFalse(gameMap.hasUnitAt(origin));

        // Resolve attack
        planner.resolveAll(gameMap);

        // Assert resolution
        assertEquals(2, mech.getHealth());
        assertTrue(gameMap.hasUnitAt(target));
        assertTrue(planner.getPlannedAttacks().isEmpty());
    }
}