package tetris.renderer;

import tetris.model.Board;
import tetris.model.Cell;
import tetris.model.GameModel;
import tetris.model.GamePhase;
import tetris.model.Piece;
import tetris.model.TetrominoType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.util.List;

/**
 * Модуль отрисовки поля, фигур, предпросмотра и игровых сообщений.
 */
public class GameRenderer {
    private static final int CELL_GAP = 1;
    private static final Color BACKGROUND = new Color(246, 247, 250);
    private static final Color BOARD_BACKGROUND = Color.WHITE;
    private static final Color GRID = new Color(220, 225, 232);
    private static final Color TEXT = new Color(34, 40, 49);
    private static final Color OVERLAY = new Color(255, 255, 255, 225);

    private Rectangle boardBounds = new Rectangle(0, 0, 1, 1);

    /**
     * Рисует все игровые элементы и запоминает актуальные границы поля.
     */
    public void render(Graphics2D graphics, int width, int height, GameModel model, int highScore) {
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);

        int cellSize = Math.max(18, Math.min((height - 70) / Board.HEIGHT, (width - 190) / Board.WIDTH));
        int boardWidth = Board.WIDTH * cellSize;
        int boardHeight = Board.HEIGHT * cellSize;
        int totalWidth = boardWidth + 150;
        int x = Math.max(20, (width - totalWidth) / 2);
        int y = Math.max(20, (height - boardHeight) / 2);
        boardBounds = new Rectangle(x, y, boardWidth, boardHeight);

