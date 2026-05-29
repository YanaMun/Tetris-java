package tetris.view;

import tetris.controller.GameController;
import tetris.model.GameModel;
import tetris.model.GamePhase;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Экран игры: поле, служебная панель, подсказки и кнопки навигации.
 */
public class GameScreen extends JPanel {
    private final GameModel model;
    private final GamePanel gamePanel;
    private final JLabel scoreLabel = new JLabel();
    private final JLabel levelLabel = new JLabel();
    private final JLabel linesLabel = new JLabel();
    private final JLabel highScoreLabel = new JLabel();
    private final JLabel stateLabel = new JLabel();

    public GameScreen(GameModel model, GamePanel gamePanel) {
        this.model = model;
        this.gamePanel = gamePanel;
        setLayout(new BorderLayout());
        setBackground(new Color(246, 247, 250));
        add(gamePanel, BorderLayout.CENTER);
    }

    /**
     * Создает боковую панель управления после создания контроллера.
     */
    public void bindActions(GameController controller, Runnable newGameAction, Runnable menuAction, Runnable exitAction) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 720));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 18));
        sidebar.setBackground(new Color(238, 241, 246));

        JLabel title = new JLabel("Панель игры");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(18));

        configureInfoLabel(scoreLabel);
        configureInfoLabel(levelLabel);
        configureInfoLabel(linesLabel);
        configureInfoLabel(highScoreLabel);
        configureInfoLabel(stateLabel);
        sidebar.add(scoreLabel);
        sidebar.add(levelLabel);
        sidebar.add(linesLabel);
        sidebar.add(highScoreLabel);
        sidebar.add(stateLabel);
        sidebar.add(Box.createVerticalStrut(22));

        JButton pauseButton = createButton("Пауза / продолжить");
        JButton newGameButton = createButton("Новая игра");
        JButton menuButton = createButton("В меню");
        JButton exitButton = createButton("Выход");
        pauseButton.addActionListener(event -> {
            controller.togglePause();
            gamePanel.requestFocusInWindow();
        });
        newGameButton.addActionListener(event -> newGameAction.run());
        menuButton.addActionListener(event -> menuAction.run());
        exitButton.addActionListener(event -> exitAction.run());
        sidebar.add(pauseButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(newGameButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(menuButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(exitButton);
        sidebar.add(Box.createVerticalStrut(24));

        JLabel controlsTitle = new JLabel("Управление");
        controlsTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        sidebar.add(controlsTitle);
        sidebar.add(Box.createVerticalStrut(8));
        addHint(sidebar, "←/A, →/D - движение");
        addHint(sidebar, "↑/W - вращение");
        addHint(sidebar, "↓/S - Soft Drop");
        addHint(sidebar, "Пробел - Hard Drop");
        addHint(sidebar, "Esc/P - пауза");
        addHint(sidebar, "ЛКМ слева/справа - ход");
        addHint(sidebar, "Центр/ПКМ - вращение");
        addHint(sidebar, "Удерж. ЛКМ - ускорение");
        addHint(sidebar, "Двойной клик - сброс");
        sidebar.add(Box.createVerticalGlue());
        add(sidebar, BorderLayout.EAST);
    }

    /**
     * Обновляет статистику на боковой панели.
     */
    public void refreshStats(int highScore) {
        scoreLabel.setText("Счет: " + model.getScore());
        levelLabel.setText("Уровень: " + model.getLevel());
        linesLabel.setText("Линии: " + model.getClearedLines());
        highScoreLabel.setText("Рекорд: " + highScore);
        stateLabel.setText("Состояние: " + stateText(model.getPhase()));
    }

    private void configureInfoLabel(JLabel label) {
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        label.setAlignmentX(LEFT_ALIGNMENT);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setAlignmentX(LEFT_ALIGNMENT);
        return button;
    }

    private void addHint(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        label.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
    }

    private String stateText(GamePhase phase) {
        return switch (phase) {
            case READY -> "ожидание";
            case RUNNING -> "игра";
            case PAUSED -> "пауза";
            case GAME_OVER -> "конец";
        };
    }
}
