package matrixgame.learning;

/** Dependency-free regression tests. */
public final class SelfTest {
    private static int passed, failed;
    private SelfTest() { }
    public static void main(String[] args) {
        check("Boolean evaluation", new BooleanLogicTask(false, true, true).accepts("true"));
        check("Boolean wrong answer rejected", !new BooleanLogicTask(false, true, true).accepts("false"));
        check("Equivalent truth tables", BooleanLogicTask.equivalent(v -> v[0] && v[1], v -> v[1] && v[0], 2));
        check("Different truth tables", !BooleanLogicTask.equivalent(v -> v[0] && v[1], v -> v[0] || v[1], 2));

        double[][] unique = {{1,1,7},{2,-1,5}};
        LinearSystemSolver.Result u = LinearSystemSolver.solve(unique, 2);
        check("2x2 unique classification", u.status() == LinearSystemSolver.Status.UNIQUE);
        check("2x2 values x=4, y=3", close(u.particularSolution()[0],4) && close(u.particularSolution()[1],3));
        check("2x2 solution satisfies equations", LinearSystemSolver.satisfies(unique,2,u.particularSolution(),1e-9));

        double[][] family = {{1,1,1,1,10},{2,-1,1,0,3},{1,2,0,-1,4}};
        LinearSystemSolver.Result f = LinearSystemSolver.solve(family,4);
        check("3 equations / 4 variables => family", f.status() == LinearSystemSolver.Status.INFINITE
                && f.nullspaceBasis().size() == 1);
        check("Particular solution satisfies 3x4", LinearSystemSolver.satisfies(family,4,f.particularSolution(),1e-8));
        check("Contradiction detected", LinearSystemSolver.solve(new double[][]{{1,1,2},{2,2,5}},2).status()
                == LinearSystemSolver.Status.NONE);

        int[][] puzzle = {
            {5,3,0,0,7,0,0,0,0},{6,0,0,1,9,5,0,0,0},{0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3},{4,0,0,8,0,3,0,0,1},{7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0},{0,0,0,4,1,9,0,0,5},{0,0,0,0,8,0,0,7,9}
        };
        SudokuSolver.Result s = SudokuSolver.solve(puzzle);
        check("Sudoku solved", s.solvable() && validSolvedBoard(s.solution()));
        check("Sudoku input unchanged", puzzle[0][2] == 0);
        int[][] invalid = new int[9][9]; invalid[0][0] = 4; invalid[0][1] = 4;
        check("Sudoku duplicate rejected", !SudokuSolver.isValid(invalid));

        ExperimentRecord m = new ExperimentRecord("a","x=2","2*x",4,4.05,.1,"test",ExperimentRecord.EvidenceLevel.MODEL);
        ExperimentRecord d = new ExperimentRecord("b","x=2","2*x",4,4.5,.1,"test",ExperimentRecord.EvidenceLevel.HYPOTHESIS);
        check("Within tolerance => MATCH", m.verdict() == ExperimentRecord.Verdict.MATCH);
        check("Outside tolerance => DEVIATION", d.verdict() == ExperimentRecord.Verdict.DEVIATION);
        TrainingSession session = new TrainingSession(); session.record(true); session.record(false);
        check("Session metrics", session.attempts()==2 && session.correct()==1 && session.points()==10
                && close(session.accuracy(),.5));

        System.out.printf("%nErgebnis: %d bestanden, %d fehlgeschlagen.%n", passed, failed);
        if (failed > 0) System.exit(1);
    }
    private static void check(String label, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + label);
        if (ok) passed++; else failed++;
    }
    private static boolean close(double a,double b) { return Math.abs(a-b) < 1e-8; }
    private static boolean validSolvedBoard(int[][] board) {
        for (int r=0;r<9;r++) {
            int row=0,col=0;
            for (int c=0;c<9;c++) { row |= 1<<board[r][c]; col |= 1<<board[c][r]; }
            if (Integer.bitCount(row)!=9 || Integer.bitCount(col)!=9) return false;
        }
        for (int br=0;br<3;br++) for (int bc=0;bc<3;bc++) {
            int mask=0;
            for (int r=br*3;r<br*3+3;r++) for (int c=bc*3;c<bc*3+3;c++) mask |= 1<<board[r][c];
            if (Integer.bitCount(mask)!=9) return false;
        }
        return true;
    }
}
