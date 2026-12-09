package game.map.cell;

import game.electricalNetwork.ElectricalNetwork;
import game.position.Position;
import game.units.Unit;

public class Building extends Cell {

    public static final int DAMAGE_POWER_MODIFICATION = -1;

    private final ElectricalNetwork network;
    protected boolean isDestroyed;

    public Building(Position position, ElectricalNetwork network) {
        super(position);

        this.network = network;
        this.isDestroyed = false;
    }

    @Override
    public String toString() {
        return "Building " + position.toString();
    }

    @Override
    public String cellTypeId() {
        return "B";
    }

    @Override
    public boolean canDamage() {
        return super.canDamage() || !isDestroyed;
    }

    @Override
    protected void onDamaged(int damage) {
        super.onDamaged(damage);
        destroyBuilding();
    }

    protected void destroyBuilding() {
        if (isDestroyed) {
            return;
        }

        isDestroyed = true;
        network.modifyPower(DAMAGE_POWER_MODIFICATION);
        notifyObservers(buildData(peekUnit()));
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    @Override
    protected void onUnitPlaced(Unit unit, boolean pushed) {
        destroyBuilding();
    }

    @Override
    public boolean isVekTarget() {
        return !isDestroyed;
    }

    @Override
    public boolean canPlaceUnit(Unit unit, boolean pushed) {
        if (!isDestroyed) {
            return false;
        }

        return super.canPlaceUnit(unit, pushed);
    }

    @Override
    public String getColorHex() {
        if (isDestroyed) {
            return super.getColorHex(); // Default ground
        }
        return "#403E3C"; // Dark gray
    }
}
