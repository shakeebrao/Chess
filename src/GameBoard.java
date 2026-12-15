import java.util.ArrayList;
import java.util.List;

/**
 * Represents the chess game board and coordinates game state, turns,
 * check/checkmate detection, and special rules while delegating
 * piece-specific movement rules to each Piece subclass.
 */
public class GameBoard {

    private Piece[][] board = new Piece[8][8];
    private String currentTurn = "white";
    private List<MoveRecord> moveHistory = new ArrayList<>();

    // For en passant tracking
    private int enPassantTargetRow = -1;
    private int enPassantTargetCol = -1;

    // FEN move counters
    private int halfMoveClock = 0;   // Plies since last pawn move or capture
    private int fullMoveNumber = 1;  // Starts at 1, increments after Black's move

    public GameBoard() {
        initializeBoard();
    }

    /**
     * Sets up the initial chess position using concrete Piece subclasses.
     */
    private void initializeBoard() {
        // White pieces (row 0 and 1)
        board[0][0] = new Rook("white", 0, 0);
        board[0][1] = new Knight("white", 0, 1);
        board[0][2] = new Bishop("white", 0, 2);
        board[0][3] = new Queen("white", 0, 3);
        board[0][4] = new King("white", 0, 4);
        board[0][5] = new Bishop("white", 0, 5);
        board[0][6] = new Knight("white", 0, 6);
        board[0][7] = new Rook("white", 0, 7);

        for (int col = 0; col < 8; col++) {
            board[1][col] = new Pawn("white", 1, col);
        }

        // Black pieces (row 6 and 7)
        board[7][0] = new Rook("black", 7, 0);
        board[7][1] = new Knight("black", 7, 1);
        board[7][2] = new Bishop("black", 7, 2);
        board[7][3] = new Queen("black", 7, 3);
        board[7][4] = new King("black", 7, 4);
        board[7][5] = new Bishop("black", 7, 5);
        board[7][6] = new Knight("black", 7, 6);
        board[7][7] = new Rook("black", 7, 7);

        for (int col = 0; col < 8; col++) {
            board[6][col] = new Pawn("black", 6, col);
        }
    }

    public Piece getPiece(int row, int col) {
        if (!isValidSquare(row, col)) return null;
        return board[row][col];
    }

    public String getCurrentTurn() {
        return currentTurn;
    }

    public int getHalfMoveClock() {
        return halfMoveClock;
    }

    public int getFullMoveNumber() {
        return fullMoveNumber;
    }

    public boolean isEnPassantTarget(int row, int col) {
        return row == enPassantTargetRow && col == enPassantTargetCol;
    }

    /**
     * Returns true if moving from (fromRow, fromCol) to (toRow, toCol)
     * is a legal pawn promotion move for the current player.
     */
    public boolean isPromotionMove(int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = getPiece(fromRow, fromCol);
        if (!(piece instanceof Pawn)) return false;
        if (!piece.getColor().equals(currentTurn)) return false;
        if (!isValidMove(fromRow, fromCol, toRow, toCol)) return false;
        return (piece.getColor().equals("white") && toRow == 7) ||
               (piece.getColor().equals("black") && toRow == 0);
    }

