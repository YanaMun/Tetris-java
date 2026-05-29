package tetris;

import tetris.view.MainFrame;

import javax.swing.SwingUtilities;

/**
 * Точка входа в приложение.
 */
public class Main {
    /**
     * Запускает Swing-интерфейс в потоке обработки событий.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
