package game.units.weapons.mekWeapons;

import game.map.GameMap;
import game.position.Position;
import game.position.direction.OrthogonalDirection;
import game.units.weapons.AdjacentWeapon;

public class Punch extends AdjacentWeapon {

    private static final int DAMAGE = 2;

    public Punch() {
        super(DAMAGE);
    }

    @Override
    protected void onHit(GameMap map, Position origin, Position target) {
        OrthogonalDirection pushDirection = origin.getDirectionTo(target);
        map.pushUnit(target, pushDirection);
    }
}
