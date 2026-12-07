package ui.components.board;

import game.map.cell.Cell;
import javafx.scene.layout.Pane;

public class BoardDisplay extends Pane {

    private final BoardCell[][] cells;
    private final int rows;
    private final int columns;

    /**
     * The matrix is indexed as cells[row][column].
     */
    public BoardDisplay(Cell[][] board) {
        this.rows = board.length;
        this.columns = rows == 0 ? 0 : board[0].length;
        this.cells = new BoardCell[rows][columns];

        // Let the parent shrink or stretch this pane freely
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                BoardCell boardCell = new BoardCell(board[r][c], 1);
                cells[r][c] = boardCell;
                getChildren().add(boardCell);
            }
        }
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
}