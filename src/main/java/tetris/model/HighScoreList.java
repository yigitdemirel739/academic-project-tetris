package tetris.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** The best results. A score of zero is never stored, and only the top ten stay. */
public final class HighScoreList implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final int LIMIT = 10;

    private final List<HighScore> scores = new ArrayList<>();

    public List<HighScore> scores() {
        return List.copyOf(scores);
    }

    public boolean qualifies(int score) {
        if (score <= 0) {
            return false;
        }
        if (scores.size() < LIMIT) {
            return true;
        }
        return score >= scores.get(scores.size() - 1).score();
    }

    public void add(HighScore score) {
        if (!qualifies(score.score())) {
            return;
        }
        scores.add(score);
        scores.sort(Comparator.comparingInt(HighScore::score).reversed()
                .thenComparing(Comparator.comparingInt(HighScore::lines).reversed()));
        while (scores.size() > LIMIT) {
            scores.remove(scores.size() - 1);
        }
    }
}
