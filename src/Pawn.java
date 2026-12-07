/**
 * Represents a Pawn chess piece.
 */
public class Pawn extends Piece {

    public Pawn(String color, int row, int col) {
        super(Type.PAWN, color, row, col);
    }

    @Override
    public boolean isValidMove(GameBoard board, int toRow, int toCol) {
        int direction = color.equals("white") ? 1 : -1;
        int startRow = color.equals("white") ? 1 : 6;

        int rowDiff = toRow - row;
        int colDiff = Math.abs(toCol - col);

        Piece target = board.getPiece(toRow, toCol);

        // Single step forward
        if (colDiff == 0 && rowDiff == direction && target == null) {
            return true;
        }

        // Double step from starting position
        if (colDiff == 0 && row == startRow && rowDiff == 2 * direction) {
            int middleRow = row + direction;
            if (board.getPiece(middleRow, col) == null && target == null) {
                return true;
            }
        }

        // Diagonal capture (normal or en passant)
        if (colDiff == 1 && rowDiff == direction) {
            if (target != null && !target.getColor().equals(color)) {
                return true;
            }
            if (board.isEnPassantTarget(toRow, toCol)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canAttack(GameBoard board, int toRow, int toCol) {
        int direction = color.equals("white") ? 1 : -1;
        return (toRow - row) == direction && Math.abs(toCol - col) == 1;
    }

    @Override
    public Piece copy() {
        Pawn copy = new Pawn(color, row, col);
        copy.setHasMoved(hasMoved);
        return copy;
    }
}
