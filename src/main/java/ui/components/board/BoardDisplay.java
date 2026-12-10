package ui.components.board;

import game.battle.planning.AttackPlanner;
import game.battle.planning.PlannedAttack;
import game.map.GameMap;
import game.map.cell.Cell;
import game.position.Position;
import game.utils.observer.Observer;
import javafx.scene.layout.Pane;
import ui.controls.PlayerActionController;

import java.util.Collection;
import java.util.List;

public class BoardDisplay extends Pane implements Observer<List<PlannedAttack>> {

    private final BoardCell[][] cells;
    private final int rows;
    private final int columns;
    private final AttackPlanner attackPlanner;
    private final GameMap map;

    public BoardDisplay(Cell[][] board, PlayerActionController controller, AttackPlanner attackPlanner, GameMap map) {
        this.rows = board.length;
        this.columns = rows == 0 ? 0 : board[0].length;
        this.cells = new BoardCell[rows][columns];
        this.attackPlanner = attackPlanner;
        this.map = map;

        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                BoardCell boardCell = new BoardCell(board[r][c], 1);

                boardCell.connectController(controller, new Position(r, c));

                cells[r][c] = boardCell;
                getChildren().add(boardCell);
            }
        }

        attackPlanner.addObserver(this);
        showThreatenedPositions(attackPlanner.getThreatenedPositions(map)); // initial sync
    }

    @Override
    public void notify(List<PlannedAttack> plannedAttacks) {
        showThreatenedPositions(attackPlanner.getThreatenedPositions(map));
    }

    @Override
    protected void layoutChildren() {
        if (rows == 0 || columns == 0)
            return;

        // Largest square that lets the whole matrix fit
        double size = Math.floor(Math.min(getWidth() / columns, getHeight() / rows));
        if (size <= 0)
            return;

        // Center the matrix inside the available space
        double offsetX = (getWidth() - size * columns) / 2;
        double offsetY = (getHeight() - size * rows) / 2;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                BoardCell cell = cells[r][c];
                cell.setCellSize(size);
                cell.resizeRelocate(offsetX + c * size, offsetY + r * size, size, size);
            }
        }
    }

    public void highlightPositions(Collection<Position> positions) {
        highlightPositions(positions, false);
    }

    public void highlightPositions(Collection<Position> positions, boolean attack) {
        for (BoardCell[] row : cells) {
            for (BoardCell cell : row) {
                boolean highlighted = positions.stream()
                        .anyMatch(cell::hasPosition);

                cell.setHighlighted(highlighted, attack);
            }
        }
    }

    public void showThreatenedPositions(Collection<Position> positions) {
        for (BoardCell[] row : cells) {
            for (BoardCell cell : row) {
                boolean threatened = positions.stream()
                        .anyMatch(cell::hasPosition);

                cell.setThreatened(threatened);
            }
        }
    }

    public void showEmergencePositions(Collection<Position> positions) {
        for (BoardCell[] row : cells) {
            for (BoardCell cell : row) {
                boolean emergence = positions
                        .stream()
                        .anyMatch(cell::hasPosition);

                cell.setEmergence(emergence);
            }
        }
    }
}