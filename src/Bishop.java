/**
 * Represents a Bishop chess piece.
 */
public class Bishop extends Piece {

    public Bishop(String color, int row, int col) {
        super(Type.BISHOP, color, row, col);
    }

    @Override
    public boolean isValidMove(GameBoard board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - row);
        int colDiff = Math.abs(toCol - col);
        if (rowDiff != colDiff || rowDiff == 0) {
            return false;
        }
        return board.isPathClear(row, col, toRow, toCol);
    }

    @Override
    public Piece copy() {
        Bishop copy = new Bishop(color, row, col);
        copy.setHasMoved(hasMoved);
        return copy;
    }
}
