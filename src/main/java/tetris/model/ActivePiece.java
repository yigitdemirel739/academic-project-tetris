package tetris.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** The piece that is falling: which shape, which turn, and where its origin sits. */
public final class ActivePiece implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String shapeName;
    private final int rotation;
    private final int row;
    private final int col;

    public ActivePiece(String shapeName, int rotation, int row, int col) {
        this.shapeName = shapeName;
        this.rotation = rotation;
        this.row = row;
        this.col = col;
    }

    public String shapeName() {
        return shapeName;
    }

    public int rotation() {
        return rotation;
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public ActivePiece moved(int dRow, int dCol) {
        return new ActivePiece(shapeName, rotation, row + dRow, col + dCol);
    }
    /* Basiaclly we have to use xyz cordinate system here
    moved(1, 0) "bir satır aşağı", 
    moved(0, -1) "bir sütun sola", 
    moved(0, 1) "bir sütun sağa" demek. Nesne immutable, yani mevcut parçayı değiştirmez, hareket edilmiş yeni bir kopya döndürür. Bu sayede oyun önce yeni konumu dener, sorun yoksa kabul eder.*/

    public ActivePiece turned() {
        return new ActivePiece(shapeName, rotation + 1, row, col);
    }

    public List<Cell> absoluteCells(Shape shape) {
        List<Cell> cells = new ArrayList<>();
        for (Cell cell : shape.cells(rotation)) {
            cells.add(new Cell(row + cell.row(), col + cell.col()));
        }
        return cells;
    }
    /* why we need cells ? because when we said going 1 block left
    or going 1 block down system cannot understand how can we go down (which size)
    we just deterine 1cell = 1 block (from board)
    from board we have column and rows and each box have exact 1 coordinate for example
    cell (5,12) means --> 5th row and 12 column this how we determine the location of cells 
    and this is how we can determine the each movement.

    ----------------------------------------------------------------------------------------
    
    Shape hücreleri parçanın kendi köşesine göre tutar (örneğin (0,1)). 
    Buraya parçanın row ve col değeri eklenince tahtadaki gerçek koordinat çıkar. 
    Parça aşağı gidince row artıyor, hücrelerin hepsi birlikte aşağı kayıyor.*/
}
/*
cd ~/Desktop/PROGPROJ
mvn exec:java 
*/