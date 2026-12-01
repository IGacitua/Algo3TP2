package game.battle;

import game.battle.planning.AttackPlanner;
import game.battle.planning.EmergencePlanner;
import game.map.GameMap;
import game.map.OccupiedCell;
import game.map.exceptions.PositionOutOfBoundsException;
import game.units.Team;
import game.units.Unit;

public class TurnManager {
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

    public void startTurn() throws PositionOutOfBoundsException {
        if (this.currentPhase != TurnPhase.ENEMY) {
            return; // Only start a new turn if the previous turn has ended.
        }
        executeEnemyPhase();
        this.currentPhase = TurnPhase.PLAYER;
    }

    // Nota de Ezequiel: Podríamos hacerlo una cadena
    // executeResolutionPhase() -> executeEmergencePhase() -> etc
    // En lugar de todas las llamadas en endPlayerTurn()
    public void endPlayerTurn() throws PositionOutOfBoundsException {
        if (this.currentPhase != TurnPhase.PLAYER) {
            return;
        }
        this.currentPhase = TurnPhase.RESOLUTION;
        executeResolutionPhase();

        this.currentPhase = TurnPhase.EMERGENCE;
        executeEmergencePhase();

        this.turnCount++;
        this.currentPhase = TurnPhase.ENEMY;
    }

    public void executePlayerPhase() throws PositionOutOfBoundsException {
        executeTeamPhase(Team.Player);
    }

    public void executeEnemyPhase() throws PositionOutOfBoundsException {
        executeTeamPhase(Team.Enemy);
    }

    public void executeResolutionPhase() throws PositionOutOfBoundsException {
        attackPlanner.resolveAll(map);
    }

    public void executeEmergencePhase() throws PositionOutOfBoundsException {
        emergencePlanner.resolveAll(map);
    }

    public int getTurnCount() {
        return this.turnCount;
    }

    public TurnPhase getCurrentPhase() {
        return this.currentPhase;
    }

    private void executeTeamPhase(Team team) throws PositionOutOfBoundsException {
        for (OccupiedCell cell : map.getOccupiedCells()) {
            Unit unit = cell.getUnit();
            if (unit.isInTeam(team)) {
                unit.resetMovementDistance();
                unit.executePhase(cell.getPosition(), map, attackPlanner);
            }
        }
    }
}
