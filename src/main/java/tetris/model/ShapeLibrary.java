package tetris.model;

import java.awt.Color;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * The seven classic pieces first, then anything designed later.
 * LinkedHashMap keeps that order.
 */
public final class ShapeLibrary implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final LinkedHashMap<String, Shape> shapes = new LinkedHashMap<>();

    public static ShapeLibrary withClassics() {
        ShapeLibrary library = new ShapeLibrary();
        library.addClassic("I", new Color(0, 240, 240), List.of(new Cell(0, 0), new Cell(0, 1), new Cell(0, 2), new Cell(0, 3)));
        library.addClassic("O", new Color(240, 240, 0), List.of(new Cell(0, 0), new Cell(0, 1), new Cell(1, 0), new Cell(1, 1)));
        library.addClassic("T", new Color(160, 0, 240), List.of(new Cell(0, 1), new Cell(1, 0), new Cell(1, 1), new Cell(1, 2)));
        library.addClassic("S", new Color(0, 240, 0), List.of(new Cell(0, 1), new Cell(0, 2), new Cell(1, 0), new Cell(1, 1)));
        library.addClassic("Z", new Color(240, 0, 0), List.of(new Cell(0, 0), new Cell(0, 1), new Cell(1, 1), new Cell(1, 2)));
        library.addClassic("J", new Color(0, 0, 240), List.of(new Cell(0, 0), new Cell(1, 0), new Cell(1, 1), new Cell(1, 2)));
        library.addClassic("L", new Color(240, 160, 0), List.of(new Cell(0, 2), new Cell(1, 0), new Cell(1, 1), new Cell(1, 2)));
        return library;
    }

    private void addClassic(String name, Color color, List<Cell> cells) {
        shapes.put(name, Shape.create(name, color, cells, true));
    }

    public Shape get(String name) {
        return shapes.get(name);
    }

    public boolean contains(String name) {
        return shapes.containsKey(name);
    }

    public List<String> names() {
        return List.copyOf(shapes.keySet());
    }

    public Collection<Shape> all() {
        return List.copyOf(shapes.values());
    }

    public List<Shape> customs() {
        List<Shape> designed = new ArrayList<>();
        for (Shape shape : shapes.values()) {
            if (!shape.classic()) {
                designed.add(shape);
            }
        }
        return designed;
    }

    /**
     * @return null when the shape was added, otherwise the reason it was rejected
     */
    public String tryAdd(String name, Color color, Collection<Cell> cells) {
        String reason = rejectionReason(name, color, cells);
        if (reason != null) {
            return reason;
        }
        shapes.put(name.trim(), Shape.create(name.trim(), color, cells, false));
        return null;
    }

    public String rejectionReason(String name, Color color, Collection<Cell> cells) {
        if (name == null || name.isBlank()) {
            return "The shape needs a name.";
        }
        if (color == null) {
            return "The shape needs a color.";
        }
        String trimmed = name.trim();
        if (shapes.containsKey(trimmed)) {
            return "A piece with this name already exists.";
        }
        if (cells == null || cells.isEmpty()) {
            return "The shape is empty.";
        }
        if (new HashSet<>(cells).size() != cells.size()) {
            return "The same cell was used twice.";
        }
        if (!Shape.connectedBySides(cells)) {
            return "Cells must share a side. Touching only at a corner does not count.";
        }
        Shape candidate = Shape.create(trimmed, color, cells, false);
        for (Shape existing : shapes.values()) {
            if (Shape.sameGeometry(candidate, existing)) {
                return "This shape is a copy of " + existing.name() + ".";
            }
        }
        return null;
    }

    /** @return null when removed, otherwise why it was kept */
    public String removeCustom(String name) {
        Shape shape = shapes.get(name);
        if (shape == null) {
            return "That shape is not in the game.";
        }
        if (shape.classic()) {
            return "The original seven pieces cannot be removed.";
        }
        shapes.remove(name);
        return null;
    }
}
