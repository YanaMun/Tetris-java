package tetris.model;

import java.util.Arrays;

/**
 * Модель игрового поля 10x20 и операций над зафиксированными блоками.
 */
public class Board {
    public static final int WIDTH = 10;
    public static final int HEIGHT = 20;

    private final int[][] cells = new int[HEIGHT][WIDTH];

    /**
     * Очищает поле перед новой игрой.
     */
    public void clear() {
        for (int[] row : cells) {
            Arrays.fill(row, 0);
        }
    }

    /**
     * Проверяет, может ли фигура находиться в указанной позиции.
     */
    public boolean canPlace(Piece piece) {
        for (Cell cell : piece.getCells()) {
            if (cell.col() < 0 || cell.col() >= WIDTH || cell.row() >= HEIGHT) {
                return false;
            }
            if (cell.row() >= 0 && cells[cell.row()][cell.col()] != 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Фиксирует активную фигуру на поле.
     */
    public void place(Piece piece) {
        for (Cell cell : piece.getCells()) {
            if (cell.row() >= 0 && cell.row() < HEIGHT && cell.col() >= 0 && cell.col() < WIDTH) {
                cells[cell.row()][cell.col()] = piece.getType().cellValue();
            }
        }
    }

    /**
     * Удаляет все заполненные линии и возвращает их количество.
     */
    public int clearCompletedLines() {
        int cleared = 0;
        for (int row = HEIGHT - 1; row >= 0; row--) {
            if (isFullRow(row)) {
                removeRow(row);
                cleared++;
                row++;
            }
        }
        return cleared;
    }

    /**
     * Возвращает копию поля для безопасной отрисовки.
     */
    public int[][] snapshot() {
        int[][] copy = new int[HEIGHT][WIDTH];
        for (int row = 0; row < HEIGHT; row++) {
            System.arraycopy(cells[row], 0, copy[row], 0, WIDTH);
        }
        return copy;
    }

    private boolean isFullRow(int row) {
        for (int col = 0; col < WIDTH; col++) {
            if (cells[row][col] == 0) {
                return false;
            }
        }
        return true;
    }

    private void removeRow(int removedRow) {
        for (int row = removedRow; row > 0; row--) {
            System.arraycopy(cells[row - 1], 0, cells[row], 0, WIDTH);
        }
        Arrays.fill(cells[0], 0);
    }
}
