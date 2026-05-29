package tetris.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Центральная модель игры: состояние поля, текущая фигура, счет, уровни и очередность фигур.
 */
public class GameModel {
    private static final int PREVIEW_COUNT = 3;
    private static final int SPAWN_COL = 3;
    private static final int SPAWN_ROW = 0;

    private final Board board = new Board();
    private final Deque<TetrominoType> nextQueue = new ArrayDeque<>();
    private final List<TetrominoType> bag = new ArrayList<>();
    private final Random random = new Random();

    private Piece currentPiece;
    private GamePhase phase = GamePhase.READY;
    private int score;
    private int level;
    private int clearedLines;

    public Board getBoard() {
        return board;
    }

    public Piece getCurrentPiece() {
        return currentPiece;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public int getClearedLines() {
        return clearedLines;
    }

    public List<TetrominoType> getNextPieces() {
        return nextQueue.stream().limit(PREVIEW_COUNT).toList();
    }

    /**
     * Полностью сбрасывает состояние и начинает новую партию.
     */
    public void startNewGame() {
        board.clear();
        nextQueue.clear();
        bag.clear();
        score = 0;
        level = 1;
        clearedLines = 0;
        phase = GamePhase.RUNNING;
        fillNextQueue();
        spawnNextPiece();
    }

    /**
     * Переключает паузу, если партия еще не завершена.
     */
    public void togglePause() {
        if (phase == GamePhase.RUNNING) {
            phase = GamePhase.PAUSED;
        } else if (phase == GamePhase.PAUSED) {
            phase = GamePhase.RUNNING;
        }
    }

    /**
     * Выполняет один автоматический шаг падения фигуры.
     */
    public void stepDown() {
        if (phase != GamePhase.RUNNING || currentPiece == null) {
            return;
        }
        moveDownOrLock();
    }

    /**
     * Смещает фигуру влево.
     */
    public void moveLeft() {
        moveHorizontally(-1);
    }

    /**
     * Смещает фигуру вправо.
     */
    public void moveRight() {
        moveHorizontally(1);
    }

    /**
     * Выполняет мягкое падение на одну строку.
     */
    public void softDrop() {
        if (phase == GamePhase.RUNNING) {
            moveDownOrLock();
        }
    }

    /**
     * Мгновенно опускает фигуру до нижней доступной позиции.
     */
    public void hardDrop() {
        if (phase != GamePhase.RUNNING || currentPiece == null) {
            return;
        }
        while (board.canPlace(currentPiece.movedBy(1, 0))) {
            currentPiece = currentPiece.movedBy(1, 0);
        }
        lockCurrentPiece();
    }

    /**
     * Поворачивает фигуру с простым wall-kick: сначала пробует поворот на месте, затем смещения около стен.
     */
    public void rotateClockwise() {
        if (phase != GamePhase.RUNNING || currentPiece == null) {
            return;
        }
        Piece rotated = currentPiece.rotatedClockwise();
        int[][] kickOffsets = {
                {0, 0}, {0, -1}, {0, 1}, {0, -2}, {0, 2}, {-1, 0}, {1, 0}
        };
        for (int[] offset : kickOffsets) {
            Piece candidate = rotated.movedBy(offset[0], offset[1]);
            if (board.canPlace(candidate)) {
                currentPiece = candidate;
                return;
            }
        }
    }

    private void moveHorizontally(int deltaCol) {
        if (phase != GamePhase.RUNNING || currentPiece == null) {
            return;
        }
        Piece moved = currentPiece.movedBy(0, deltaCol);
        if (board.canPlace(moved)) {
            currentPiece = moved;
        }
    }

    private void moveDownOrLock() {
        Piece moved = currentPiece.movedBy(1, 0);
        if (board.canPlace(moved)) {
            currentPiece = moved;
        } else {
            lockCurrentPiece();
        }
    }

    private void lockCurrentPiece() {
        board.place(currentPiece);
        int lines = board.clearCompletedLines();
        updateScore(lines);
        spawnNextPiece();
    }

    private void updateScore(int lines) {
        if (lines <= 0) {
            return;
        }
        int baseScore = switch (lines) {
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 500;
            case 4 -> 800;
            default -> 0;
        };
        score += baseScore * level;
        clearedLines += lines;
        level = clearedLines / 10 + 1;
    }

    private void spawnNextPiece() {
        fillNextQueue();
        TetrominoType type = nextQueue.removeFirst();
        fillNextQueue();
        currentPiece = new Piece(type, 0, SPAWN_ROW, SPAWN_COL);
        if (!board.canPlace(currentPiece)) {
            phase = GamePhase.GAME_OVER;
        }
    }

    private void fillNextQueue() {
        while (nextQueue.size() < PREVIEW_COUNT + 1) {
            nextQueue.addLast(takeFromBag());
        }
    }

    private TetrominoType takeFromBag() {
        if (bag.isEmpty()) {
            Collections.addAll(bag, TetrominoType.values());
            Collections.shuffle(bag, random);
        }
        return bag.remove(0);
    }
}
