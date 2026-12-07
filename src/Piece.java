/**
 * Abstract base class representing a chess piece.
 * Each specific piece type extends this class and implements its own movement rules.
 */
public abstract class Piece {

    public enum Type {
        KING('K', "♚", "♔"),
        QUEEN('Q', "♛", "♕"),
        ROOK('R', "♜", "♖"),
        BISHOP('B', "♝", "♗"),
        KNIGHT('N', "♞", "♘"),
        PAWN('P', "♟", "♙");

        private final char notation;
        private final String blackSymbol;
        private final String whiteSymbol;

        Type(char notation, String blackSymbol, String whiteSymbol) {
            this.notation = notation;
            this.blackSymbol = blackSymbol;
            this.whiteSymbol = whiteSymbol;
        }

        public char getNotation() { return notation; }
        public String getSymbol(String color) {
            return color.equals("white") ? whiteSymbol : blackSymbol;
        }
    }

    protected final Type type;
    protected final String color;
    protected int row;
    protected int col;
    protected boolean hasMoved = false;

    public Piece(Type type, String color, int row, int col) {
        this.type = type;
        this.color = color;
        this.row = row;
        this.col = col;
    }

    public Type getType() { return type; }
    public String getColor() { return color; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean hasMoved() { return hasMoved; }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
        this.hasMoved = true;
    }

    /**
     * Updates coordinates without modifying hasMoved (used for move simulation).
     */
    void setPositionRaw(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public void setHasMoved(boolean moved) {
        this.hasMoved = moved;
    }

    public String getSymbol() {
        return type.getSymbol(color);
    }

    public char getNotation() {
        return type.getNotation();
    }

    /**
     * Checks if this piece can legally move to (toRow, toCol) on the given board,
     * ignoring whether the move leaves the player's own king in check.
     */
    public abstract boolean isValidMove(GameBoard board, int toRow, int toCol);

    /**
     * Checks if this piece attacks the square (toRow, toCol).
     * Defaults to isValidMove; overridden by pieces whose attack pattern differs
     * from their normal movement (e.g., Pawn and King).
     */
    public boolean canAttack(GameBoard board, int toRow, int toCol) {
        return isValidMove(board, toRow, toCol);
    }

    /**
     * Creates a copy of this piece.
     */
    public abstract Piece copy();

    @Override
    public String toString() {
        return color + " " + type + " at (" + row + "," + col + ")";
    }
}
