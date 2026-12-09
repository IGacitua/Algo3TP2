package integration;

import game.battle.BattleManager;
import game.battle.BattleState;
import game.battle.TurnManager;
import game.battle.TurnPhase;
import game.battle.planning.AttackPlanner;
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
import game.units.Team;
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

    private Cell[][] createBaseGrid() {
        Cell[][] cells = new Cell[GRID_SIZE][GRID_SIZE];
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                cells[x][y] = new Cell(new Position(x, y));
            }
        }
        return cells;
    }

    private Cell[][] createMatchGrid(Position acidPos, Position buildingPos, Position waterPos, ElectricalNetwork network) {
        Cell[][] cells = createBaseGrid();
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

    private void clearEnemies(GameMap map) {
        for (OccupiedCell cell : map.getOccupiedCells()) {
            Unit unit = cell.getUnit();
            if (unit.isInTeam(Team.Enemy)) {
                unit.kill();
                map.getCellAt(cell.getPosition()).popUnit();
            }
        }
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



        Unit hornetVek = UnitFactory.createHornetVek();
        assertTrue(map.tryPlaceUnit(hornetVek, new Position(4, 4)));

        Unit emergingVek = UnitFactory.createFireflyVek();

        BattleManager battleManager = new BattleManager(map, network);
        TurnManager turnManager = battleManager.getTurnManager();
        EmergencePlanner emergencePlanner = battleManager.getEmergencePlanner();
        AttackPlanner attackPlanner = battleManager.getAttackPlanner();

        assertEquals(1, turnManager.getTurnCount());
        assertEquals(TurnPhase.ENEMY, turnManager.getCurrentPhase());
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        // --- TURNO 1 ---
        // Fase enemiga, contaminación por ácido y deshacer movimiento
        startTurn(battleManager);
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
        Unit fireFlyToBuilding = UnitFactory.createFireflyVek();
        Position fireFlyStart = new Position(2, 1);
        assertTrue(map.tryPlaceUnit(fireFlyToBuilding, fireFlyStart));

        int powerBeforeBuildingHit = network.getPower();
        UnitAction punchfireFlyIntoBuilding = combatMech.getAttackAction(combatMechStart, fireFlyStart);
        mechBehavior.executeAction(punchfireFlyIntoBuilding, map);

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
        if (map.hasUnitAt(hornetAfterEnemyPhase)) {
            map.getCellAt(hornetAfterEnemyPhase).popUnit();
        }
        assertTrue(map.tryPlaceUnit(hornetVek, hornetBeforeWaterPush));

        map.pushUnit(hornetBeforeWaterPush, new East());
        assertFalse(map.hasUnitAt(hornetBeforeWaterPush));
        assertTrue(map.hasUnitAt(waterPos));
        assertTrue(hornetVek.isAlive());

        // Bloqueo de emergencia y cierre de fase del jugador (Turno 1 -> Turno 2)
        Position emergencePos = emergencePlanner.getEmergencePositions().contains(new Position(6, 6))
            ? new Position(6, 7)
            : new Position(6, 6);
        emergencePlanner.announceEmergence(emergencePos, emergingVek);
        Unit blockerMech = UnitFactory.createCannonMek();
        assertTrue(map.tryPlaceUnit(blockerMech, emergencePos));
        int blockerHpBefore = blockerMech.getHealth();

        endPlayerTurn(battleManager);

        assertEquals(blockerHpBefore - 1, blockerMech.getHealth());
        assertFalse(emergencePlanner.getPlannedEmergences().isEmpty());
        assertEquals(2, turnManager.getTurnCount());
        assertEquals(TurnPhase.ENEMY, turnManager.getCurrentPhase());

        // --- TURNO 2 ---
        // Resolución de ataques planificados y emergencia exitosa
        map.getCellAt(emergencePos).popUnit();
        Position safeBlockerPos = !map.hasUnitAt(new Position(5, 5))
            ? new Position(5, 5)
            : new Position(7, 7);
        map.tryPlaceUnit(blockerMech, safeBlockerPos);

        Unit extraMech = UnitFactory.createCombatMek();
        map.tryPlaceUnit(extraMech, new Position(0, 7));

        startTurn(battleManager);
        assertEquals(TurnPhase.PLAYER, turnManager.getCurrentPhase());
        assertFalse(attackPlanner.getPlannedAttacks().isEmpty());

        endPlayerTurn(battleManager);
        assertTrue(attackPlanner.getPlannedAttacks().isEmpty());
        assertTrue(map.hasUnitAt(emergencePos));
        assertFalse(emergencePlanner.getEmergencePositions().contains(emergencePos));
        assertEquals(3, turnManager.getTurnCount());
        assertEquals(TurnPhase.ENEMY, turnManager.getCurrentPhase());

        // --- TURNOS 3, 4 Y 5 ---
        // Secuencia de turnos hasta victoria 
        // Se eliminan todas las unidades enemigas para asegurar la victoria del jugador.
        clearEnemies(map);

        for (int i = 3; i <= 5; i++) {
            assertEquals(BattleState.ONGOING, battleManager.getBattleResult());
            assertEquals(i, turnManager.getTurnCount());
            assertEquals(TurnPhase.ENEMY, turnManager.getCurrentPhase());

            startTurn(battleManager);
            assertEquals(TurnPhase.PLAYER, turnManager.getCurrentPhase());

            endPlayerTurn(battleManager);
            clearEnemies(map);
        }

        assertEquals(6, turnManager.getTurnCount());
        assertEquals(BattleState.VICTORY, battleManager.getBattleResult());
    }

    @Test
    public void fullMatchEndsInDefeatWhenElectricalNetworkReachesZero() throws PositionOutOfBoundsException {
        ElectricalNetwork network = new ElectricalNetwork(1);
        Position buildingPos = new Position(3, 2);
        Cell[][] cells = createBaseGrid();
        cells[buildingPos.getX()][buildingPos.getY()] = new Building(buildingPos, network);

        GameMap map = new GameMap(cells);
        Unit combatMech = UnitFactory.createCombatMek();
        Unit fireflyVek = UnitFactory.createFireflyVek();

        assertTrue(map.tryPlaceUnit(combatMech, new Position(0, 0)));
        assertTrue(map.tryPlaceUnit(fireflyVek, new Position(3, 1)));

        BattleManager battleManager = new BattleManager(map, network);
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        // Fase enemiga y ataque al edificio que reduce la red eléctrica a cero
        startTurn(battleManager);
        assertEquals(1, battleManager.getAttackPlanner().getPlannedAttacks().size());

        endPlayerTurn(battleManager);
        assertEquals(0, network.getPower());
        assertEquals(BattleState.DEFEAT, battleManager.getBattleResult());
    }

    @Test
    public void fullMatchEndsInDefeatWhenAllPlayerUnitsAreDestroyed() throws PositionOutOfBoundsException {
        ElectricalNetwork network = new ElectricalNetwork(INITIAL_POWER);
        GameMap map = new GameMap(createBaseGrid());

        Unit combatMech = UnitFactory.createCombatMek();
        Unit cannonMech = UnitFactory.createCannonMek();
        Unit artilleryMech = UnitFactory.createArtilleryMek();

        assertTrue(map.tryPlaceUnit(combatMech, new Position(0, 0)));
        assertTrue(map.tryPlaceUnit(cannonMech, new Position(1, 0)));
        assertTrue(map.tryPlaceUnit(artilleryMech, new Position(2, 0)));

        BattleManager battleManager = new BattleManager(map, network);
        startTurn(battleManager);

        // Destrucción de todas las unidades del jugador
        combatMech.kill();
        assertFalse(combatMech.isAlive());
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        cannonMech.kill();
        assertFalse(cannonMech.isAlive());
        assertEquals(BattleState.ONGOING, battleManager.getBattleResult());

        artilleryMech.kill();
        assertFalse(artilleryMech.isAlive());
        assertEquals(BattleState.DEFEAT, battleManager.getBattleResult());
    }
}