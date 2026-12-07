/**
 * Represents a Knight chess piece.
 */
public class Knight extends Piece {

    public Knight(String color, int row, int col) {
        super(Type.KNIGHT, color, row, col);
    }

    @Override
    public boolean isValidMove(GameBoard board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - row);
        int colDiff = Math.abs(toCol - col);
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }

    @Override
    public Piece copy() {
        Knight copy = new Knight(color, row, col);
        copy.setHasMoved(hasMoved);
        return copy;
    }
}
