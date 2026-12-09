package game.battle;

import game.battle.planning.AttackPlanner;
import game.battle.planning.EmergencePlanner;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.units.Team;
import game.units.Unit;
import game.utils.observer.Observable;

import java.util.ArrayDeque;
import java.util.Deque;

public class TurnManager extends Observable<Integer> {
    private static final int VEK_PHASE_INDEX = 0;
    private static final int MEK_PHASE_INDEX = 1;
    private static final int RESOLUTION_PHASE_INDEX = 2;
    private static final int EMERGENCE_PHASE_INDEX = 3;

    private final GameMap map;
    private final AttackPlanner attackPlanner;
    private final EmergencePlanner emergencePlanner;

    // Units that still have to act in the current team phase.
    private final Deque<OccupiedCell> pendingUnits = new ArrayDeque<>();

    private TurnPhase currentPhase;
    private int turnCount;
    private boolean phaseStarted;      // the phase has been announced (and its queue loaded)
    private boolean waitingForPlayer;  // Mek phase finished, waiting for endPlayerTurn()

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

    public void step() {
        switch (currentPhase) {
            case ENEMY: {
                if (stepTeamPhase(VEK_PHASE_INDEX, Team.Enemy)) {
                    emergencePlanner.planNextEmergence(map);
                    moveTo(TurnPhase.PLAYER);
                }
                break;
            }
            case PLAYER: {
                if (waitingForPlayer) {
                    return;
                }
                if (stepTeamPhase(MEK_PHASE_INDEX, Team.Player)) {
                    waitingForPlayer = true; // Chain stops here on purpose.
                }
                break;
            }
            case RESOLUTION: {
                if (startPhase(RESOLUTION_PHASE_INDEX)) {
                    return;
                }
                attackPlanner.resolveAll(map);
                moveTo(TurnPhase.EMERGENCE);
                break;
            }
            case EMERGENCE: {
                if (startPhase(EMERGENCE_PHASE_INDEX)) {
                    return;
                }
                emergencePlanner.resolveAll(map);
                endTurn();
                break;
            }
        }
    }

    public void endPlayerTurn() {
        if (this.currentPhase != TurnPhase.PLAYER) {
            return;
        }
        pendingUnits.clear();
        waitingForPlayer = false;
        moveTo(TurnPhase.RESOLUTION);
    }

    public boolean isWaitingForPlayer() {
        return waitingForPlayer;
    }

    public int getTurnCount() {
        return this.turnCount;
    }

    public TurnPhase getCurrentPhase() {
        return this.currentPhase;
    }

    private boolean startPhase(int phaseIndex) {
        if (phaseStarted) {
            return false;
        }
        phaseStarted = true;
        notifyObservers(phaseIndex);
        return true;
    }

    private boolean stepTeamPhase(int phaseIndex, Team team) {
        if (startPhase(phaseIndex)) {
            pendingUnits.clear();
            pendingUnits.addAll(map.getOccupiedCells(u -> u.isInTeam(team)));
            return false;
        }

        OccupiedCell cell = pendingUnits.poll();
        if (cell == null) {
            return true;
        }

        // Skip units that died or moved away since the queue was built.
        Unit unit = cell.getUnit();
        if (map.hasUnitAt(cell.getPosition(), u -> u == unit)) {
            unit.executeBehavior(cell.getPosition(), map, attackPlanner);
        }
        return false;
    }

    private void moveTo(TurnPhase phase) {
        this.currentPhase = phase;
        this.phaseStarted = false;
    }

    private void endTurn() {
        this.turnCount++;
        moveTo(TurnPhase.ENEMY); // The next turn starts on the following step.
    }
}