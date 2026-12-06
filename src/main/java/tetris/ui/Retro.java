package tetris.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/** Shared 1990s cabinet colors and the chunky block drawing. */
public final class Retro {
    public static final Color BG = new Color(8, 4, 18);
    public static final Color WELL = new Color(12, 10, 28);
    public static final Color INK = new Color(236, 242, 214);
    public static final Color AMBER = new Color(255, 210, 56);
    public static final Color MINT = new Color(96, 255, 168);
    public static final Color FRAME = new Color(92, 48, 168);
    public static final Color FRAME_DARK = new Color(28, 12, 58);

    private Retro() {
    }

    public static Font font(int size) {
        return new Font(Font.MONOSPACED, Font.BOLD, size);
    }

    /** One playfield cell: dark edge, flat face, a short highlight. */
    public static void block(Graphics2D g, int x, int y, int size, Color color) {
        int edge = Math.max(2, size / 8);
        g.setColor(color.darker().darker());
        g.fillRect(x, y, size, size);
        g.setColor(color);
        g.fillRect(x + edge, y + edge, size - edge * 2, size - edge * 2);
        g.setColor(bright(color));
        g.fillRect(x + edge, y + edge, size - edge * 3, edge);
        g.fillRect(x + edge, y + edge, edge, size - edge * 3);
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRect(x + size - edge * 2, y + edge, edge, size - edge * 2);
        g.fillRect(x + edge, y + size - edge * 2, size - edge * 2, edge);
    }

    public static void outline(Graphics2D g, int x, int y, int size, Color color) {
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 170));
        g.drawRect(x + 1, y + 1, size - 3, size - 3);
        g.drawRect(x + 3, y + 3, size - 7, size - 7);
    }

    public static void scanlines(Graphics2D g, int width, int height) {
        g.setColor(new Color(0, 0, 0, 48));
        for (int y = 0; y < height; y += 3) {
            g.drawLine(0, y, width, y);
        }
    }

    private static Color bright(Color color) {
        int red = Math.min(255, color.getRed() + 70);
        int green = Math.min(255, color.getGreen() + 70);
        int blue = Math.min(255, color.getBlue() + 70);
        return new Color(red, green, blue);
    }
}