    /**
     * Attempts to move a piece from one square to another.
     * Defaults pawn promotion to Queen ('q').
     * Returns true if the move was successful.
     */
    public boolean movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        return movePiece(fromRow, fromCol, toRow, toCol, 'q');
    }

    /**
     * Attempts to move a piece from one square to another, accepting a UCI
     * promotion character ('q', 'r', 'b', 'n') when a pawn reaches the last rank.
     * Returns true if the move was successful.
     */
    public boolean movePiece(int fromRow, int fromCol, int toRow, int toCol, char promotionPiece) {
        Piece piece = getPiece(fromRow, fromCol);
        if (piece == null) return false;
        if (!piece.getColor().equals(currentTurn)) return false;

        if (!isValidMove(fromRow, fromCol, toRow, toCol)) return false;

        // Validate UCI promotion piece before modifying board state
        boolean isPromotion = (piece instanceof Pawn) &&
                ((piece.getColor().equals("white") && toRow == 7) ||
                 (piece.getColor().equals("black") && toRow == 0));
        char normalizedPromo = '\0';
        if (isPromotion) {
            normalizedPromo = (promotionPiece == '\0' || promotionPiece == ' ')
                    ? 'q'
                    : Character.toLowerCase(promotionPiece);
            if (normalizedPromo != 'q' && normalizedPromo != 'r' &&
                normalizedPromo != 'b' && normalizedPromo != 'n') {
                return false;
            }
        }

        // Handle special moves
        Piece captured = board[toRow][toCol];
        boolean isEnPassant = false;
        boolean isCastling = false;

        // En passant capture
        if (piece instanceof Pawn && toCol != fromCol && captured == null) {
            if (isEnPassantTarget(toRow, toCol)) {
                isEnPassant = true;
                int capturedPawnRow = piece.getColor().equals("white") ? toRow - 1 : toRow + 1;
                captured = board[capturedPawnRow][toCol];
                board[capturedPawnRow][toCol] = null;
            }
        }

        // Castling
        if (piece instanceof King && Math.abs(toCol - fromCol) == 2) {
            isCastling = true;
            int rookFromCol = toCol > fromCol ? 7 : 0;
            int rookToCol = toCol > fromCol ? 5 : 3;

            Piece rook = board[fromRow][rookFromCol];
            board[fromRow][rookFromCol] = null;
            board[fromRow][rookToCol] = rook;
            rook.setPosition(fromRow, rookToCol);
        }

        // Execute move
        board[fromRow][fromCol] = null;
        board[toRow][toCol] = piece;
        piece.setPosition(toRow, toCol);

        // Update en passant target
        enPassantTargetRow = -1;
        enPassantTargetCol = -1;
        if (piece instanceof Pawn && Math.abs(toRow - fromRow) == 2) {
            enPassantTargetRow = (fromRow + toRow) / 2;
            enPassantTargetCol = fromCol;
        }

        // Pawn promotion using UCI promotion character ('q', 'r', 'b', 'n')
        if (isPromotion) {
            Piece promoted = createPromotedPiece(normalizedPromo, piece.getColor(), toRow, toCol);
            promoted.setHasMoved(true);
            board[toRow][toCol] = promoted;
        }

        // Update FEN counters: reset halfMoveClock on pawn move or capture
        if (piece instanceof Pawn || captured != null) {
            halfMoveClock = 0;
        } else {
            halfMoveClock++;
        }
        if (piece.getColor().equals("black")) {
            fullMoveNumber++;
        }

        // Record move
        moveHistory.add(new MoveRecord(piece, fromRow, fromCol, toRow, toCol,
                captured, isEnPassant, isCastling, normalizedPromo));

        // Switch turn
        currentTurn = currentTurn.equals("white") ? "black" : "white";

        return true;
    }

    private Piece createPromotedPiece(char promo, String color, int row, int col) {
        switch (promo) {
            case 'r':
                return new Rook(color, row, col);
            case 'b':
                return new Bishop(color, row, col);
            case 'n':
                return new Knight(color, row, col);
            case 'q':
            default:
                return new Queen(color, row, col);
        }
    }

    /**
     * Checks if a move is valid (including checking if it would leave king in check).
     */
    public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!isValidSquare(fromRow, fromCol) || !isValidSquare(toRow, toCol)) return false;

        Piece piece = getPiece(fromRow, fromCol);
        if (piece == null) return false;

        // Can't move to a square occupied by own piece
        Piece target = getPiece(toRow, toCol);
        if (target != null && target.getColor().equals(piece.getColor())) return false;

        // Delegate piece-specific move rules to the piece subclass
        if (!piece.isValidMove(this, toRow, toCol)) return false;

        // Check if move would leave own king in check
        if (wouldLeaveKingInCheck(fromRow, fromCol, toRow, toCol, piece.getColor())) return false;

        return true;
    }

    /**
     * Validates castling rules for the given king moving to toCol.
     */
    public boolean canCastle(King king, int toCol) {
        int row = king.getRow();
        int fromCol = king.getCol();
        String color = king.getColor();

        // Can't castle if in check
        if (isInCheck(color)) return false;

        int rookCol = toCol > fromCol ? 7 : 0;
        Piece rook = getPiece(row, rookCol);

        // Rook must exist and not have moved
        if (!(rook instanceof Rook) || rook.hasMoved()) return false;

        // Path between king and rook must be clear
        int startCol = Math.min(fromCol, rookCol) + 1;
        int endCol = Math.max(fromCol, rookCol);
        for (int col = startCol; col < endCol; col++) {
            if (board[row][col] != null) return false;
        }

        // King can't pass through or end up in check
        int direction = toCol > fromCol ? 1 : -1;
        for (int col = fromCol; col != toCol + direction; col += direction) {
            if (isSquareAttacked(row, col, getOpponent(color))) return false;
        }

        return true;
    }

    /**
     * Checks if the path between two squares is clear (for sliding pieces).
     */
    public boolean isPathClear(int fromRow, int fromCol, int toRow, int toCol) {
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);

        int r = fromRow + rowStep;
        int c = fromCol + colStep;

        while (r != toRow || c != toCol) {
            if (board[r][c] != null) return false;
            r += rowStep;
            c += colStep;
        }

        return true;
    }

    /**
     * Checks if making a move would leave the player's king in check.
     */
    private boolean wouldLeaveKingInCheck(int fromRow, int fromCol, int toRow, int toCol, String color) {
        // Save state
        Piece movingPiece = board[fromRow][fromCol];
        Piece capturedPiece = board[toRow][toCol];

        // Handle en passant capture for simulation
        Piece enPassantCaptured = null;
        if (movingPiece instanceof Pawn && toCol != fromCol && capturedPiece == null) {
            if (isEnPassantTarget(toRow, toCol)) {
                int capturedPawnRow = color.equals("white") ? toRow - 1 : toRow + 1;
                enPassantCaptured = board[capturedPawnRow][toCol];
                board[capturedPawnRow][toCol] = null;
            }
        }

        // Simulate move
        board[fromRow][fromCol] = null;
        board[toRow][toCol] = movingPiece;
        movingPiece.setPositionRaw(toRow, toCol);

        // Check if king is in check
        boolean inCheck = isInCheck(color);

        // Restore state
        board[fromRow][fromCol] = movingPiece;
        board[toRow][toCol] = capturedPiece;
        movingPiece.setPositionRaw(fromRow, fromCol);

        // Restore en passant captured pawn
        if (enPassantCaptured != null) {
            int capturedPawnRow = color.equals("white") ? toRow - 1 : toRow + 1;
            board[capturedPawnRow][toCol] = enPassantCaptured;
        }

        return inCheck;
    }

    /**
     * Checks if the king of the given color is in check.
     */
    public boolean isInCheck(String color) {
        int[] kingPos = findKing(color);
        if (kingPos == null) return false;
        return isSquareAttacked(kingPos[0], kingPos[1], getOpponent(color));
    }

    /**
     * Checks if the given color is in checkmate.
     */
    public boolean isCheckmate(String color) {
        if (!isInCheck(color)) return false;
        return !hasLegalMoves(color);
    }

    /**
     * Checks if the given color is in stalemate.
     */
    public boolean isStalemate(String color) {
        if (isInCheck(color)) return false;
        return !hasLegalMoves(color);
    }

    /**
     * Checks if the player has any legal moves.
     */
    private boolean hasLegalMoves(String color) {
        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromCol = 0; fromCol < 8; fromCol++) {
                Piece piece = board[fromRow][fromCol];
                if (piece != null && piece.getColor().equals(color)) {
                    for (int toRow = 0; toRow < 8; toRow++) {
                        for (int toCol = 0; toCol < 8; toCol++) {
                            if (isValidMove(fromRow, fromCol, toRow, toCol)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Finds the king position for the given color.
     */
    private int[] findKing(String color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = board[r][c];
                if (piece instanceof King && piece.getColor().equals(color)) {
                    return new int[]{r, c};
                }
            }
        }
        return null;
    }

    /**
     * Checks if a square is attacked by any piece of the given color.
     */
    private boolean isSquareAttacked(int row, int col, String byColor) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = board[r][c];
                if (piece != null && piece.getColor().equals(byColor)) {
                    if (piece.canAttack(this, row, col)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private String getOpponent(String color) {
        return color.equals("white") ? "black" : "white";
    }

    private boolean isValidSquare(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    /**
     * For debugging: prints the board to console.
     */
    public void printBoard() {
        System.out.println("  a b c d e f g h");
        System.out.println("  ---------------");
        for (int r = 7; r >= 0; r--) {
            System.out.print((r + 1) + "|");
            for (int c = 0; c < 8; c++) {
                if (board[r][c] != null) {
                    System.out.print(board[r][c].getNotation() + " ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println("|" + (r + 1));
        }
        System.out.println("  ---------------");
        System.out.println("  a b c d e f g h");
    }

    /**
     * Record of a move for history/undo functionality.
     */
    private static class MoveRecord {
        Piece piece;
        int fromRow, fromCol, toRow, toCol;
        Piece captured;
        boolean isEnPassant;
        boolean isCastling;
        char promotedTo;

        MoveRecord(Piece piece, int fromRow, int fromCol, int toRow, int toCol,
                   Piece captured, boolean isEnPassant, boolean isCastling, char promotedTo) {
            this.piece = piece;
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
            this.captured = captured;
            this.isEnPassant = isEnPassant;
            this.isCastling = isCastling;
            this.promotedTo = promotedTo;
        }
    }
}
