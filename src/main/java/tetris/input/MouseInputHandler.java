package tetris.input;

import tetris.controller.GameController;
import tetris.view.GamePanel;

import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;

/**
 * Обработчик управления мышью на игровом поле.
 */
public class MouseInputHandler extends MouseAdapter {
    private final GameController controller;
    private final GamePanel panel;

    public MouseInputHandler(GameController controller, GamePanel panel) {
        this.controller = controller;
        this.panel = panel;
    }

    /**
     * Обрабатывает клики: левая/правая часть поля, центр, ПКМ и двойной клик.
     */
    @Override
    public void mouseClicked(MouseEvent event) {
        panel.requestFocusInWindow();
        Rectangle boardBounds = panel.getBoardBounds();
        if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() >= 2) {
            controller.hardDrop();
            return;
        }
        if (SwingUtilities.isRightMouseButton(event)) {
            controller.rotate();
            return;
        }
        if (!boardBounds.contains(event.getPoint())) {
            return;
        }
        int third = boardBounds.width / 3;
        int relativeX = event.getX() - boardBounds.x;
        if (relativeX < third) {
            controller.moveLeft();
        } else if (relativeX > third * 2) {
            controller.moveRight();
        } else {
            controller.rotate();
        }
    }

    /**
     * Запускает ускоренное падение при удержании ЛКМ.
     */
    @Override
    public void mousePressed(MouseEvent event) {
        panel.requestFocusInWindow();
        if (SwingUtilities.isLeftMouseButton(event)) {
            controller.startMouseSoftDrop();
        }
    }

    /**
     * Останавливает ускоренное падение при отпускании ЛКМ.
     */
    @Override
    public void mouseReleased(MouseEvent event) {
        if (SwingUtilities.isLeftMouseButton(event)) {
            controller.stopMouseSoftDrop();
        }
    }
}
