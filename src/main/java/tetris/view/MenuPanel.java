package tetris.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Главное меню игры.
 */
public class MenuPanel extends JPanel {
    private final JLabel highScoreLabel = new JLabel("Рекорд: 0");

    public MenuPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(120, 240, 120, 240));
        setBackground(new Color(246, 247, 250));

        JLabel titleLabel = new JLabel("Тетрис");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 42));

        JLabel subtitleLabel = new JLabel("Классическая механика");
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));

        highScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        highScoreLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));

        add(Box.createVerticalGlue());
        add(titleLabel);
        add(Box.createVerticalStrut(10));
        add(subtitleLabel);
        add(Box.createVerticalStrut(16));
        add(highScoreLabel);
        add(Box.createVerticalStrut(32));
        add(Box.createVerticalGlue());
    }

    /**
     * Добавляет кнопки меню после создания контроллера.
     */
    public void bindActions(Runnable startGameAction, Runnable exitAction) {
        JButton newGameButton = createButton("Новая игра");
        JButton exitButton = createButton("Выход");
        newGameButton.addActionListener(event -> startGameAction.run());
        exitButton.addActionListener(event -> exitAction.run());
        add(newGameButton, getComponentCount() - 1);
        add(Box.createVerticalStrut(12), getComponentCount() - 1);
        add(exitButton, getComponentCount() - 1);
        revalidate();
    }

    /**
     * Обновляет отображение локального рекорда.
     */
    public void setHighScore(int highScore) {
        highScoreLabel.setText("Рекорд: " + highScore);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        button.setMaximumSize(new java.awt.Dimension(220, 42));
        return button;
    }
}
