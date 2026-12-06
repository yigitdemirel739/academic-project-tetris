package tetris.model;

import java.awt.Color;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The rules of the game, with no Swing in them.
 * The board is a list of rows, the shapes are a map, and the coming pieces are a queue.
 */
public final class TetrisGame implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final int[][] KICKS = {
            {0, 0}, {0, -1}, {0, 1}, {0, -2}, {0, 2}, {-1, 0}, {1, 0}
    };
    private static final int[] LINE_SCORE = {0, 100, 300, 500, 800};

    private final Board board = new Board();
    private final ShapeLibrary library;
    private final Random random;
    private final ArrayDeque<String> queue = new ArrayDeque<>();

    private ActivePiece current;
    private int score;
    private int lines;
    private int level = 1;
    private boolean started;
    private boolean paused;
    private boolean gameOver;
    private boolean scoreSubmitted;
    private boolean awaitingClear;
    private transient LineClearListener lineClearListener;

    public TetrisGame(ShapeLibrary library, Random random) {
        this.library = library;
        this.random = random;
    }

    public static TetrisGame fresh() {
        return new TetrisGame(ShapeLibrary.withClassics(), new Random());
    }

    /** A game whose next pieces are fixed, so the tests do not depend on luck. */
    static TetrisGame primed(List<String> upcoming) {
        TetrisGame game = new TetrisGame(ShapeLibrary.withClassics(), new Random(1));
        game.queue.addAll(upcoming);
        game.newGameKeepingQueue();
        return game;
    }

    public Board board() {
        return board;
    }

    public ShapeLibrary library() {
        return library;
    }

    public int score() {
        return score;
    }

    public int lines() {
        return lines;
    }

    public int level() {
        return level;
    }

    public boolean started() {
        return started;
    }

    public boolean paused() {
        return paused;
    }

    public boolean gameOver() {
        return gameOver;
    }

    public boolean inProgress() {
        return started && !gameOver;
    }

    public boolean scoreSubmitted() {
        return scoreSubmitted;
    }

    public void markScoreSubmitted() {
        scoreSubmitted = true;
    }

    public void setPaused(boolean paused) {
        if (inProgress()) {
            this.paused = paused;
        }
    }

    public Color colorAt(int row, int col) {
        return board.get(row, col);
    }

    public Shape currentShape() {
        if (current == null) {
            return null;
        }
        return library.get(current.shapeName());
    }

    public Shape nextShape() {
        if (queue.isEmpty()) {
            return null;
        }
        return library.get(queue.peekFirst());
    }

    public List<Cell> currentCells() {
        if (current == null || currentShape() == null) {
            return List.of();
        }
        return current.absoluteCells(currentShape());
    }

    public List<Cell> ghostCells() {
        if (!inProgress() || paused || current == null) {
            return List.of();
        }
        ActivePiece ghost = ghost();
        if (ghost.row() == current.row()) {
            return List.of();
        }
        return ghost.absoluteCells(currentShape());
    }

    public void newGame() {
        queue.clear();
        newGameKeepingQueue();
    }

    public void setLineClearListener(LineClearListener listener) {
        this.lineClearListener = listener;
    }

    public boolean isAwaitingClear() {
        return awaitingClear;
    }

    public int[] fullRows() {
        return board.fullRows();
    }

    /** Removes the full rows after the explosion and brings in the next piece. */
    public void finishLineClear() {
        if (!awaitingClear) {
            return;
        }
        board.clearFullRows();
        awaitingClear = false;
        spawn();
    }

    private void newGameKeepingQueue() {
        awaitingClear = false;
        board.clear();
        score = 0;
        lines = 0;
        level = 1;
        paused = false;
        gameOver = false;
        scoreSubmitted = false;
        started = true;
        current = null;
        spawn();
    }

    public void moveLeft() {
        if (canControl()) {
            tryMove(0, -1);
        }
    }

    public void moveRight() {
        if (canControl()) {
            tryMove(0, 1);
        }
    }

    /** One row down, by hand. Adds a point. Locks the piece if it cannot move. */
    public void moveDown() {
        if (!canControl()) {
            return;
        }
        if (tryMove(1, 0)) {
            score += 1;
        } else {
            lock();
        }
    }

    /** Drops the piece to the landing outline. Adds two points for every row it falls. */
    public void hardDrop() {
        if (!canControl()) {
            return;
        }
        int dropped = 0;
        while (tryMove(1, 0)) {
            dropped++;
        }
        score += dropped * 2;
        lock();
    }

    /**
     * Turns the piece clockwise. Near a wall it may shift by a cell or two
     * when that is what makes the turn fit.
     */
    public void rotate() {
        if (!canControl()) {
            return;
        }
        ActivePiece turned = current.turned();
        for (int[] kick : KICKS) {
            ActivePiece kicked = turned.moved(kick[0], kick[1]);
            if (!collides(kicked)) {
                current = kicked;
                return;
            }
        }
    }

    /** Automatic fall. Adds no points. */
    public void tick() {
        if (!canControl()) {
            return;
        }
        if (!tryMove(1, 0)) {
            lock();
        }
    }

    public int fallDelayMillis() {
        return Math.max(45, 260 - (level - 1) * 22);
    }

    public boolean usesShape(String name) {
        if (current != null && name.equals(current.shapeName())) {
            return true;
        }
        return queue.contains(name);
    }

    /** @return null when the shape joined the library, otherwise the reason it did not */
    public String addShape(String name, Color color, List<Cell> cells) {
        return library.tryAdd(name, color, cells);
    }

    /** @return null when it was removed, otherwise why it stayed */
    public String removeShape(String name) {
        if (usesShape(name)) {
            return "This shape is falling or waiting, so it cannot be removed.";
        }
        return library.removeCustom(name);
    }

    public ImportReport importShapes(List<Shape> incoming) {
        List<String> skipped = new ArrayList<>();
        int added = 0;
        if (incoming == null) {
            return new ImportReport(0, List.of("The file did not contain any shapes."));
        }
        for (Shape shape : incoming) {
            if (shape == null) {
                skipped.add("An empty entry was skipped.");
                continue;
            }
            List<Cell> cells = shape.cells(0);
            String reason = library.tryAdd(shape.name(), shape.color(), cells);
            if (reason == null) {
                added++;
            } else {
                skipped.add(shape.name() + ": " + reason);
            }
        }
        return new ImportReport(added, skipped);
    }

    private boolean canControl() {
        return inProgress() && !paused && !awaitingClear && current != null;
    }

    private boolean tryMove(int dRow, int dCol) {
        ActivePiece next = current.moved(dRow, dCol);
        if (collides(next)) {
            return false;
        }
        current = next;
        return true;
    }

    private void lock() {
        Shape shape = currentShape();
        for (Cell cell : current.absoluteCells(shape)) {
            if (cell.row() >= 0 && cell.row() < Board.HEIGHT && cell.col() >= 0 && cell.col() < Board.WIDTH) {
                board.set(cell.row(), cell.col(), shape.color());
            }
        }
        int[] full = board.fullRows();
        if (full.length > 0) {
            int cleared = full.length;
            int base = cleared < LINE_SCORE.length ? LINE_SCORE[cleared] : 200 * cleared;
            score += base * level;
            lines += cleared;
            level = 1 + lines / 10;
            if (lineClearListener != null) {
                awaitingClear = true;
                current = null;
                lineClearListener.linesReady(full);
                return;
            }
            board.clearFullRows();
        }
        spawn();
    }

    private void spawn() {
        refillIfEmpty();
        String name = queue.removeFirst();
        refillIfEmpty();
        Shape shape = library.get(name);
        int col = Math.max(0, (Board.WIDTH - shape.width(0)) / 2);
        ActivePiece spawned = new ActivePiece(name, 0, 0, col);
        current = spawned;
        if (collides(spawned)) {
            gameOver = true;
            paused = false;
        }
    }

    private void refillIfEmpty() {
        if (!queue.isEmpty()) {
            return;
        }
        List<String> bag = new ArrayList<>(library.names());
        Collections.shuffle(bag, random);
        queue.addAll(bag);
    }

    private boolean collides(ActivePiece piece) {
        Shape shape = library.get(piece.shapeName());
        for (Cell cell : piece.absoluteCells(shape)) {
            if (cell.col() < 0 || cell.col() >= Board.WIDTH || cell.row() >= Board.HEIGHT) {
                return true;
            }
            if (cell.row() >= 0 && board.get(cell.row(), cell.col()) != null) {
                return true;
            }
        }
        return false;
    }

    private ActivePiece ghost() {
        ActivePiece ghost = current;
        while (!collides(ghost.moved(1, 0))) {
            ghost = ghost.moved(1, 0);
        }
        return ghost;
    }

    void fillRow(int row) {
        board.fillRow(row, Color.GRAY);
    }

    void spawnNextForTest() {
        spawn();
    }

    /** Told when full rows are ready to explode, before they leave the board. */
    public interface LineClearListener {
        void linesReady(int[] rows);
    }

    public record ImportReport(int added, List<String> skipped) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;
    }
}

/*En önemli dosya. Hareket, döndürme, çarpışma, parçanın kilitlenmesi (lock),
 puan, seviye, yeni parça (spawn), oyun bitişi, duraklatma ve tasarlanan şekilleri ekleme/çıkarma/import hep burada.
 Serializable olduğu için kayıt de "bu tek nesneyi dosyaya yaz" ile çözülüyor. Hoca soru soracaksa çoğu buradan gelir.*/
 