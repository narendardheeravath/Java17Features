public class SudokuSolver {
    public static final int SIZE = 9;
    public static final int EMPTY = 0;

    // Solves puzzle in-place. Returns true when solved.
    public boolean solve(int[][] board) {
        int[] next = findNextEmpty(board);
        if (next == null) {
            return true;
        }

        int row = next[0];
        int col = next[1];

        // Deterministic candidate order for repeatable behavior.
        for (int value = 1; value <= 9; value++) {
            if (isSafe(board, row, col, value)) {
                board[row][col] = value;
                if (solve(board)) {
                    return true;
                }
                board[row][col] = EMPTY;
            }
        }

        return false;
    }

    private int[] findNextEmpty(int[][] board) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == EMPTY) {
                    return new int[] {r, c};
                }
            }
        }
        return null;
    }

    public boolean isSafe(int[][] board, int row, int col, int value) {
        for (int i = 0; i < SIZE; i++) {
            if (board[row][i] == value || board[i][col] == value) {
                return false;
            }
        }

        int boxStartRow = (row / 3) * 3;
        int boxStartCol = (col / 3) * 3;
        for (int r = boxStartRow; r < boxStartRow + 3; r++) {
            for (int c = boxStartCol; c < boxStartCol + 3; c++) {
                if (board[r][c] == value) {
                    return false;
                }
            }
        }

        return true;
    }

    public static int[][] copyBoard(int[][] source) {
        int[][] copy = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(source[r], 0, copy[r], 0, SIZE);
        }
        return copy;
    }
}

