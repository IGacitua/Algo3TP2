package game.units.behavior.enemy;

import game.map.cell.Cell;
import game.units.Team;

public class AttackPlayer extends AttackRule {
    @Override
    protected boolean isValidTarget(Cell cell) {
        return cell.hasUnit(u -> u.isInTeam(Team.Player)) && cell.canDamage();
    }
}