package game.map;

import game.map.cell.Cell;
import game.map.exceptions.NoPathException;
import game.map.exceptions.PositionOutOfBoundsException;
import game.position.Position;
import game.position.direction.*;
import game.units.Unit;
import game.units.UnitData;
import game.utils.observer.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class GameMap implements Observer<UnitData> {

    private static final int COLISSION_DAMAGE = 1;
    private static final OrthogonalDirection[] DIRECTIONS = {new North(), new South(), new East(), new West()};

    private final CellGrid grid;

    public GameMap(Cell[][] cells) {
        this.grid = new CellGrid(cells);
    }

    // Cell Access

    // For ease of debugging.
    private static boolean isObstacle(Cell cell) {
        if (cell.isFull()) {
            return true;
        }

        if (cell.hasUnit()) {
            return true;
        }

        return cell.canDamage();
    }

    public Cell getCellAt(Position position) throws PositionOutOfBoundsException {
        return grid.getCell(position);
    }

    public void contaminateCell(Position position) throws PositionOutOfBoundsException {
        Cell cell = getCellAt(position);
        cell.contaminateUnit();
    }

    public Cell[][] getBoard() {
        return grid.getBoard();
    }

    // Units

    public boolean hasUnitAt(Position position) throws PositionOutOfBoundsException {
        return getCellAt(position).hasUnit();
    }

    public boolean hasUnitAt(Position position, Predicate<Unit> condition) {
        return getCellAt(position).hasUnit(condition);
    }

    public void attackCell(Position target, int damage) throws PositionOutOfBoundsException {
        getCellAt(target).tryDamage(damage);
    }

    public boolean tryPlaceUnit(Unit unit, Position position) throws PositionOutOfBoundsException {
        unit.addObserver(this);
        return getCellAt(position).tryPlaceUnit(unit, false);
    }

    public boolean moveUnit(Position origin, Position destination, double consumptionMultiplier) throws PositionOutOfBoundsException {
        Cell originCell = getCellAt(origin);
        Unit unit = originCell.peekUnit();
        if (unit == null) {
            return false;
        }

        List<Position> path;
        try {
            path = grid.getPath(
                    origin,
                    destination,
                    cell -> cell.canPlaceUnit(unit, false)
            );
        } catch (NoPathException e) {
            return false;
        }

        // Check the whole trip up front so a unit never stops halfway for lack of movement.
        double movementCost = path.size() * consumptionMultiplier;

        if (path.isEmpty()) {
            return false;
        }

        if (consumptionMultiplier > 0
                && !unit.canMove(false, movementCost)) {
            return false;
        }

        Cell current = originCell;
        for (Position step : path) {
            Cell next = getCellAt(step);
            if (!current.moveUnit(next, false, consumptionMultiplier)) {
                return false;
            }
            current = next;
        }
        return true;
    }

    public void pushUnit(Position unitPosition, OrthogonalDirection direction) throws PositionOutOfBoundsException {
        Cell fromCell = getCellAt(unitPosition);
        if (!fromCell.hasUnit()) {
            return;
        }

        Cell toCell = getCellAt(unitPosition.getAdjacent(direction));

        if (!fromCell.moveUnit(toCell, true, 0)) {
            fromCell.tryDamage(COLISSION_DAMAGE);
            toCell.tryDamage(COLISSION_DAMAGE);
        }
    }

    public void pushAllAdjacent(Position target) {
        for (OrthogonalDirection direction : DIRECTIONS) {
            pushUnitAway(target, direction);
        }
    }

    // Search

    private void pushUnitAway(Position target, OrthogonalDirection direction) {
        try {
            pushUnit(target.getAdjacent(direction), direction);
        } catch (PositionOutOfBoundsException e) {
            // Skip cells that are out of bounds.
        }
    }

    // For game UI later.
    public List<Position> getReachablePositions(Position unitPosition, double radius) throws PositionOutOfBoundsException {
        Unit unit = getCellAt(unitPosition).peekUnit();
        if (unit == null) {
            return new ArrayList<>();
        }
        return grid.getCellsInRadius(
                unitPosition,
                radius,
                cell -> cell.canPlaceUnit(unit, false)
        );
    }

    public Position findClosestVekTarget(Position origin) {
        return grid.getNearestCell(origin, cell -> cell.isVekTarget() && cell.canDamage());
    }

    public Position findFirstObstacle(Position origin, OrthogonalDirection direction) {
        // isFull() es necesario por celdas que 'bloquean' sin tener unidades.
        return grid.firstCellInLine(origin, direction, GameMap::isObstacle);
    }

    public Position findFirstObstacle(Position origin, OrthogonalDirection direction, Position ignoredPos) {
        // isFull() es necesario por celdas que 'bloquean' sin tener unidades.
        return grid.firstCellInLine(origin, direction,
                cell -> (ignoredPos == null || !cell.hasPosition(ignoredPos)) && isObstacle(cell));
    }

    public List<OccupiedCell> getOccupiedCells() {
        return grid.getOccupiedCells();
    }

    public List<OccupiedCell> getOccupiedCells(Predicate<Unit> condition) {
        return grid.getOccupiedCells(condition);
    }

    public List<Position> getAvailablePositions(Unit unit) {
        return grid.getPositions(
            cell -> !cell.hasUnit() && cell.canPlaceUnit(unit, false));
    }

    @Override
    public void notify(UnitData data) {
        if (data.isAlive()) {
            return;
        }

        List<OccupiedCell> cellWithUnit = getOccupiedCells(data::isSameUnit);

        if (cellWithUnit.isEmpty()) {
            return;
        }

        if (cellWithUnit.size() > 1) {
            throw new IllegalStateException("A unit should only occupy one cell at a time.");
        }

        Cell cell = getCellAt(cellWithUnit.get(0).getPosition());
        cell.popUnit();
    }
}