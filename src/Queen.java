/**
 * Represents a Queen chess piece.
 */
public class Queen extends Piece {

    public Queen(String color, int row, int col) {
        super(Type.QUEEN, color, row, col);
    }

    @Override
    public boolean isValidMove(GameBoard board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - row);
        int colDiff = Math.abs(toCol - col);

        boolean isStraight = (row == toRow || col == toCol) && (rowDiff + colDiff > 0);
        boolean isDiagonal = (rowDiff == colDiff) && (rowDiff > 0);

        if (!isStraight && !isDiagonal) {
            return false;
        }

        return board.isPathClear(row, col, toRow, toCol);
    }

    @Override
    public Piece copy() {
        Queen copy = new Queen(color, row, col);
        copy.setHasMoved(hasMoved);
        return copy;
    }
}
