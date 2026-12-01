package integration;

import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.cell.*;
import game.map.creation.CellFactory;
import game.map.creation.MapImporter;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.UnitFactory;
import game.utils.FileHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class MapLoadingTest {

    private final ElectricalNetwork mockNetwork = Mockito.mock(ElectricalNetwork.class);

    @Test
    public void testMapZeroLoadsCorrectly() {
        GameMap map = testMapLoadsCorrectly("src/test/resources/testMap0.txt", buildExpectedMapZero());

        assertUnitAt(map, 1, 3); // M_COM
        assertUnitAt(map, 1, 4); // M_CAN
        assertUnitAt(map, 2, 3); // M_ART
        assertUnitAt(map, 2, 4); // V_HOP
        assertUnitAt(map, 3, 3); // V_FIR
        assertUnitAt(map, 3, 4); // V_HOR

        assertNoUnitAt(map, 1, 1);
        assertNoUnitAt(map, 4, 3);
        assertNoUnitAt(map, 6, 6);
    }

    @Test
    public void testMapOneLoadsCorrectly() {
        testMapLoadsCorrectly("src/test/resources/testMap1.txt", buildExpectedMapOne());
    }

    private Cell[][] buildExpectedMapZero() {
        Cell[][] expected = new Cell[8][8];
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                if (x == 0 || y == 0 || x == 7 || y == 7) {
                    expected[y][x] = new Mountain(null);
                } else if (y == 1 || y == 2) {
                    expected[y][x] = new Water(null);
                } else if (y == 3 || y == 4) {
                    expected[y][x] = new Cell(null);
                } else if (x == 1 || x == 2) {
                    expected[y][x] = new Acid(null);
                } else if (x == 3 || x == 4) {
                    expected[y][x] = new Cell(null);
                } else {
                    expected[y][x] = new Building(null, mockNetwork);
                }
            }
        }
        return expected;
    }

    private Cell[][] buildExpectedMapOne() {
        return new Cell[][]{
                {new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null)},
                {new Cell(null), new Cell(null), new Cell(null), new Mountain(null), new Cell(null), new Cell(null), new Cell(null)},
                {new Cell(null), new Cell(null), new Mountain(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null)},
                {new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Mountain(null), new Cell(null)},
                {new Cell(null), new Mountain(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null)},
                {new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Mountain(null), new Cell(null), new Cell(null)},
                {new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null), new Cell(null)}
        };
    }

    private GameMap testMapLoadsCorrectly(String mapPath, Cell[][] expected) {
        FileHandler fileHandler = FileHandler.getInstance();
        CellFactory cellFactory = new CellFactory(mockNetwork);
        UnitFactory unitFactory = new UnitFactory();
        MapImporter mapImporter = new MapImporter(fileHandler, cellFactory, unitFactory);

        GameMap map = mapImporter.importMap(mapPath);

        for (int y = 0; y < expected.length; y++) {
            for (int x = 0; x < expected[y].length; x++) {
                try {
                    Cell actual = map.getCellAt(new Position(x, y));
                    Assertions.assertEquals(expected[y][x].cellTypeId(), actual.cellTypeId(), "Unexpected cell type at " + x + ", " + y + ".");
                } catch (PositionOutOfBoundsException e) {
                    Assertions.fail("Position out of bounds at " + x + ", " + y + ": " + e.getMessage());
                }
            }
        }
        return map;
    }

    private void assertUnitAt(GameMap map, int x, int y) {
        Assertions.assertTrue(map.hasUnitAt(new Position(x, y)), "Expected a unit at " + x + ", " + y + ".");
    }

    private void assertNoUnitAt(GameMap map, int x, int y) {
        Assertions.assertFalse(map.hasUnitAt(new Position(x, y)), "Expected no unit at " + x + ", " + y + ".");
    }
}