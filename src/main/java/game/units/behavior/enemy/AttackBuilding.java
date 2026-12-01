package game.units.behavior.enemy;

import game.map.cell.Cell;

public class AttackBuilding extends AttackRule {
    @Override
    protected boolean isValidTarget(Cell cell) {
        return cell.isVekTarget() && cell.canDamage();
    }
}