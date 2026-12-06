package tetris.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import tetris.model.Cell;
import tetris.model.Shape;

/** The piece that will fall next, drawn with the same blocks as the well. */
public final class NextPanel extends JPanel {
    private static final int CELL = 22;

    private Shape shape;

    public NextPanel() {
        setPreferredSize(new Dimension(5 * CELL + 16, 4 * CELL + 16));
        setMaximumSize(getPreferredSize());
        setBackground(Retro.WELL);
    }

    public void show(Shape shape) {
        this.shape = shape;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setColor(Retro.FRAME);
        g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        if (shape == null) {
            return;
        }
        for (Cell cell : shape.cells(0)) {
            Retro.block(g, 8 + cell.col() * CELL, 8 + cell.row() * CELL, CELL - 1, shape.color());
        }
    }
}
