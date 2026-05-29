package tetris.controller;

import tetris.model.GameModel;
import tetris.model.GamePhase;
import tetris.persistence.HighScoreStorage;

import javax.swing.Timer;

/**
 * Контроллер игрового процесса: связывает ввод, модель и обновление интерфейса.
 */
public class GameController {
    private static final int START_DROP_DELAY_MS = 700;
    private static final int MIN_DROP_DELAY_MS = 80;
    private static final int LEVEL_DELAY_STEP_MS = 55;
    private static final int MOUSE_SOFT_DROP_DELAY_MS = 70;
    private static final int MOUSE_SOFT_DROP_INITIAL_DELAY_MS = 150;

    private final GameModel model;
    private final HighScoreStorage highScoreStorage;
    private final Runnable refreshView;
    private final Timer gameTimer;
    private final Timer mouseSoftDropTimer;

    private int highScore;
    private int lastAppliedLevel = 1;

    public GameController(GameModel model, HighScoreStorage highScoreStorage, Runnable refreshView) {
        this.model = model;
        this.highScoreStorage = highScoreStorage;
        this.refreshView = refreshView;
        this.highScore = highScoreStorage.loadHighScore();
        this.gameTimer = new Timer(START_DROP_DELAY_MS, event -> onGameTick());
        this.mouseSoftDropTimer = new Timer(MOUSE_SOFT_DROP_DELAY_MS, event -> softDrop());
        this.mouseSoftDropTimer.setInitialDelay(MOUSE_SOFT_DROP_INITIAL_DELAY_MS);
        this.gameTimer.start();
    }

    public int getHighScore() {
        return highScore;
    }

    public String getHighScorePath() {
        return highScoreStorage.getFilePath().toString();
    }

    /**
     * Запускает новую игру и сбрасывает таймер падения.
     */
    public void startNewGame() {
        model.startNewGame();
        lastAppliedLevel = model.getLevel();
        gameTimer.setDelay(calculateDropDelay(lastAppliedLevel));
        refreshView.run();
    }

    /**
     * Переключает паузу.
     */
    public void togglePause() {
        model.togglePause();
        refreshView.run();
    }

    /**
     * Обрабатывает движение влево.
     */
    public void moveLeft() {
        model.moveLeft();
        refreshView.run();
    }

    /**
     * Обрабатывает движение вправо.
     */
    public void moveRight() {
        model.moveRight();
        refreshView.run();
    }

    /**
     * Обрабатывает поворот фигуры.
     */
    public void rotate() {
        model.rotateClockwise();
        refreshView.run();
    }

    /**
     * Обрабатывает мягкое падение.
     */
    public void softDrop() {
        model.softDrop();
        handleGameOverIfNeeded();
        applyLevelSpeedIfNeeded();
        refreshView.run();
    }

    /**
     * Обрабатывает мгновенный сброс фигуры.
     */
    public void hardDrop() {
        model.hardDrop();
        handleGameOverIfNeeded();
        applyLevelSpeedIfNeeded();
        refreshView.run();
    }

    /**
     * Запускает ускоренное падение при удержании левой кнопки мыши.
     */
    public void startMouseSoftDrop() {
        if (model.getPhase() == GamePhase.RUNNING && !mouseSoftDropTimer.isRunning()) {
            mouseSoftDropTimer.start();
        }
    }

    /**
     * Останавливает ускоренное падение от мыши.
     */
    public void stopMouseSoftDrop() {
        mouseSoftDropTimer.stop();
    }

    private void onGameTick() {
        model.stepDown();
        handleGameOverIfNeeded();
        applyLevelSpeedIfNeeded();
        refreshView.run();
    }

    private void applyLevelSpeedIfNeeded() {
        if (model.getLevel() != lastAppliedLevel) {
            lastAppliedLevel = model.getLevel();
            gameTimer.setDelay(calculateDropDelay(lastAppliedLevel));
        }
    }

    private int calculateDropDelay(int level) {
        return Math.max(MIN_DROP_DELAY_MS, START_DROP_DELAY_MS - (level - 1) * LEVEL_DELAY_STEP_MS);
    }

    private void handleGameOverIfNeeded() {
        if (model.getPhase() == GamePhase.GAME_OVER && model.getScore() > highScore) {
            highScore = model.getScore();
            highScoreStorage.saveHighScore(highScore);
        }
    }
}
