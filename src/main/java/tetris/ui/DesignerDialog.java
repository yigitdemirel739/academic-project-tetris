package tetris.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import tetris.Storage;
import tetris.model.Cell;
import tetris.model.Shape;
import tetris.model.TetrisGame;

/**
 * A 5 by 5 grid where the player turns cells on or off, names the shape and picks a color.
 * Export and import use a serialized list of shapes.
 */
public final class DesignerDialog extends JDialog {
    private static final int GRID = 5;

    private final TetrisGame game;
    private final DesignGrid grid = new DesignGrid();
    private final JTextField nameField = new JTextField(12);
    private final JButton colorButton = new JButton("Color");
    private final JLabel status = new JLabel(" ");
    private final DefaultListModel<String> designed = new DefaultListModel<>();
    private Color color = Color.CYAN;

    public DesignerDialog(java.awt.Frame owner, TetrisGame game) {
        super(owner, "Piece designer", true);
        this.game = game;
        colorButton.setBackground(color);
        setLayout(new BorderLayout(8, 8));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(grid, BorderLayout.CENTER);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(colorButton);
        form.add(button("Add", this::addShape));
        form.add(button("Clear", grid::clear));
        center.add(form, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JList<String> list = new JList<>(designed);
        refreshList();
        JPanel side = new JPanel(new BorderLayout(4, 4));
        side.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));
        side.add(new JLabel("Designed shapes"), BorderLayout.NORTH);
        side.add(new JScrollPane(list), BorderLayout.CENTER);
        JPanel sideButtons = new JPanel(new GridLayout(0, 1, 4, 4));
        sideButtons.add(button("Remove", () -> removeSelected(list)));
        sideButtons.add(button("Export", this::exportShapes));
        sideButtons.add(button("Import", this::importShapes));
        side.add(sideButtons, BorderLayout.SOUTH);
        add(side, BorderLayout.EAST);

        status.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        add(status, BorderLayout.SOUTH);

        colorButton.addActionListener(event -> {
            Color chosen = JColorChooser.showDialog(this, "Piece color", color);
            if (chosen != null) {
                color = chosen;
                colorButton.setBackground(color);
                grid.setPaint(color);
            }
        });

        pack();
        setLocationRelativeTo(owner);
        dress(getContentPane());
    }

    private void dress(java.awt.Component component) {
        if (component instanceof JPanel panel && panel != grid) {
            panel.setBackground(Retro.BG);
        }
        if (component instanceof JLabel label) {
            label.setForeground(Retro.AMBER);
            label.setFont(Retro.font(13));
        }
        if (component instanceof JButton button && button != colorButton) {
            button.setBackground(Retro.FRAME_DARK);
            button.setForeground(Retro.INK);
            button.setFont(Retro.font(13));
            button.setOpaque(true);
        }
        if (component instanceof javax.swing.JTextField field) {
            field.setBackground(Retro.WELL);
            field.setForeground(Retro.INK);
            field.setCaretColor(Retro.AMBER);
            field.setFont(Retro.font(13));
        }
        if (component instanceof JList<?> list) {
            list.setBackground(Retro.WELL);
            list.setForeground(Retro.INK);
            list.setFont(Retro.font(13));
        }
        if (component instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                dress(child);
            }
        }
    }

    private void addShape() {
        String reason = game.addShape(nameField.getText(), color, grid.cells());
        status.setText(reason == null ? "Added " + nameField.getText().trim() + "." : reason);
        if (reason == null) {
            nameField.setText("");
            grid.clear();
            refreshList();
        }
    }

    private void removeSelected(JList<String> list) {
        String name = list.getSelectedValue();
        if (name == null) {
            status.setText("Select a designed shape first.");
            return;
        }
        String reason = game.removeShape(name);
        status.setText(reason == null ? "Removed " + name + "." : reason);
        refreshList();
    }

    private void exportShapes() {
        JFileChooser chooser = chooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Storage.save(new ArrayList<>(game.library().customs()), serPath(chooser.getSelectedFile()));
            status.setText("Exported the designed shapes.");
        } catch (Exception ex) {
            status.setText("The file could not be written. The shapes in the game were kept.");
        }
    }

    private void importShapes() {
        JFileChooser chooser = chooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Object value = Storage.load(chooser.getSelectedFile().toPath());
            if (!(value instanceof List<?> list)) {
                status.setText("The file could not be read. Existing shapes were kept.");
                return;
            }
            List<Shape> shapes = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Shape shape) {
                    shapes.add(shape);
                }
            }
            TetrisGame.ImportReport report = game.importShapes(shapes);
            refreshList();
            if (report.skipped().isEmpty()) {
                status.setText("Imported " + report.added() + " shape(s).");
            } else {
                status.setText("Imported " + report.added() + ", skipped " + report.skipped().size()
                        + ". " + report.skipped().get(0));
            }
        } catch (Exception ex) {
            status.setText("The file could not be read. Existing shapes were kept.");
        }
    }

    private void refreshList() {
        designed.clear();
        for (Shape shape : game.library().customs()) {
            designed.addElement(shape.name());
        }
    }

    private static JButton button(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> action.run());
        return button;
    }

    private static java.nio.file.Path serPath(java.io.File file) {
        if (file.getName().toLowerCase().endsWith(".ser")) {
            return file.toPath();
        }
        return file.toPath().resolveSibling(file.getName() + ".ser");
    }

    private static JFileChooser chooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Tetris shapes", "ser"));
        return chooser;
    }

    private final class DesignGrid extends JPanel {
        private final boolean[][] on = new boolean[GRID][GRID];
        private Color paint = Color.CYAN;

        private DesignGrid() {
            setPreferredSize(new Dimension(GRID * 36, GRID * 36));
            setBackground(Retro.WELL);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    int col = event.getX() / 36;
                    int row = event.getY() / 36;
                    if (row >= 0 && row < GRID && col >= 0 && col < GRID) {
                        on[row][col] = !on[row][col];
                        repaint();
                    }
                }
            });
        }

        private void setPaint(Color paint) {
            this.paint = paint;
            repaint();
        }

        private void clear() {
            for (int row = 0; row < GRID; row++) {
                for (int col = 0; col < GRID; col++) {
                    on[row][col] = false;
                }
            }
            repaint();
        }

        private List<Cell> cells() {
            List<Cell> cells = new ArrayList<>();
            for (int row = 0; row < GRID; row++) {
                for (int col = 0; col < GRID; col++) {
                    if (on[row][col]) {
                        cells.add(new Cell(row, col));
                    }
                }
            }
            return cells;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            for (int row = 0; row < GRID; row++) {
                for (int col = 0; col < GRID; col++) {
                    if (on[row][col]) {
                        Retro.block(g, col * 36 + 2, row * 36 + 2, 32, paint);
                    } else {
                        g.setColor(new Color(28, 24, 48));
                        g.drawRect(col * 36 + 2, row * 36 + 2, 31, 31);
                    }
                }
            }
        }
    }
}
