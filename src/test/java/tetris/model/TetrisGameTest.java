package tetris.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import tetris.Storage;

class TetrisGameTest {
    @Test
    void pieceStopsAtTheLeftWall() {
        TetrisGame game = TetrisGame.primed(List.of("T", "O"));
        for (int i = 0; i < 10; i++) {
            game.moveLeft();
        }
        assertTrue(game.currentCells().stream().allMatch(cell -> cell.col() >= 0));
        assertTrue(game.currentCells().stream().anyMatch(cell -> cell.col() == 0));
    }

    @Test
    void rotationChangesTheCellsAndTheSquareDoesNot() {
        TetrisGame tee = TetrisGame.primed(List.of("T", "O"));
        List<Cell> before = tee.currentCells();
        tee.rotate();
        assertFalse(new HashSet<>(before).equals(new HashSet<>(tee.currentCells())));

        TetrisGame square = TetrisGame.primed(List.of("O", "T"));
        List<Cell> squareBefore = square.currentCells();
        square.rotate();
        assertEquals(new HashSet<>(squareBefore), new HashSet<>(square.currentCells()));
    }

    @Test
    void aMoveIntoAFilledCellIsIgnored() {
        TetrisGame game = TetrisGame.primed(List.of("O", "I"));
        game.board().set(0, 3, Color.GRAY);
        game.board().set(1, 3, Color.GRAY);
        List<Cell> before = game.currentCells();
        game.moveLeft();
        assertEquals(before, game.currentCells());
    }

    @Test
    void aFullRowStaysUntilTheExplosionFinishes() {
        TetrisGame game = TetrisGame.primed(List.of("I", "O"));
        int[][] seen = new int[1][];
        game.setLineClearListener(rows -> seen[0] = rows);
        game.fillRow(19);
        game.hardDrop();
        assertEquals(1, seen[0].length);
        assertEquals(19, seen[0][0]);
        assertNotNull(game.colorAt(19, 0));
        assertEquals(1, game.lines());
        assertEquals(100 + 18 * 2, game.score());
        game.finishLineClear();
        assertNull(game.colorAt(19, 0));
        assertNotNull(game.colorAt(19, 3));
        assertFalse(game.isAwaitingClear());
    }

    @Test
    void aFullRowIsClearedAndScoresAtTheCurrentLevel() {
        TetrisGame game = TetrisGame.primed(List.of("I", "O"));
        game.fillRow(19);
        game.hardDrop();
        assertEquals(1, game.lines());
        assertNull(game.colorAt(19, 0));
        assertNotNull(game.colorAt(19, 3));
        assertEquals(100 + 18 * 2, game.score());
        assertEquals(1, game.level());
    }

    @Test
    void tenLinesRaiseTheLevel() {
        List<String> upcoming = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            upcoming.add("I");
        }
        TetrisGame game = TetrisGame.primed(upcoming);
        for (int n = 0; n < 10; n++) {
            for (int col = 0; col < Board.WIDTH; col++) {
                if (col < 3 || col > 6) {
                    game.board().set(19, col, Color.GRAY);
                }
            }
            game.hardDrop();
        }
        assertEquals(10, game.lines());
        assertEquals(2, game.level());
        assertEquals(10 * (100 + 19 * 2), game.score());
    }

    @Test
    void hardDropAddsTwoPointsPerRowAndGravityAddsNone() {
        TetrisGame game = TetrisGame.primed(List.of("O", "I"));
        game.tick();
        assertEquals(0, game.score());
        game.hardDrop();
        assertEquals(17 * 2, game.score());
        assertNotNull(game.colorAt(19, 4));
    }

    @Test
    void softDropAddsOnePointPerRow() {
        TetrisGame game = TetrisGame.primed(List.of("O", "I"));
        game.moveDown();
        assertEquals(1, game.score());
        assertEquals(1, game.currentCells().get(0).row());
    }

    @Test
    void aPausedGameDoesNotMove() {
        TetrisGame game = TetrisGame.primed(List.of("T", "O"));
        game.setPaused(true);
        List<Cell> before = game.currentCells();
        game.moveLeft();
        game.moveDown();
        game.rotate();
        game.tick();
        assertEquals(before, game.currentCells());
    }

    @Test
    void spawningIntoAFullBoardEndsTheGameWithoutWritingThePiece() {
        TetrisGame game = TetrisGame.primed(List.of("O", "T"));
        for (int row = 0; row < Board.HEIGHT; row++) {
            game.fillRow(row);
        }
        game.spawnNextForTest();
        assertTrue(game.gameOver());
        assertEquals(Color.GRAY, game.colorAt(0, 0));
    }

    @Test
    void aConnectedShapeIsAcceptedAndACopyOrADiagonalIsRejected() {
        TetrisGame game = TetrisGame.primed(List.of("O", "I"));
        assertNull(game.addShape("Bar", Color.PINK, List.of(new Cell(2, 1), new Cell(2, 2), new Cell(2, 3))));
        assertNotNull(game.addShape("Second I", Color.WHITE, List.of(new Cell(0, 0), new Cell(0, 1), new Cell(0, 2), new Cell(0, 3))));
        assertNotNull(game.addShape("Diagonal", Color.WHITE, List.of(new Cell(0, 0), new Cell(1, 1))));
        assertNotNull(game.removeShape("I"));
        assertNull(game.removeShape("Bar"));
    }

    @Test
    void aNewShapeDoesNotReplaceThePieceThatIsAlreadyWaiting() {
        TetrisGame game = TetrisGame.primed(List.of("T", "O", "I"));
        game.addShape("Bar", Color.PINK, List.of(new Cell(0, 0), new Cell(0, 1), new Cell(0, 2)));
        assertEquals("O", game.nextShape().name());
    }

    @Test
    void aSavedGameComesBackWithTheSameBoardAndScore() throws Exception {
        TetrisGame game = TetrisGame.primed(List.of("O", "T"));
        game.moveLeft();
        game.hardDrop();
        Path file = Files.createTempFile("tetris", ".ser");
        Storage.save(game, file);
        TetrisGame loaded = (TetrisGame) Storage.load(file);
        assertEquals(game.score(), loaded.score());
        assertEquals(game.colorAt(19, 3), loaded.colorAt(19, 3));
        assertEquals(game.nextShape().name(), loaded.nextShape().name());
    }

    @Test
    void aScoreOfZeroIsNotStoredAndTheListKeepsTen() {
        HighScoreList list = new HighScoreList();
        assertFalse(list.qualifies(0));
        list.add(new HighScore("Nobody", 0, 1, 0));
        assertTrue(list.scores().isEmpty());
        for (int i = 1; i <= 12; i++) {
            list.add(new HighScore("P" + i, i * 10, 1, i));
        }
        assertEquals(10, list.scores().size());
        assertEquals(120, list.scores().get(0).score());
        assertEquals(30, list.scores().get(9).score());
    }

    @Test
    void importSkipsABrokenShapeAndKeepsTheOnesThatPass() {
        TetrisGame game = TetrisGame.primed(List.of("O", "I"));
        Shape good = Shape.create("Bar", Color.PINK, List.of(new Cell(0, 0), new Cell(0, 1), new Cell(0, 2)), false);
        Shape diagonal = Shape.create("Diagonal", Color.WHITE, List.of(new Cell(0, 0), new Cell(1, 1)), false);
        TetrisGame.ImportReport report = game.importShapes(new ArrayList<>(List.of(good, diagonal)));
        assertEquals(1, report.added());
        assertEquals(1, report.skipped().size());
        assertTrue(game.library().contains("Bar"));
        assertFalse(game.library().contains("Diagonal"));
    }
}
