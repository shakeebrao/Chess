# Chess Game - Java

A fully functional 2D Chess game built with Java Swing.

## Features

- **Complete Chess Rules**: All standard chess moves including:
  - Castling (kingside and queenside)
  - En passant captures
  - Pawn promotion (interactive Queen, Rook, Bishop, or Knight chooser for White & Black)
  - Check, checkmate, and stalemate detection
- **Visual Highlights**:
  - Selected piece highlighting (yellow)
  - Valid move squares (green)
  - Capture squares (red)
  - King in check highlighting (red)
- **User-Friendly Interface**:
  - Click to select a piece
  - Click again to move or deselect
  - Turn indicator
  - Status messages
  - New Game button

## How to Run

### Compile and Run

```bash
cd src
javac *.java
java ChessGameSwing
```

### Or using VS Code

Just press `F5` or use the "Run" button on `ChessGameSwing.java`

## Project Structure

```
src/
├── ChessGameSwing.java  # Main GUI application (Swing-based)
├── GameBoard.java       # Game state, turns, check/checkmate, special rules
├── Piece.java           # Abstract base class for all chess pieces
├── King.java            # King movement & castling rules
├── Queen.java           # Queen movement rules
├── Rook.java            # Rook movement rules
├── Bishop.java          # Bishop movement rules
├── Knight.java          # Knight movement rules
└── Pawn.java            # Pawn movement, captures & en passant rules
```

## Chess Notation

| Symbol | Piece  |
| ------ | ------ |
| ♔ / ♚  | King   |
| ♕ / ♛  | Queen  |
| ♖ / ♜  | Rook   |
| ♗ / ♝  | Bishop |
| ♘ / ♞  | Knight |
| ♙ / ♟  | Pawn   |

## Controls

1. **Select a piece**: Click on one of your pieces (white moves first)
2. **Move**: Click on a highlighted square to move
3. **Deselect**: Click on the selected piece again to deselect
4. **New Game**: Click the "New Game" button to restart

## Technical Notes

### Bug Fixes from Original Code

1. **Unified Board State**: The original design had each piece class extending `Board`, causing separate board arrays. The new implementation uses a single `GameBoard` class.

2. **King Safety**: Improved check/checkmate detection with proper simulation of moves.

3. **Pawn Direction**: Fixed pawn movement to work correctly for both white (moving up) and black (moving down).

4. **Castling**: Added proper castling validation including:
   - King and rook must not have moved
   - Path must be clear
   - King cannot castle through or into check

5. **En Passant**: Properly tracks and validates en passant captures.
