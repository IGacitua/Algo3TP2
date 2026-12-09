package integration;

import game.electricalNetwork.ElectricalNetwork;
import game.map.GameMap;
import game.map.cell.Building;
import game.map.creation.CellFactory;
import game.map.creation.MapImporter;
import game.map.exceptions.InvalidMapFileException;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.units.Unit;
import game.units.UnitFactory;
import game.units.actions.UnitAction;
import game.utils.FileHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class ArtilleryMapTest {

    private static final String TEST_MAP_PATH = "src/test/resources/testMap2.txt";

    private ElectricalNetwork electricalNetwork;
    private GameMap map;

    @BeforeEach
    public void setUp() throws InvalidMapFileException {
        electricalNetwork = new ElectricalNetwork(5);
        MapImporter importer = new MapImporter(FileHandler.getInstance(), new CellFactory(electricalNetwork), Mockito.mock(UnitFactory.class));
        map = importer.importMap(TEST_MAP_PATH);
    }

    @Test
    public void artilleryDamagesTargetUnitAndPushesAdjacentUnitIntoFreeTile() throws PositionOutOfBoundsException {
        // Arrange
        Position mechaPosition = new Position(2, 4);
        Position targetPosition = new Position(2, 2);
        Position eastUnitPosition = new Position(3, 2);
        Position eastExpectedPosition = new Position(4, 2);

        Unit mech = UnitFactory.createArtilleryMek();
        Unit targetVek = UnitFactory.createHopperVek();
        Unit eastVek = UnitFactory.createHopperVek();

        map.tryPlaceUnit(mech, mechaPosition);
        map.tryPlaceUnit(targetVek, targetPosition);
        map.tryPlaceUnit(eastVek, eastUnitPosition);

        UnitAction action = mech.getAttackAction(mechaPosition, targetPosition);

        // Act
        action.tryExecute(map);

        // Assert
        Assertions.assertTrue(targetVek.isDamaged(), "Expected target unit to take damage.");
        Assertions.assertTrue(map.hasUnitAt(targetPosition), "Expected target unit to stay in place.");
        Assertions.assertTrue(map.hasUnitAt(eastExpectedPosition), "Expected east unit to be pushed to (4, 2).");
        Assertions.assertFalse(map.hasUnitAt(eastUnitPosition), "Expected east unit to leave (3, 2).");
        Assertions.assertEquals(5, electricalNetwork.getPower(), "Expected building at (2, 0) on testMap2 to remain intact when no unit is pushed into it.");
    }

    @Test
    public void artilleryPushIntoIntactBuildingDamagesUnitDestroysBuildingAndReducesPower() throws PositionOutOfBoundsException {
        // Arrange
        Position mechaPosition = new Position(2, 4);
        Position targetPosition = new Position(2, 2);
        Position northUnitPosition = new Position(2, 1);
        Position northBuildingPosition = new Position(2, 0);

        Unit mecha = UnitFactory.createArtilleryMek();
        Unit targetVek = UnitFactory.createHopperVek();
        Unit northVek = UnitFactory.createHopperVek();

        map.tryPlaceUnit(mecha, mechaPosition);
        map.tryPlaceUnit(targetVek, targetPosition);
        map.tryPlaceUnit(northVek, northUnitPosition);

        UnitAction action = mecha.getAttackAction(mechaPosition, targetPosition);

        // Act
        action.tryExecute(map);

        // Assert
        Assertions.assertTrue(map.hasUnitAt(northUnitPosition), "Expected north unit to remain at (2, 1) after collision.");
        Assertions.assertFalse(map.hasUnitAt(northBuildingPosition), "Expected north unit not to enter intact building at (2, 0).");
        Assertions.assertTrue(northVek.isDamaged(), "Expected north unit to take collision damage.");
        Assertions.assertTrue(((Building) map.getCellAt(northBuildingPosition)).isDestroyed(), "Expected building at (2, 0) to be destroyed.");
        Assertions.assertEquals(4, electricalNetwork.getPower(), "Expected electrical network to drop from 5 to 4.");
    }
}