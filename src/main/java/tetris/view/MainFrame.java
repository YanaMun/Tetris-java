package tetris.view;

import tetris.controller.GameController;
import tetris.model.GameModel;
import tetris.persistence.HighScoreStorage;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;

/**
 * Главное окно приложения с переключением между меню и экраном игры.
 */
public class MainFrame extends JFrame {
    private static final String MENU_CARD = "menu";
    private static final String GAME_CARD = "game";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(cardLayout);
    private final GameModel model = new GameModel();
    private final HighScoreStorage highScoreStorage = new HighScoreStorage();
    private final MenuPanel menuPanel = new MenuPanel();
    private final GamePanel gamePanel = new GamePanel(model);
    private final GameScreen gameScreen = new GameScreen(model, gamePanel);
    private final GameController controller;

    public MainFrame() {
        super("Тетрис MVC");
        controller = new GameController(model, highScoreStorage, this::refreshViews);
        configureFrame();
        configureViews();
        refreshViews();
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 760);
        setMinimumSize(new java.awt.Dimension(760, 620));
        setLocationRelativeTo(null);
        setContentPane(rootPanel);
    }

    private void configureViews() {
        gamePanel.setController(controller);
        menuPanel.bindActions(this::startGameFromMenu, () -> System.exit(0));
        gameScreen.bindActions(controller, this::restartGameFromGameScreen, this::showMenu, () -> System.exit(0));
        rootPanel.add(menuPanel, MENU_CARD);
        rootPanel.add(gameScreen, GAME_CARD);
        showMenu();
    }

    private void startGameFromMenu() {
        showGame();
        controller.startNewGame();
        requestGameFocus();
    }

    private void restartGameFromGameScreen() {
        controller.startNewGame();
        requestGameFocus();
    }

    private void showMenu() {
        cardLayout.show(rootPanel, MENU_CARD);
        menuPanel.setHighScore(controller.getHighScore());
    }

    private void showGame() {
        cardLayout.show(rootPanel, GAME_CARD);
        requestGameFocus();
    }

    private void requestGameFocus() {
        SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
    }

    private void refreshViews() {
        gamePanel.repaint();
        gameScreen.refreshStats(controller.getHighScore());
        menuPanel.setHighScore(controller.getHighScore());
    }
}
