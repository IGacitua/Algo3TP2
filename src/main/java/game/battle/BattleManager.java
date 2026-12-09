package game.battle;

import java.util.ArrayList;
import java.util.List;

import game.battle.planning.AttackPlanner;
import game.battle.planning.EmergencePlanner;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.cell.Cell;
import game.map.creation.CellFactory;
import game.map.creation.MapImporter;
import game.map.exceptions.PositionOutOfBoundsException;
import game.units.Team;
import game.units.UnitFactory;
import game.units.behavior.player.PlayerBehavior;
import game.utils.FileHandler;

public class BattleManager {
    private final static String MAP_FILE_PATH = "src/main/resources/maps/defaultMap.txt"; 
    private final static int INITIAL_POWER = 5;
    private final static int MAX_TURNS = 5;

    private static final BattleManager instance = new BattleManager();

    private final GameMap battleMap;
    private final ElectricalNetwork electricalNetwork;
    private final AttackPlanner attackPlanner;
    private final EmergencePlanner emergencePlanner;
    private final TurnManager turnManager;
    private final List<PlayerBehavior> playerBehaviors;

    // Public constructor for testing purposes.
    public BattleManager(GameMap battleMap, ElectricalNetwork electricalNetwork) {
        this.battleMap = battleMap;
        this.electricalNetwork = electricalNetwork;
        this.attackPlanner = new AttackPlanner();
        this.emergencePlanner = new EmergencePlanner();
        this.turnManager = new TurnManager(this.battleMap, this.attackPlanner, this.emergencePlanner);
        this.playerBehaviors = new ArrayList<>();
    }

    // Private constructor for a real match.
    private BattleManager() {
        this.electricalNetwork = new ElectricalNetwork(INITIAL_POWER);
        CellFactory cellFactory = new CellFactory(this.electricalNetwork);
        UnitFactory unitFactory = new UnitFactory();
        MapImporter importer = new MapImporter(FileHandler.getInstance(), cellFactory, unitFactory);
        this.battleMap = importer.importMap(MAP_FILE_PATH);
        this.playerBehaviors = unitFactory.getPlayerBehaviors();
        this.attackPlanner = new AttackPlanner();
        this.emergencePlanner = new EmergencePlanner();
        this.turnManager = new TurnManager(this.battleMap, this.attackPlanner, this.emergencePlanner);
    }

    public static BattleManager getInstance() {
        return instance;
    }

    // Match flow 

    public void startTurn() throws PositionOutOfBoundsException {
        if (getBattleResult() != BattleState.ONGOING) {
            return;
        }
        this.turnManager.startTurn();
    }

    public void endPlayerTurn() throws PositionOutOfBoundsException {
        if (getBattleResult() != BattleState.ONGOING) {
            return;
        }
        this.turnManager.endPlayerTurn();
    }

    // Victory/defeat conditions

    public BattleState getBattleResult() {
        if (this.electricalNetwork.getPower() <= 0) {
            return BattleState.DEFEAT;
        }
        if (!hasAliveMechs()) {
            return BattleState.DEFEAT;
        }
        if (this.turnManager.getTurnCount() > MAX_TURNS) {
            return BattleState.VICTORY;
        }
        return BattleState.ONGOING;
    }

    private boolean hasAliveMechs() {
        for (OccupiedCell cell : this.battleMap.getOccupiedCells()) {
            if (cell.getUnit().isInTeam(Team.Player) && cell.getUnit().isAlive()) {
                return true;
            }
        }
        return false;
    }

    // Getters for the UI or other components to access the game state

    public GameMap getBattleMap() {
        return this.battleMap;
    }

    public ElectricalNetwork getElectricalNetwork() {
        return this.electricalNetwork;
    }

    public TurnManager getTurnManager() {
        return this.turnManager;
    }

    public AttackPlanner getAttackPlanner() {
        return this.attackPlanner;
    }

    public EmergencePlanner getEmergencePlanner() {
        return this.emergencePlanner;
    }

    public Cell[][] getBoard() {
        return this.battleMap.getBoard();
    }

    public List<PlayerBehavior> getPlayerBehaviors() {
        return this.playerBehaviors;
    }

    public int getMaxTurns() {
        return MAX_TURNS;
    }
}
