/**
 * Represents a Rook chess piece.
 */
public class Rook extends Piece {

    public Rook(String color, int row, int col) {
        super(Type.ROOK, color, row, col);
    }

    @Override
    public boolean isValidMove(GameBoard board, int toRow, int toCol) {
        if ((row != toRow && col != toCol) || (row == toRow && col == toCol)) {
            return false;
        }
        return board.isPathClear(row, col, toRow, toCol);
    }

    @Override
    public Piece copy() {
        Rook copy = new Rook(color, row, col);
        copy.setHasMoved(hasMoved);
        return copy;
    }
}
