package tetris.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;
import tetris.model.Board;
import tetris.model.Cell;
import tetris.model.TetrisGame;

/** The playfield, the falling piece and the landing outline, one block per cell. */
public final class BoardPanel extends JPanel {
    public static final int CELL = 28;
    private static final int PAD = 14;

    private static final int FLASH_FRAMES = 3;
    private static final int BURST_FRAMES = 14;

    private TetrisGame game;
    private final Random random = new Random();
    private final List<Shard> shards = new ArrayList<>();
    private boolean[] exploding = new boolean[Board.HEIGHT];
    private int frame;
    private Runnable onExplosionDone;
    private final Timer explosion = new Timer(28, event -> advanceExplosion());

    public BoardPanel(TetrisGame game) {
        this.game = game;
        setPreferredSize(new Dimension(Board.WIDTH * CELL + PAD * 2, Board.HEIGHT * CELL + PAD * 2));
        setBackground(Retro.FRAME_DARK);
    }

    /** Flashes the full rows, bursts the blocks, then runs done on the swing thread. */
    public void explode(int[] rows, Runnable done) {
        cancelExplosion();
        exploding = new boolean[Board.HEIGHT];
        shards.clear();
        frame = 0;
        onExplosionDone = done;
        for (int row : rows) {
            if (row < 0 || row >= Board.HEIGHT) {
                continue;
            }
            exploding[row] = true;
            for (int col = 0; col < Board.WIDTH; col++) {
                Color color = game.colorAt(row, col);
                if (color == null) {
                    continue;
                }
                for (int piece = 0; piece < 5; piece++) {
                    float speed = 3.4f + random.nextFloat() * 4.2f;
                    double angle = -Math.PI * (0.05 + random.nextDouble() * 0.9);
                    shards.add(new Shard(
                            col * CELL + 4 + random.nextInt(14),
                            row * CELL + 4 + random.nextInt(12),
                            (float) (Math.cos(angle) * speed),
                            (float) (Math.sin(angle) * speed) - 1.2f,
                            6 + random.nextInt(7),
                            piece == 0 ? Color.WHITE : piece == 1 ? Retro.AMBER : color));
                }
            }
        }
        explosion.start();
        repaint();
    }

    public void cancelExplosion() {
        explosion.stop();
        shards.clear();
        exploding = new boolean[Board.HEIGHT];
        onExplosionDone = null;
        frame = 0;
    }

    public void setExplosionPaused(boolean paused) {
        if (onExplosionDone == null) {
            return;
        }
        if (paused) {
            explosion.stop();
        } else if (!explosion.isRunning()) {
            explosion.start();
        }
    }

    private void advanceExplosion() {
        if (onExplosionDone == null) {
            explosion.stop();
            return;
        }
        frame++;
        for (Shard shard : shards) {
            shard.x += shard.vx;
            shard.y += shard.vy;
            shard.vy += 0.22f;
        }
        repaint();
        if (frame >= FLASH_FRAMES + BURST_FRAMES) {
            explosion.stop();
            Runnable done = onExplosionDone;
            shards.clear();
            exploding = new boolean[Board.HEIGHT];
            onExplosionDone = null;
            if (done != null) {
                done.run();
            }
        }
    }

    public void setGame(TetrisGame game) {
        this.game = game;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setColor(Retro.FRAME);
        g.fillRect(6, 6, getWidth() - 12, getHeight() - 12);
        g.setColor(Retro.WELL);
        g.fillRect(PAD - 4, PAD - 4, Board.WIDTH * CELL + 8, Board.HEIGHT * CELL + 8);
        g.translate(PAD, PAD);
        for (int row = 0; row < Board.HEIGHT; row++) {
            for (int col = 0; col < Board.WIDTH; col++) {
                paintWell(g, col, row);
                Color color = game.colorAt(row, col);
                if (color == null || exploding[row]) {
                    continue;
                }
                Retro.block(g, col * CELL, row * CELL, CELL - 1, color);
            }
        }
        if (frame < FLASH_FRAMES) {
            for (int row = 0; row < Board.HEIGHT; row++) {
                if (!exploding[row]) {
                    continue;
                }
                for (int col = 0; col < Board.WIDTH; col++) {
                    Color color = game.colorAt(row, col);
                    if (color != null) {
                        Retro.block(g, col * CELL, row * CELL, CELL - 1, frame % 2 == 0 ? Color.WHITE : Retro.AMBER);
                    }
                }
            }
        }
        if (frame >= FLASH_FRAMES) {
            int alpha = Math.max(0, 255 - (frame - FLASH_FRAMES) * 18);
            for (Shard shard : shards) {
                g.setColor(new Color(shard.color.getRed(), shard.color.getGreen(), shard.color.getBlue(), alpha));
                g.fillRect(Math.round(shard.x), Math.round(shard.y), shard.size, shard.size);
            }
        }
        for (Cell cell : game.ghostCells()) {
            Retro.outline(g, cell.col() * CELL, cell.row() * CELL, CELL - 1, game.currentShape().color());
        }
        if (game.currentShape() != null && (game.inProgress() || game.gameOver())) {
            for (Cell cell : game.currentCells()) {
                if (cell.row() >= 0) {
                    Retro.block(g, cell.col() * CELL, cell.row() * CELL, CELL - 1, game.currentShape().color());
                }
            }
        }
        if (game.paused()) {
            banner(g, "PAUSED");
        } else if (game.gameOver()) {
            banner(g, "GAME OVER");
        }
        g.translate(-PAD, -PAD);
        Retro.scanlines(g, getWidth(), getHeight());
    }

    private static void paintWell(Graphics2D g, int col, int row) {
        int x = col * CELL;
        int y = row * CELL;
        g.setColor(new Color(18, 16, 36));
        g.fillRect(x, y, CELL - 1, CELL - 1);
        g.setColor(new Color(36, 32, 58));
        g.fillRect(x + CELL / 2 - 1, y + CELL / 2 - 1, 2, 2);
    }

    private static void banner(Graphics2D g, String text) {
        int width = Board.WIDTH * CELL;
        int y = Board.HEIGHT * CELL / 2 - 28;
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(8, y, width - 16, 56);
        g.setColor(Retro.AMBER);
        g.drawRect(8, y, width - 16, 56);
        g.setFont(Retro.font(22));
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (width - textWidth) / 2, y + 36);
    }

    private static final class Shard {
        private float x;
        private float y;
        private float vx;
        private float vy;
        private final int size;
        private final Color color;

        private Shard(float x, float y, float vx, float vy, int size, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.size = size;
            this.color = color;
        }
    }
}