        drawBoard(graphics, model, cellSize);
        drawPreview(graphics, model.getNextPieces(), x + boardWidth + 32, y, cellSize);
        drawMiniStats(graphics, model, highScore, x + boardWidth + 32, y + 245);
        drawOverlayIfNeeded(graphics, model);
    }

    public Rectangle getBoardBounds() {
        return new Rectangle(boardBounds);
    }

    private void drawBoard(Graphics2D graphics, GameModel model, int cellSize) {
        graphics.setColor(BOARD_BACKGROUND);
        graphics.fillRoundRect(boardBounds.x, boardBounds.y, boardBounds.width, boardBounds.height, 8, 8);
        graphics.setColor(new Color(185, 193, 204));
        graphics.setStroke(new BasicStroke(2f));
        graphics.drawRoundRect(boardBounds.x, boardBounds.y, boardBounds.width, boardBounds.height, 8, 8);

        int[][] boardSnapshot = model.getBoard().snapshot();
        for (int row = 0; row < Board.HEIGHT; row++) {
            for (int col = 0; col < Board.WIDTH; col++) {
                int cellValue = boardSnapshot[row][col];
                if (cellValue != 0) {
                    drawCell(graphics, row, col, cellSize, colorFor(TetrominoType.fromCellValue(cellValue)));
                }
            }
        }

        Piece activePiece = model.getCurrentPiece();
        if (activePiece != null && model.getPhase() != GamePhase.GAME_OVER) {
            for (Cell cell : activePiece.getCells()) {
                drawCell(graphics, cell.row(), cell.col(), cellSize, colorFor(activePiece.getType()));
            }
        }

        drawGrid(graphics, cellSize);
    }

    private void drawCell(Graphics2D graphics, int row, int col, int cellSize, Color color) {
        if (row < 0) {
            return;
        }
        int x = boardBounds.x + col * cellSize + CELL_GAP;
        int y = boardBounds.y + row * cellSize + CELL_GAP;
        int size = cellSize - CELL_GAP * 2;
        graphics.setColor(color);
        graphics.fillRoundRect(x, y, size, size, 6, 6);
        graphics.setColor(color.darker());
        graphics.drawRoundRect(x, y, size, size, 6, 6);
    }

    private void drawGrid(Graphics2D graphics, int cellSize) {
        graphics.setColor(GRID);
        graphics.setStroke(new BasicStroke(1f));
        for (int col = 0; col <= Board.WIDTH; col++) {
            int x = boardBounds.x + col * cellSize;
            graphics.drawLine(x, boardBounds.y, x, boardBounds.y + boardBounds.height);
        }
        for (int row = 0; row <= Board.HEIGHT; row++) {
            int y = boardBounds.y + row * cellSize;
            graphics.drawLine(boardBounds.x, y, boardBounds.x + boardBounds.width, y);
        }
    }

    private void drawPreview(Graphics2D graphics, List<TetrominoType> nextPieces, int x, int y, int cellSize) {
        graphics.setColor(TEXT);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        graphics.drawString("Следующие", x, y + 15);

        int previewCell = Math.max(14, Math.min(22, cellSize - 6));
        int offsetY = y + 38;
        for (TetrominoType type : nextPieces) {
            drawPreviewPiece(graphics, type, x, offsetY, previewCell);
            offsetY += 68;
        }
    }

    private void drawPreviewPiece(Graphics2D graphics, TetrominoType type, int x, int y, int previewCell) {
        graphics.setColor(new Color(255, 255, 255));
        graphics.fillRoundRect(x - 8, y - 8, 112, 58, 10, 10);
        graphics.setColor(new Color(220, 225, 232));
        graphics.drawRoundRect(x - 8, y - 8, 112, 58, 10, 10);
        graphics.setColor(colorFor(type));
        for (int[] cell : type.cellsForRotation(0)) {
            int cellX = x + cell[1] * previewCell;
            int cellY = y + cell[0] * previewCell;
            graphics.fillRoundRect(cellX, cellY, previewCell - 2, previewCell - 2, 5, 5);
            graphics.setColor(colorFor(type).darker());
            graphics.drawRoundRect(cellX, cellY, previewCell - 2, previewCell - 2, 5, 5);
            graphics.setColor(colorFor(type));
        }
    }

    private void drawMiniStats(Graphics2D graphics, GameModel model, int highScore, int x, int y) {
        graphics.setColor(TEXT);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        graphics.drawString("Статус", x, y);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        graphics.drawString("Счет: " + model.getScore(), x, y + 28);
        graphics.drawString("Линии: " + model.getClearedLines(), x, y + 50);
        graphics.drawString("Уровень: " + model.getLevel(), x, y + 72);
        graphics.drawString("Рекорд: " + highScore, x, y + 94);
    }

    private void drawOverlayIfNeeded(Graphics2D graphics, GameModel model) {
        if (model.getPhase() != GamePhase.PAUSED && model.getPhase() != GamePhase.GAME_OVER && model.getPhase() != GamePhase.READY) {
            return;
        }
        graphics.setColor(OVERLAY);
        graphics.fillRoundRect(boardBounds.x + 18, boardBounds.y + boardBounds.height / 2 - 78,
                boardBounds.width - 36, 156, 14, 14);
        graphics.setColor(TEXT);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        String title = switch (model.getPhase()) {
            case PAUSED -> "Пауза";
            case GAME_OVER -> "Game Over";
            case READY -> "Тетрис";
            default -> "";
        };
        drawCenteredString(graphics, title, boardBounds.x, boardBounds.y + boardBounds.height / 2 - 20, boardBounds.width);
        graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        String message = switch (model.getPhase()) {
            case PAUSED -> "Esc или P — продолжить";
            case GAME_OVER -> "Финальный счет: " + model.getScore();
            case READY -> "Нажмите «Новая игра»";
            default -> "";
        };
        drawCenteredString(graphics, message, boardBounds.x, boardBounds.y + boardBounds.height / 2 + 16, boardBounds.width);
    }

    private void drawCenteredString(Graphics2D graphics, String text, int x, int y, int width) {
        FontMetrics metrics = graphics.getFontMetrics();
        int textX = x + (width - metrics.stringWidth(text)) / 2;
        graphics.drawString(text, textX, y);
    }

    private Color colorFor(TetrominoType type) {
        return switch (type) {
            case I -> new Color(65, 184, 213);
            case O -> new Color(237, 196, 73);
            case T -> new Color(154, 95, 183);
            case S -> new Color(94, 185, 111);
            case Z -> new Color(220, 90, 94);
            case J -> new Color(80, 126, 205);
            case L -> new Color(233, 147, 61);
        };
    }
}
