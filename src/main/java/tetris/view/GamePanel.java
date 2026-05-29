package tetris.view;

import tetris.controller.GameController;
import tetris.input.InputHandler;
import tetris.input.MouseInputHandler;
import tetris.model.GameModel;
import tetris.renderer.GameRenderer;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Панель игрового поля. Отвечает только за отображение и прием событий ввода.
 */
public class GamePanel extends JPanel {
    private final GameModel model;
    private final GameRenderer renderer = new GameRenderer();
    private GameController controller;

    public GamePanel(GameModel model) {
        this.model = model;
        setFocusable(true);
        setPreferredSize(new Dimension(650, 720));
    }

    /**
     * Подключает контроллер и обработчики ввода к панели.
     */
    public void setController(GameController controller) {
        if (this.controller != null) {
            return;
        }
        this.controller = controller;
        addKeyListener(new InputHandler(controller));
        MouseInputHandler mouseInputHandler = new MouseInputHandler(controller, this);
        addMouseListener(mouseInputHandler);
    }

    /**
     * Возвращает границы поля для определения действий мышью.
     */
    public Rectangle getBoardBounds() {
        return renderer.getBoardBounds();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int highScore = controller == null ? 0 : controller.getHighScore();
        renderer.render((Graphics2D) graphics, getWidth(), getHeight(), model, highScore);
    }
}
