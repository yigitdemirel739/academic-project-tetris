package tetris.model;

import java.awt.Color;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A tetromino, or a shape made in the designer.
 * Rotations are stored already normalized so the top-left of each one sits at (0, 0).
 */
public final class Shape implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final Color color;
    private final boolean classic;
    private final List<List<Cell>> rotations;

    private Shape(String name, Color color, boolean classic, List<List<Cell>> rotations) {
        this.name = name;
        this.color = color;
        this.classic = classic;
        this.rotations = rotations;
    }

    public static Shape create(String name, Color color, Collection<Cell> cells, boolean classic) {
        return new Shape(name, color, classic, allRotations(cells));
    }

    public String name() {
        return name;
    }

    public Color color() {
        return color;
    }

    public boolean classic() {
        return classic;
    }

    public int rotationCount() {
        return rotations.size();
    }

    public List<Cell> cells(int rotation) {
        int index = Math.floorMod(rotation, rotations.size());
        return rotations.get(index);
    }

    public int width(int rotation) {
        int max = 0;
        for (Cell cell : cells(rotation)) {
            max = Math.max(max, cell.col());
        }
        return max + 1;
    }

    public List<List<Cell>> rotations() {
        return rotations;
    }

    /** Four clockwise turns. Each turn is shifted so its smallest row and column are 0. */
    public static List<List<Cell>> allRotations(Collection<Cell> cells) {
        List<Cell> current = normalize(cells);
        List<List<Cell>> result = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            result.add(current);
            current = normalize(rotateClockwise(current));
        }
        return result;
    }

    public static List<Cell> normalize(Collection<Cell> cells) {
        int minRow = Integer.MAX_VALUE;
        int minCol = Integer.MAX_VALUE;
        for (Cell cell : cells) {
            minRow = Math.min(minRow, cell.row());
            minCol = Math.min(minCol, cell.col());
        }
        List<Cell> shifted = new ArrayList<>();
        for (Cell cell : cells) {
            shifted.add(new Cell(cell.row() - minRow, cell.col() - minCol));
        }
        return List.copyOf(shifted);
    }

    public static List<Cell> rotateClockwise(Collection<Cell> cells) {
        List<Cell> turned = new ArrayList<>();
        for (Cell cell : cells) {
            turned.add(new Cell(cell.col(), -cell.row()));
        }
        return turned;
    }

    /** Side-by-side counts. A corner touch does not. */
    public static boolean connectedBySides(Collection<Cell> cells) {
        if (cells.isEmpty()) {
            return false;
        }
        Set<Cell> remaining = new HashSet<>(cells);
        ArrayDeque<Cell> work = new ArrayDeque<>();
        Cell start = remaining.iterator().next();
        work.add(start);
        remaining.remove(start);
        while (!work.isEmpty()) {
            Cell cell = work.removeFirst();
            Cell[] neighbours = {
                    new Cell(cell.row() + 1, cell.col()),
                    new Cell(cell.row() - 1, cell.col()),
                    new Cell(cell.row(), cell.col() + 1),
                    new Cell(cell.row(), cell.col() - 1)
            };
            for (Cell neighbour : neighbours) {
                if (remaining.remove(neighbour)) {
                    work.add(neighbour);
                }
            }
        }
        return remaining.isEmpty();
    }

    public static boolean sameGeometry(Shape left, Shape right) {
        Set<Set<Cell>> known = new HashSet<>();
        for (List<Cell> rotation : left.rotations) {
            known.add(new HashSet<>(rotation));
        }
        for (List<Cell> rotation : right.rotations) {
            if (known.contains(new HashSet<>(rotation))) {
                return true;
            }
        }
        return false;
    }
}
