package tetris.model;

import java.io.Serial;
import java.io.Serializable;

public final class HighScore implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int score;
    private final int level;
    private final int lines;

    public HighScore(String name, int score, int level, int lines) {
        this.name = name;
        this.score = score;
        this.level = level;
        this.lines = lines;
    }

    public String name() {
        return name;
    }

    public int score() {
        return score;
    }

    public int level() {
        return level;
    }

    public int lines() {
        return lines;
    }
}
