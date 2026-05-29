package tetris.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Активная фигура с позицией на поле и индексом поворота.
 */
public class Piece {
    private final TetrominoType type;
    private final int rotation;
    private final int row;
    private final int col;

    public Piece(TetrominoType type, int rotation, int row, int col) {
        this.type = type;
        this.rotation = rotation;
        this.row = row;
        this.col = col;
    }

    public TetrominoType getType() {
        return type;
    }

    public int getRotation() {
        return rotation;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /**
     * Возвращает абсолютные клетки фигуры на игровом поле.
     */
    public List<Cell> getCells() {
        List<Cell> result = new ArrayList<>(4);
        for (int[] localCell : type.cellsForRotation(rotation)) {
            result.add(new Cell(row + localCell[0], col + localCell[1]));
        }
        return result;
    }

    /**
     * Создает копию фигуры со смещением.
     */
    public Piece movedBy(int deltaRow, int deltaCol) {
        return new Piece(type, rotation, row + deltaRow, col + deltaCol);
    }

    /**
     * Создает копию фигуры с поворотом по часовой стрелке.
     */
    public Piece rotatedClockwise() {
        return new Piece(type, rotation + 1, row, col);
    }
}
