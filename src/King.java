/**
 * Represents a King chess piece.
 */
public class King extends Piece {

    public King(String color, int row, int col) {
        super(Type.KING, color, row, col);
    }

    @Override
    public boolean isValidMove(GameBoard board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - row);
        int colDiff = Math.abs(toCol - col);

        // Normal king move (one square in any direction)
        if (rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0)) {
            return true;
        }

        // Castling
        if (rowDiff == 0 && colDiff == 2 && !hasMoved) {
            return board.canCastle(this, toCol);
        }

        return false;
    }

    @Override
    public boolean canAttack(GameBoard board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - row);
        int colDiff = Math.abs(toCol - col);
        return rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0);
    }

    @Override
    public Piece copy() {
        King copy = new King(color, row, col);
        copy.setHasMoved(hasMoved);
        return copy;
    }
}
