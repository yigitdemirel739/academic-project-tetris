package tetris.model;

import java.awt.Color;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * The playfield as a list of rows. A cleared line is removed, and a new empty
 * row is inserted at the top so everything above the gap drops down.
 */
public final class Board implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final int WIDTH = 10;
    public static final int HEIGHT = 20;

    private final List<List<Color>> rows = new ArrayList<>();

    public Board() {
        clear();
    }

    public void clear() {
        rows.clear();
        for (int row = 0; row < HEIGHT; row++) {
            rows.add(emptyRow());
        }
    }

    public Color get(int row, int col) {
        return rows.get(row).get(col);
    }

    public void set(int row, int col, Color color) {
        rows.get(row).set(col, color);
    }

    public void fillRow(int row, Color color) {
        for (int col = 0; col < WIDTH; col++) {
            set(row, col, color);
        }
    }

    public int[] fullRows() {
        List<Integer> found = new ArrayList<>();
        for (int row = 0; row < rows.size(); row++) {
            if (isFull(rows.get(row))) {
                found.add(row);
            }
        }
        int[] rows = new int[found.size()];
        for (int i = 0; i < found.size(); i++) {
            rows[i] = found.get(i);
        }
        return rows;
    }

    /** @return how many full rows were removed */
    public int clearFullRows() {
        int removed = 0;
        for (int row = rows.size() - 1; row >= 0; row--) {
            if (isFull(rows.get(row))) {
                rows.remove(row);
                removed++;
            }
        }
        while (rows.size() < HEIGHT) {
            rows.add(0, emptyRow());
        }
        return removed;
    }

    private static boolean isFull(List<Color> row) {
        for (Color color : row) {
            if (color == null) {
                return false;
            }
        }
        return true;
    }

    private static List<Color> emptyRow() {
        List<Color> row = new ArrayList<>();
        for (int col = 0; col < WIDTH; col++) {
            row.add(null);
        }
        return row;
    }
}
/*Board java düpedüz olarak oyundaki 10x20 lik boardı olusturur */

