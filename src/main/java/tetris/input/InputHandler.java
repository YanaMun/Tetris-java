package tetris.input;

import tetris.controller.GameController;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Обработчик клавиатурного управления.
 */
public class InputHandler extends KeyAdapter {
    private final GameController controller;

    public InputHandler(GameController controller) {
        this.controller = controller;
    }

    /**
     * Перенаправляет нажатую клавишу в контроллер игры.
     */
    @Override
    public void keyPressed(KeyEvent event) {
        switch (event.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> controller.moveLeft();
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> controller.moveRight();
            case KeyEvent.VK_UP, KeyEvent.VK_W -> controller.rotate();
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> controller.softDrop();
            case KeyEvent.VK_SPACE -> controller.hardDrop();
            case KeyEvent.VK_ESCAPE, KeyEvent.VK_P -> controller.togglePause();
            default -> {
            }
        }
    }
}
