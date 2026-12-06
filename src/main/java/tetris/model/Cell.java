package tetris.model;

import java.io.Serial;
import java.io.Serializable;

/** One square of a piece, relative to the piece origin or absolute on the board. */
public record Cell(int row, int col) implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
}
