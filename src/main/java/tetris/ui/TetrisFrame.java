package tetris.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import tetris.Storage;
import tetris.model.HighScore;
import tetris.model.HighScoreList;
import tetris.model.TetrisGame;

/** The window: menu bar, playfield, next piece and the score. */
public final class TetrisFrame extends JFrame {
    private TetrisGame game = TetrisGame.fresh();
    private HighScoreList highScores = new HighScoreList();
    private final BoardPanel board = new BoardPanel(game);
    private final NextPanel next = new NextPanel();
    private final JLabel scoreLabel = label("SCORE  0");
    private final JLabel levelLabel = label("LEVEL  1");
    private final JLabel linesLabel = label("LINES  0");
    private final JMenuItem pauseItem = item("Pause", this::pause);
    private final TitlePanel title = new TitlePanel(this::newGame, this::showScores, this::openDesigner, this::exit);
    private final CardLayout cards = new CardLayout();
    private final JPanel deck = new JPanel(cards);
    private final Timer timer = new Timer(game.fallDelayMillis(), event -> onTick());
    private final Path scoresFile = Path.of(System.getProperty("user.home"), ".academic-tetris-scores.ser");
    private boolean titleVisible = true;

    public TetrisFrame() {
        super("Tetris");
        loadScores();
        getContentPane().setBackground(Retro.BG);
        setJMenuBar(menuBar());
        deck.setBackground(Retro.BG);
        deck.add(title, "title");
        deck.add(playPanel(), "play");
        add(deck);
        bindKeys();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                exit();
            }
        });
        connect(game);
        pack();
        setLocationRelativeTo(null);
        showTitle();
        refresh();
    }

    private void connect(TetrisGame target) {
        board.cancelExplosion();
        target.setLineClearListener(rows -> board.explode(rows, () -> {
            target.finishLineClear();
            refresh();
        }));
        if (target.isAwaitingClear()) {
            board.explode(target.fullRows(), () -> {
                target.finishLineClear();
                refresh();
            });
            board.setExplosionPaused(target.paused());
        }
    }

    private JMenuBar menuBar() {
        JMenu gameMenu = new JMenu("Game");
        gameMenu.add(item("New Game", this::newGame));
        gameMenu.add(pauseItem);
        gameMenu.add(item("Save", this::save));
        gameMenu.add(item("Load", this::load));
        gameMenu.add(item("High Scores", this::showScores));
        gameMenu.add(item("Piece Designer", this::openDesigner));
        gameMenu.add(item("Exit", this::exit));
        styleMenu(gameMenu);
        JMenuBar bar = new JMenuBar();
        bar.setBackground(Retro.FRAME_DARK);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Retro.FRAME));
        bar.add(gameMenu);
        return bar;
    }

    private JPanel playPanel() {
        JPanel play = new JPanel(new BorderLayout(16, 0));
        play.setBackground(Retro.BG);
        play.setBorder(new EmptyBorder(12, 12, 12, 16));
        play.add(board, BorderLayout.CENTER);
        play.add(sidePanel(), BorderLayout.EAST);
        return play;
    }

    private JPanel sidePanel() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new javax.swing.BoxLayout(side, javax.swing.BoxLayout.Y_AXIS));
        JLabel nextLabel = label("NEXT");
        next.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (JLabel row : new JLabel[] {nextLabel, scoreLabel, levelLabel, linesLabel}) {
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(10, 0, 4, 0));
            side.add(row);
            if (row == nextLabel) {
                side.add(next);
            }
        }
        return side;
    }

    private void showTitle() {
        titleVisible = true;
        cards.show(deck, "title");
        title.start();
    }

    private void showPlay() {
        titleVisible = false;
        title.stop();
        cards.show(deck, "play");
    }

    private void bindKeys() {
        var input = getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        var actions = getRootPane().getActionMap();
        bind(input, actions, "left", KeyStroke.getKeyStroke("LEFT"), this::left);
        bind(input, actions, "right", KeyStroke.getKeyStroke("RIGHT"), this::right);
        bind(input, actions, "down", KeyStroke.getKeyStroke("DOWN"), this::down);
        bind(input, actions, "rotate", KeyStroke.getKeyStroke("UP"), this::up);
        bind(input, actions, "drop", KeyStroke.getKeyStroke("SPACE"), this::drop);
        bind(input, actions, "start", KeyStroke.getKeyStroke("ENTER"), this::start);
        bind(input, actions, "pauseKey", KeyStroke.getKeyStroke("P"), this::pause);
    }

    private void left() {
        if (!titleVisible) {
            game.moveLeft();
        }
    }

    private void right() {
        if (!titleVisible) {
            game.moveRight();
        }
    }

    private void down() {
        if (titleVisible) {
            title.move(1);
        } else {
            game.moveDown();
        }
    }

    private void up() {
        if (titleVisible) {
            title.move(-1);
        } else {
            game.rotate();
        }
    }

    private void drop() {
        if (titleVisible) {
            title.activate();
        } else {
            game.hardDrop();
        }
    }

    private void start() {
        if (titleVisible) {
            title.activate();
        }
    }

    private void bind(javax.swing.InputMap input, javax.swing.ActionMap actions, String name, KeyStroke key, Runnable action) {
        input.put(key, name);
        actions.put(name, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                action.run();
                refresh();
            }
        });
    }

    private void onTick() {
        game.tick();
        refresh();
    }

    private void newGame() {
        if (game.inProgress() && !confirm("Start a new game? The current one will be lost.")) {
            return;
        }
        board.cancelExplosion();
        maybeRecordScore();
        game.newGame();
        showPlay();
        timer.setDelay(game.fallDelayMillis());
        timer.start();
        refresh();
    }

    private void pause() {
        if (!game.inProgress()) {
            return;
        }
        game.setPaused(!game.paused());
        board.setExplosionPaused(game.paused());
        if (game.paused()) {
            timer.stop();
        } else {
            timer.start();
        }
        refresh();
    }

    private void save() {
        if (!game.started()) {
            JOptionPane.showMessageDialog(this, "There is no game to save.");
            return;
        }
        JFileChooser chooser = chooser("Saved game");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Storage.save(game, serPath(chooser.getSelectedFile()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "The game could not be saved.");
        }
    }

    private void load() {
        if (game.inProgress() && !confirm("Load a game? The current one will be lost.")) {
            return;
        }
        JFileChooser chooser = chooser("Saved game");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Object value = Storage.load(chooser.getSelectedFile().toPath());
            if (!(value instanceof TetrisGame loaded)) {
                JOptionPane.showMessageDialog(this, "That file is not a saved game. The current game was kept.");
                return;
            }
            maybeRecordScore();
            game = loaded;
            board.setGame(game);
            bindKeys();
            connect(game);
            showPlay();
            if (game.inProgress() && !game.paused()) {
                timer.setDelay(game.fallDelayMillis());
                timer.start();
            } else {
                timer.stop();
            }
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "The file could not be read. The current game was kept.");
        }
    }

    private void showScores() {
        new HighScoreDialog(this, highScores).setVisible(true);
    }

    private void openDesigner() {
        boolean wasRunning = timer.isRunning();
        timer.stop();
        new DesignerDialog(this, game).setVisible(true);
        if (wasRunning && game.inProgress() && !game.paused()) {
            timer.start();
        }
        refresh();
    }

    private void exit() {
        if (game.inProgress() && !confirm("Exit? The current game will be lost unless you saved it.")) {
            return;
        }
        maybeRecordScore();
        dispose();
    }

    private void maybeRecordScore() {
        if (!game.gameOver() || game.scoreSubmitted()) {
            return;
        }
        game.markScoreSubmitted();
        if (!highScores.qualifies(game.score())) {
            return;
        }
        String name = JOptionPane.showInputDialog(this,
                "Your score is " + game.score() + ". Enter your name:", "High score", JOptionPane.QUESTION_MESSAGE);
        if (name == null || name.isBlank()) {
            return;
        }
        highScores.add(new HighScore(name.trim(), game.score(), game.level(), game.lines()));
        try {
            Storage.save(highScores, scoresFile);
        } catch (Exception ignored) {
            JOptionPane.showMessageDialog(this, "The high score could not be saved.");
        }
    }

    private void loadScores() {
        if (!java.nio.file.Files.exists(scoresFile)) {
            return;
        }
        try {
            Object value = Storage.load(scoresFile);
            if (value instanceof HighScoreList list) {
                highScores = list;
            }
        } catch (Exception ignored) {
            highScores = new HighScoreList();
        }
    }

    private void refresh() {
        scoreLabel.setText(String.format("SCORE  %d", game.score()));
        levelLabel.setText(String.format("LEVEL  %d", game.level()));
        linesLabel.setText(String.format("LINES  %d", game.lines()));
        next.show(game.nextShape());
        board.repaint();
        if (game.gameOver()) {
            timer.stop();
            maybeRecordScore();
        } else if (timer.isRunning()) {
            timer.setDelay(game.fallDelayMillis());
        }
        pauseItem.setText(game.paused() ? "Resume" : "Pause");
    }

    private static Path serPath(File file) {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".ser")) {
            return file.toPath();
        }
        return file.toPath().resolveSibling(file.getName() + ".ser");
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Tetris", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION;
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Retro.font(16));
        label.setForeground(Retro.AMBER);
        return label;
    }

    private static void styleMenu(JMenu menu) {
        menu.setFont(Retro.font(13));
        menu.setForeground(Retro.AMBER);
        menu.setOpaque(true);
        menu.setBackground(Retro.FRAME_DARK);
        for (int i = 0; i < menu.getItemCount(); i++) {
            JMenuItem item = menu.getItem(i);
            if (item == null) {
                continue;
            }
            item.setFont(Retro.font(13));
            item.setBackground(Retro.BG);
            item.setForeground(Retro.INK);
            item.setOpaque(true);
        }
    }

    private static JMenuItem item(String label, Runnable action) {
        JMenuItem item = new JMenuItem(label);
        item.addActionListener(event -> action.run());
        return item;
    }

    private static JFileChooser chooser(String description) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(description, "ser"));
        return chooser;
    }
}
