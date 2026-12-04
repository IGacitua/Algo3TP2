package integration;

import game.battle.BattleManager;
import game.battle.BattleState;
import game.battle.TurnManager;
import game.battle.TurnPhase;
import game.battle.planning.EmergencePlanner;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.cell.Acid;
import game.map.cell.Building;
import game.map.cell.Cell;
import game.map.cell.Water;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.position.direction.East;
import game.units.Unit;
import game.units.UnitFactory;
import game.units.actions.UnitAction;
import game.units.behavior.player.PlayerBehavior;
import game.units.behavior.player.TurnUndoTracker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FullGameIntegrationTest {

    private static final int GRID_SIZE = 8;
    private static final int INITIAL_POWER = 5;

    private Cell[][] createBaseGrid(int width, int height) {
        Cell[][] cells = new Cell[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                cells[x][y] = new Cell(new Position(x, y));
            }
        }
        return cells;
    }

    private Cell[][] createMatchGrid(Position acidPos, Position buildingPos, Position waterPos, ElectricalNetwork network) {
        Cell[][] cells = createBaseGrid(GRID_SIZE, GRID_SIZE);
        cells[acidPos.getX()][acidPos.getY()] = new Acid(acidPos);
        cells[buildingPos.getX()][buildingPos.getY()] = new Building(buildingPos, network);
        cells[waterPos.getX()][waterPos.getY()] = new Water(waterPos);
        return cells;
    }

    private Position findUnitPosition(GameMap map, Unit targetUnit) {
        return map.getOccupiedCells().stream()
                .filter(occupied -> occupied.getUnit() == targetUnit)
                .map(OccupiedCell::getPosition)
                .findFirst()
                .orElse(null);
    }

    @Test
    public void fullMatchCoversActionsCollisionsTerrainAndEmergences() throws PositionOutOfBoundsException {
        ElectricalNetwork network = new ElectricalNetwork(INITIAL_POWER);
        Position acidPos = new Position(1, 0);
        Position buildingPos = new Position(3, 1);
        Position waterPos = new Position(6, 4);

        GameMap map = new GameMap(createMatchGrid(acidPos, buildingPos, waterPos, network));
        PlayerBehavior mechBehavior = new PlayerBehavior(new TurnUndoTracker());

        Unit combatMech = UnitFactory.createCombatMek();
        Position combatMechStart = new Position(1, 1);
        assertTrue(map.tryPlaceUnit(combatMech, combatMechStart));

        Unit hopperToBuilding = UnitFactory.createHopperVek();
        Position hopperStart = new Position(2, 1);
        assertTrue(map.tryPlaceUnit(hopperToBuilding, hopperStart));

        Unit hornetVek = UnitFactory.createHornetVek();
        assertTrue(map.tryPlaceUnit(hornetVek, new Position(4, 4)));

        Position emergencePos = new Position(6, 6);
        Unit emergingVek = UnitFactory.createFireflyVek();

        BattleManager battleManager = new BattleManager(map, network);
        TurnManager turnManager = battleManager.getTurnManager();
        EmergencePlanner emergencePlanner = battleManager.getEmergencePlanner();

        assertEquals(1, turnManager.getTurnCount());
        assertEquals(TurnPhase.ENEMY, turnManager.getCurrentPhase());
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        // Fase enemiga, contaminación por ácido y deshacer movimiento
        battleManager.startTurn();
        assertEquals(TurnPhase.PLAYER, turnManager.getCurrentPhase());
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        Position hornetAfterEnemyPhase = findUnitPosition(map, hornetVek);
        assertNotNull(hornetAfterEnemyPhase);
        assertTrue(hornetVek.isAlive());

        UnitAction moveToAcid = combatMech.getMovementAction(combatMechStart, acidPos);
        mechBehavior.executeAction(moveToAcid, map);
        assertTrue(map.hasUnitAt(acidPos));
        assertFalse(map.hasUnitAt(combatMechStart));
        assertTrue(combatMech.isContaminated());

        mechBehavior.undoMovement(map);
        assertTrue(map.hasUnitAt(combatMechStart));
        assertFalse(map.hasUnitAt(acidPos));
        assertFalse(combatMech.isContaminated());

        // Ataque con empuje hacia edificio y colisión de empuje entre unidades
        int powerBeforeBuildingHit = network.getPower();
        UnitAction punchHopperIntoBuilding = combatMech.getAttackAction(combatMechStart, hopperStart);
        mechBehavior.executeAction(punchHopperIntoBuilding, map);

        assertEquals(powerBeforeBuildingHit - 1, network.getPower());
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        // Se ubican recién en fase PLAYER para evitar que la fase enemiga previa los desplace.
        Unit pushedHopper = UnitFactory.createHopperVek();
        Unit blockingHopper = UnitFactory.createHopperVek();
        Position pushedHopperPos = new Position(0, 3);
        Position blockingHopperPos = new Position(1, 3);
        assertTrue(map.tryPlaceUnit(pushedHopper, pushedHopperPos));
        assertTrue(map.tryPlaceUnit(blockingHopper, blockingHopperPos));

        int pushedHpBefore = pushedHopper.getHealth();
        int blockerVekHpBefore = blockingHopper.getHealth();
        map.pushUnit(pushedHopperPos, new East());

        assertTrue(map.hasUnitAt(pushedHopperPos));
        assertTrue(map.hasUnitAt(blockingHopperPos));
        assertEquals(pushedHpBefore - 1, pushedHopper.getHealth());
        assertEquals(blockerVekHpBefore - 1, blockingHopper.getHealth());

        // Empuje de unidad voladora sobre agua
        Position hornetBeforeWaterPush = new Position(5, 4);
        if (hornetAfterEnemyPhase != null && map.hasUnitAt(hornetAfterEnemyPhase)) {
            map.getCellAt(hornetAfterEnemyPhase).popUnit();
        }
        assertTrue(map.tryPlaceUnit(hornetVek, hornetBeforeWaterPush));

        map.pushUnit(hornetBeforeWaterPush, new East());
        assertFalse(map.hasUnitAt(hornetBeforeWaterPush));
        assertTrue(map.hasUnitAt(waterPos));
        assertTrue(hornetVek.isAlive());

        // Bloqueo de emergencia y cierre de fase del jugador
        emergencePlanner.announceEmergence(emergencePos, emergingVek);
        Unit blockerMech = UnitFactory.createCannonMek();
        assertTrue(map.tryPlaceUnit(blockerMech, emergencePos));
        int blockerHpBefore = blockerMech.getHealth();

        battleManager.endPlayerTurn();

        assertEquals(blockerHpBefore - 1, blockerMech.getHealth());
        assertFalse(emergencePlanner.getPlannedEmergences().isEmpty());
        assertEquals(2, turnManager.getTurnCount());
        assertEquals(TurnPhase.ENEMY, turnManager.getCurrentPhase());
    }
}