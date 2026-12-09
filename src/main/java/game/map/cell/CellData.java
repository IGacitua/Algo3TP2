package game.map.cell;

import game.units.Unit;

public class CellData {
    private final String colorHex;
    private final Unit containedUnit;

    public CellData(String colorHex, Unit containedUnit) {
        this.colorHex = colorHex;
        this.containedUnit = containedUnit;
    }

    public String getColorHex() {
        return colorHex;
    }

    public Unit getUnit() {
        return containedUnit;
    }
}
