package game.units;

import game.map.exceptions.InvalidMapFileException;
import game.units.behavior.enemy.EnemyBehavior;
import game.units.behavior.player.PlayerBehavior;
import game.units.movement.Flying;
import game.units.movement.Grounded;
import game.units.movement.Hover;
import game.units.weapons.Weapon;
import game.units.weapons.mekWeapons.Artillery;
import game.units.weapons.mekWeapons.Cannon;
import game.units.weapons.mekWeapons.Punch;
import game.units.weapons.vekWeapons.AcidShot;
import game.units.weapons.vekWeapons.Bite;
import game.units.weapons.vekWeapons.Sting;

public class UnitFactory {

    private final String MEK_COMBAT;
    private final String MEK_CANNON;
    private final String MEK_ARTILLERY;

    private final String VEK_HOPPER;
    private final String VEK_FIREFLY;
    private final String VEK_HORNET;

    public UnitFactory() {
        MEK_COMBAT = "M_COM";
        MEK_CANNON = "M_CAN";
        MEK_ARTILLERY = "M_ART";

        VEK_HOPPER = "V_HOP";
        VEK_FIREFLY = "V_FIR";
        VEK_HORNET = "V_HOR";
    }

    public static Unit createCombatMek() {
        Weapon weapon = new Punch();
        return new Unit("Com", Team.Player, weapon, 3, new Hover(3), new PlayerBehavior());
    }

    public static Unit createCannonMek() {
        Weapon weapon = new Cannon();
        return new Unit("Can", Team.Player, weapon, 3, new Hover(3), new PlayerBehavior());
    }

    public static Unit createArtilleryMek() {
        Weapon weapon = new Artillery();
        return new Unit("Art", Team.Player, weapon, 2, new Hover(3), new PlayerBehavior());
    }

    public static Unit createHopperVek() {
        Weapon weapon = new Bite();
        return new Unit("Hop", Team.Enemy, weapon, 2,
                new Grounded(3), new EnemyBehavior());
    }

    public static Unit createFireflyVek() {
        Weapon weapon = new AcidShot();
        return new Unit("Fly", Team.Enemy, weapon, 3, new Grounded(2), new EnemyBehavior());
    }

    public static Unit createHornetVek() {
        Weapon weapon = new Sting();
        return new Unit("Hor", Team.Enemy, weapon, 2,
                new Flying(4), new EnemyBehavior());
    }

    public Unit createUnit(String unitID) {
        Unit unit = null;

        if (unitID.equals(MEK_COMBAT)) {
            unit = createCombatMek();
        }
        if (unitID.equals(MEK_CANNON)) {
            unit = createCannonMek();
        }
        if (unitID.equals(MEK_ARTILLERY)) {
            unit = createArtilleryMek();
        }
        if (unitID.equals(VEK_HOPPER)) {
            unit = createHopperVek();
        }
        if (unitID.equals(VEK_FIREFLY)) {
            unit = createFireflyVek();
        }
        if (unitID.equals(VEK_HORNET)) {
            unit = createHornetVek();
        }

        if (unit == null) {
            throw new InvalidMapFileException("Invalid unit ID: " + unitID);
        }

        return unit;
    }
}
