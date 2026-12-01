package game.map.creation;

import game.map.GameMap;
import game.map.cell.Cell;
import game.map.exceptions.InvalidMapFileException;
import game.map.exceptions.NoMapFileException;
import game.position.Position;
import game.units.Unit;
import game.units.UnitFactory;
import game.utils.FileHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MapImporter {
    private static final String SECTION_DELIMITER = "#"; // Wraps the start and end of the map cells section.
    private static final Pattern UNIT_LINE = Pattern.compile("^(\\d+)\\s*,\\s*(\\d+)\\s*-\\s*(\\S+)$"); // X, Y - ID

    private final FileHandler fileHandler;
    private final CellFactory cellFactory;
    private final UnitFactory unitFactory;

    public MapImporter(FileHandler fileHandler, CellFactory cellFactory, UnitFactory unitFactory) {
        this.fileHandler = fileHandler;
        this.cellFactory = cellFactory;
        this.unitFactory = unitFactory;
    }

    public GameMap importMap(String filePath) throws NoMapFileException, InvalidMapFileException {
        try {
            String mapData = fileHandler.readFile(filePath);
            return parseData(mapData);
        } catch (IOException e) {
            throw new NoMapFileException(filePath);
        }
    }

    private GameMap parseData(String mapData) throws InvalidMapFileException {
        List<String> lines = new ArrayList<>();
        for (String line : mapData.split("\\R")) { // \\R matches any line break.
            if (!line.isBlank()) { // Ignore blank lines.
                lines.add(line.trim());
            }
        }

        if (lines.isEmpty() || !lines.get(0).equals(SECTION_DELIMITER)) {
            throw new InvalidMapFileException("Map file must start with '#'.");
        }

        int closingIndex = lines.indexOf(SECTION_DELIMITER) == 0
                ? lines.subList(1, lines.size()).indexOf(SECTION_DELIMITER) + 1
                : -1;

        if (closingIndex <= 0) {
            throw new InvalidMapFileException("Map cells section is not closed with '#'.");
        }

        List<String> cellRows = lines.subList(1, closingIndex);
        List<String> unitLines = lines.subList(closingIndex + 1, lines.size());

        if (cellRows.isEmpty()) {
            throw new InvalidMapFileException("Map file contains no cells.");
        }

        GameMap gameMap = new GameMap(parseCells(cellRows));
        placeUnits(gameMap, unitLines);
        return gameMap;
    }

    private Cell[][] parseCells(List<String> rows) throws InvalidMapFileException {
        int height = rows.size();
        int width = getColumnCount(rows);

        Cell[][] map = new Cell[width][height]; // Indexed [x][y]

        for (int y = 0; y < height; y++) {
            String[] cellIDs = rows.get(y).split("\\s+"); // Any amount of spaces
            for (int x = 0; x < width; x++) {
                map[x][y] = cellFactory.createFromId(cellIDs[x], new Position(x, y));
            }
        }

        return map;
    }

    private int getColumnCount(List<String> rows) throws InvalidMapFileException {
        int expectedColumnCount = rows.get(0).split("\\s+").length;
        for (String row : rows) {
            if (row.split("\\s+").length != expectedColumnCount) {
                throw new InvalidMapFileException("Inconsistent number of columns in the map file.");
            }
        }
        return expectedColumnCount;
    }

    private void placeUnits(GameMap gameMap, Iterable<String> unitLines) throws InvalidMapFileException {
        for (String line : unitLines) {
            Matcher matcher = UNIT_LINE.matcher(line);
            if (!matcher.matches()) {
                throw new InvalidMapFileException("Invalid unit spawn line: '" + line + "'.");
            }

            int x = Integer.parseInt(matcher.group(1));
            int y = Integer.parseInt(matcher.group(2));
            String unitID = matcher.group(3);

            Unit unit = unitFactory.createUnit(unitID);
            if (!gameMap.tryPlaceUnit(unit, new Position(x, y))) {
                throw new InvalidMapFileException("Could not place unit '" + unitID + "' at " + x + "," + y + ".");
            }
        }
    }
}