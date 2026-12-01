package game.core;

import game.core.planning.AttackPlanner;
import game.core.planning.EmergencePlanner;
import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.creation.CellFactory;
import game.map.creation.MapImporter;
import game.position.PositionOutOfBoundsException;
import game.units.Team;
import game.units.UnitFactory;
import game.utils.FileHandler;

public class BattleManager {
    private final static String MAP_FILE_PATH = "src/main/resources/maps/defaultMap.txt"; // TODO: File does NOT exist.
    private final static int INITIAL_POWER = 5;
    private final static int MAX_TURNS = 5;
    
    private static BattleManager instance;

    private GameMap battleMap;
    private ElectricalNetwork electricalNetwork;
    private AttackPlanner attackPlanner;
    private EmergencePlanner emergencePlanner;
    private TurnManager turnManager;

    // Public constructor for testing purposes.
    public BattleManager(GameMap battleMap, ElectricalNetwork electricalNetwork) {
        this.battleMap = battleMap;
        this.electricalNetwork = electricalNetwork;
        this.attackPlanner = new AttackPlanner();
        this.emergencePlanner = new EmergencePlanner();
        this.turnManager = new TurnManager(this.battleMap, this.attackPlanner, this.emergencePlanner);
    }

    // Private constructor for a real match.
    private BattleManager() {
        this.electricalNetwork = new ElectricalNetwork(INITIAL_POWER);
        CellFactory cellFactory = new CellFactory(this.electricalNetwork);
        MapImporter importer = new MapImporter(FileHandler.getInstance(), cellFactory, new UnitFactory());
        this.battleMap = importer.importMap(MAP_FILE_PATH);
        this.attackPlanner = new AttackPlanner();
        this.emergencePlanner = new EmergencePlanner();
        this.turnManager = new TurnManager(this.battleMap, this.attackPlanner, this.emergencePlanner);
    }

    public static BattleManager getInstance() {
        if (instance == null) {
            instance = new BattleManager();
        }
        return instance;
    }

    // Match flow 

    public void startTurn() throws PositionOutOfBoundsException {
        if (getBattleResult() != BattleResult.ONGOING) {
            return;
        }
        this.turnManager.startTurn();
    }
    
    public void endPlayerTurn() throws PositionOutOfBoundsException {
        if (getBattleResult() != BattleResult.ONGOING) {
            return;
        }
        this.turnManager.endPlayerTurn();
    }

    // Victory/defeat conditions

    public BattleResult getBattleResult() {
        if (this.electricalNetwork.getPower() <= 0) {
            return BattleResult.DEFEAT;
        }
        if (!hasAliveMechs()) {
            return BattleResult.DEFEAT;
        }
        if (this.turnManager.getTurnCount() > MAX_TURNS) {
            return BattleResult.VICTORY;
        }
        return BattleResult.ONGOING;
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
}
