package game.battle;

import game.battle.planning.AttackPlanner;
import game.battle.planning.EmergencePlanner;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.units.Team;
import game.units.Unit;
import game.utils.observer.Observable;

public class TurnManager extends Observable<Integer> {
    private static final int VEK_PHASE_INDEX = 0;
    private static final int MEK_PHASE_INDEX = 1;
    private static final int RESOLUTION_PHASE_INDEX = 2;
    private static final int EMERGENCE_PHASE_INDEX = 3;

    private final GameMap map;
    private final AttackPlanner attackPlanner;
    private final EmergencePlanner emergencePlanner;

    private TurnPhase currentPhase;
    private int turnCount;

    public TurnManager(GameMap map, AttackPlanner attackPlanner, EmergencePlanner emergencePlanner) {
        this.map = map;
        this.attackPlanner = attackPlanner;
        this.emergencePlanner = emergencePlanner;
        this.currentPhase = TurnPhase.ENEMY;
        this.turnCount = 1;
    }

    public String[] getPhaseNames() {
        return new String[]{
                "Vek Phase",
                "Mek Phase",
                "Resolution Phase",
                "Emergence Phase"
        };
    }

    public void startTurn() {
        if (this.currentPhase != TurnPhase.ENEMY) {
            return; // Only start a new turn if the previous turn has ended.
        }
        executeEnemyPhase();
    }

    /**
     * Manually ends the Player phase.
     * Runs Resolution -> Emergence after which the turn is over and the next one can be started.
     */
    public void endPlayerTurn() {
        if (this.currentPhase != TurnPhase.PLAYER) {
            return;
        }
        executeResolutionPhase();
    }

    // Vek phase -> Mek phase
    public void executeEnemyPhase() {
        this.currentPhase = TurnPhase.ENEMY;
        notifyObservers(VEK_PHASE_INDEX);
        executeTeamPhase(Team.Enemy);

        executePlayerPhase();
    }

    // Mek phase -> (waits for endPlayerTurn())
    public void executePlayerPhase() {
        this.currentPhase = TurnPhase.PLAYER;
        notifyObservers(MEK_PHASE_INDEX);
        executeTeamPhase(Team.Player);
        // Chain stops here on purpose.
    }

    // Resolution phase -> Emergence phase
    public void executeResolutionPhase() {
        this.currentPhase = TurnPhase.RESOLUTION;
        notifyObservers(RESOLUTION_PHASE_INDEX);
        attackPlanner.resolveAll(map);

        executeEmergencePhase();
    }

    // Emergence phase -> end of turn
    public void executeEmergencePhase() {
        this.currentPhase = TurnPhase.EMERGENCE;
        notifyObservers(EMERGENCE_PHASE_INDEX);
        emergencePlanner.resolveAll(map);

        endTurn();
    }

    private void endTurn() {
        this.turnCount++;
        this.currentPhase = TurnPhase.ENEMY; // Ready for startTurn()
    }

    public int getTurnCount() {
        return this.turnCount;
    }

    public TurnPhase getCurrentPhase() {
        return this.currentPhase;
    }

    private void executeTeamPhase(Team team) {
        for (OccupiedCell cell : map.getOccupiedCells()) {
            Unit unit = cell.getUnit();
            if (unit.isInTeam(team)) {
                unit.executeBehavior(cell.getPosition(), map, attackPlanner);
            }
        }
    }
}