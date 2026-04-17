public class SudokuRunner {
    private static final int[][] PUZZLE = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

    public static void main(String[] args) {
        int[][] board = SudokuSolver.copyBoard(PUZZLE);

        System.out.println("== Sudoku Solver (Java) ==");
        System.out.println("Puzzle:");
        printBoard(board);

        SudokuSolver solver = new SudokuSolver();
        boolean solved = solver.solve(board);

        System.out.println("\nSolved board:");
        printBoard(board);

        boolean valid = solved && isSolved(board) && isValidBoard(board);
        int checksum = sumAll(board);
        String row1Signature = rowAsString(board, 0);

        System.out.println("\nChecks:");
        System.out.println("solved=" + solved);
        System.out.println("isSolved=" + isSolved(board));
        System.out.println("isValidBoard=" + isValidBoard(board));
        System.out.println("checksum=" + checksum + " (expected 405)");
        System.out.println("row1=" + row1Signature + " (expected 534678912)");

        boolean pass = valid && checksum == 405 && "534678912".equals(row1Signature);
        System.out.println(pass ? "RESULT: PASS" : "RESULT: FAIL");

        if (!pass) {
            System.exit(1);
        }
    }

    private static boolean isSolved(int[][] board) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isValidBoard(int[][] board) {
        // Row and column checks.
        for (int i = 0; i < 9; i++) {
            boolean[] rowSeen = new boolean[10];
            boolean[] colSeen = new boolean[10];
            for (int j = 0; j < 9; j++) {
                int rv = board[i][j];
                int cv = board[j][i];
                if (rv < 1 || rv > 9 || rowSeen[rv]) {
                    return false;
                }
                if (cv < 1 || cv > 9 || colSeen[cv]) {
                    return false;
                }
                rowSeen[rv] = true;
                colSeen[cv] = true;
            }
        }

        // 3x3 box checks.
        for (int br = 0; br < 9; br += 3) {
            for (int bc = 0; bc < 9; bc += 3) {
                boolean[] seen = new boolean[10];
                for (int r = br; r < br + 3; r++) {
                    for (int c = bc; c < bc + 3; c++) {
                        int value = board[r][c];
                        if (value < 1 || value > 9 || seen[value]) {
                            return false;
                        }
                        seen[value] = true;
                    }
                }
            }
        }

        return true;
    }

    private static int sumAll(int[][] board) {
        int total = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                total += board[r][c];
            }
        }
        return total;
    }

    private static String rowAsString(int[][] board, int row) {
        StringBuilder sb = new StringBuilder(9);
        for (int c = 0; c < 9; c++) {
            sb.append(board[row][c]);
        }
        return sb.toString();
    }

    private static void printBoard(int[][] board) {
        for (int r = 0; r < 9; r++) {
            if (r % 3 == 0) {
                System.out.println("+-------+-------+-------+");
            }
            for (int c = 0; c < 9; c++) {
                if (c % 3 == 0) {
                    System.out.print("| ");
                }
                int v = board[r][c];
                System.out.print(v == 0 ? ". " : v + " ");
            }
            System.out.println("|");
        }
        System.out.println("+-------+-------+-------+");
    }
}

