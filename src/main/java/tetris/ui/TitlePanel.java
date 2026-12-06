package tetris.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * The cabinet title screen. The choices are drawn, not a row of plain buttons.
 */
public final class TitlePanel extends JPanel {
    private static final String[] ITEMS = {"NEW GAME", "HIGH SCORES", "PIECE DESIGNER", "EXIT"};
    private static final String[][] LOGO = {
            {"11111", "00100", "00100", "00100", "00100"},
            {"11111", "10000", "11110", "10000", "11111"},
            {"11111", "00100", "00100", "00100", "00100"},
            {"11110", "10001", "11110", "10100", "10010"},
            {"11111", "00100", "00100", "00100", "11111"},
            {"01111", "10000", "01110", "00001", "11110"}
    };
    private static final Color[] LOGO_COLORS = {
            new Color(0, 240, 240),
            new Color(240, 240, 0),
            new Color(160, 0, 240),
            new Color(0, 240, 0),
            new Color(240, 0, 0),
            new Color(0, 80, 240)
    };

    private final Runnable[] actions;
    private int selected;
    private boolean blinkOn = true;
    private int marquee;
    private final Timer ticker = new Timer(90, event -> tick());

    public TitlePanel(Runnable newGame, Runnable scores, Runnable designer, Runnable exit) {
        actions = new Runnable[] {newGame, scores, designer, exit};
        setBackground(Retro.BG);
        setPreferredSize(new Dimension(560, 640));
        setFocusable(true);
    }

    public void start() {
        if (!ticker.isRunning()) {
            ticker.start();
        }
    }

    public void stop() {
        ticker.stop();
    }

    public void move(int direction) {
        int count = ITEMS.length;
        selected = Math.floorMod(selected + direction, count);
        repaint();
    }

    public void activate() {
        actions[selected].run();
    }

    private void tick() {
        blinkOn = !blinkOn;
        marquee = (marquee + 1) % 240;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        int width = getWidth();
        int height = getHeight();
        Retro.scanlines(g, width, height);
        paintSideStack(g, 16, true);
        paintSideStack(g, width - 16 - 22, false);
        paintLogo(g, width);
        g.setFont(Retro.font(13));
        g.setColor(blinkOn ? Retro.MINT : new Color(40, 120, 80));
        String line = "1990  CABINET  EDITION";
        int lineWidth = g.getFontMetrics().stringWidth(line);
        g.drawString(line, (width - lineWidth) / 2, 188);
        g.setColor(Retro.AMBER);
        String select = "SELECT";
        g.drawString(select, (width - g.getFontMetrics().stringWidth(select)) / 2, 222);

        g.setFont(Retro.font(22));
        int y = 290;
        for (int i = 0; i < ITEMS.length; i++) {
            boolean chosen = i == selected;
            if (chosen) {
                g.setColor(new Color(255, 210, 56, blinkOn ? 255 : 90));
                g.drawString(">", width / 2 - 150, y);
                g.setColor(Retro.INK);
            } else {
                g.setColor(new Color(150, 140, 170));
            }
            g.drawString(ITEMS[i], width / 2 - 118, y);
            y += 46;
        }
        g.setFont(Retro.font(12));
        g.setColor(new Color(140, 150, 170));
        String hint = "ARROWS MOVE    ENTER STARTS";
        g.drawString(hint, (width - g.getFontMetrics().stringWidth(hint)) / 2, height - 28);
    }

    private void paintLogo(Graphics2D g, int width) {
        int cell = 12;
        int gap = 8;
        int wordWidth = LOGO.length * (5 * cell + gap) - gap;
        int x0 = (width - wordWidth) / 2;
        int y0 = 36;
        for (int letter = 0; letter < LOGO.length; letter++) {
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 5; col++) {
                    if (LOGO[letter][row].charAt(col) == '1') {
                        Retro.block(g, x0 + col * cell, y0 + row * cell, cell - 1, LOGO_COLORS[letter]);
                    }
                }
            }
            x0 += 5 * cell + gap;
        }
    }

    private void paintSideStack(Graphics2D g, int x, boolean left) {
        Color[] colors = LOGO_COLORS;
        int base = getHeight() - 64;
        for (int i = 0; i < 14; i++) {
            int wobble = ((marquee / 8) + i) % 3;
            int dx = left ? wobble : -wobble;
            Retro.block(g, x + dx, base - i * 24, 22, colors[i % colors.length]);
        }
    }
}
