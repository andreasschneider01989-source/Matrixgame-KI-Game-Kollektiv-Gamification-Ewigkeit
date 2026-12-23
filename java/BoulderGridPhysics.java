import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Small, dependency-free Boulder-Grid physics reference for Matrixgame.
 * Copy this complete file into Eclipse as BoulderGridPhysics.java.
 * Model: discrete gravity, rolling, horizontal pushing, and rock-mass accounting.
 */
public final class BoulderGridPhysics {
    public enum Cell { EMPTY, SOLID, ROCK, UNIT }
    public record Position(int x, int y) { }
    public record StepReport(int rocksBefore, int rocksAfter, int collisions, int moved) { }

    private final int width;
    private final int height;
    private final Cell[][] grid;
    private int collisionCount;

    public BoulderGridPhysics(int width, int height) {
        if (width < 3 || height < 3) throw new IllegalArgumentException("Grid must be at least 3x3.");
        this.width = width;
        this.height = height;
        this.grid = new Cell[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) grid[y][x] = Cell.EMPTY;
        }
    }

    public void set(int x, int y, Cell cell) {
        checkBounds(x, y);
        if (cell == null) throw new IllegalArgumentException("Cell must not be null.");
        grid[y][x] = cell;
    }

    public Cell get(int x, int y) { checkBounds(x, y); return grid[y][x]; }
    public int collisionCount() { return collisionCount; }

    public int count(Cell cell) {
        int result = 0;
        for (Cell[] row : grid) for (Cell value : row) if (value == cell) result++;
        return result;
    }

    /** Advance one deterministic grid-physics step. Rocks are processed bottom-up. */
    public StepReport step() {
        int before = count(Cell.ROCK);
        int collisionsBefore = collisionCount;
        List<Position> rocks = new ArrayList<>();
        for (int y = height - 2; y >= 0; y--) {
            for (int x = 1; x < width - 1; x++) {
                if (grid[y][x] == Cell.ROCK) rocks.add(new Position(x, y));
            }
        }
        rocks.sort(Comparator.comparingInt(Position::y).reversed());
        int moved = 0;
        for (Position rock : rocks) {
            int x = rock.x(), y = rock.y();
            if (grid[y][x] != Cell.ROCK) continue;
            Cell below = atOrWall(x, y + 1);
            if (below == Cell.EMPTY) {
                moveRock(x, y, x, y + 1);
                moved++;
                continue;
            }
            if (below == Cell.UNIT) {
                collisionCount++;
                continue;
            }
            if (below == Cell.SOLID || below == Cell.ROCK) {
                if (canRoll(x, y, -1)) {
                    moveRock(x, y, x - 1, y + 1);
                    moved++;
                } else if (canRoll(x, y, 1)) {
                    moveRock(x, y, x + 1, y + 1);
                    moved++;
                }
            }
        }
        int after = count(Cell.ROCK);
        if (before != after) throw new IllegalStateException("Rock mass was not conserved.");
        return new StepReport(before, after, collisionCount - collisionsBefore, moved);
    }

    /** Push an adjacent boulder horizontally; the unit moves into the old rock cell. */
    public boolean pushFromUnit(int unitX, int unitY, int direction) {
        if (direction != -1 && direction != 1) throw new IllegalArgumentException("Direction must be -1 or +1.");
        checkBounds(unitX, unitY);
        int rockX = unitX + direction, destinationX = rockX + direction;
        if (!inside(rockX, unitY) || !inside(destinationX, unitY)) return false;
        if (grid[unitY][unitX] != Cell.UNIT || grid[unitY][rockX] != Cell.ROCK
                || grid[unitY][destinationX] != Cell.EMPTY) return false;
        grid[unitY][unitX] = Cell.EMPTY;
        grid[unitY][rockX] = Cell.UNIT;
        grid[unitY][destinationX] = Cell.ROCK;
        return true;
    }

    public List<Position> rocks() {
        List<Position> result = new ArrayList<>();
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            if (grid[y][x] == Cell.ROCK) result.add(new Position(x, y));
        }
        return List.copyOf(result);
    }

    private boolean canRoll(int x, int y, int dx) {
        int sideX = x + dx, diagonalY = y + 1;
        return inside(sideX, y) && inside(sideX, diagonalY)
                && grid[y][sideX] == Cell.EMPTY && grid[diagonalY][sideX] == Cell.EMPTY;
    }
    private void moveRock(int fromX, int fromY, int toX, int toY) {
        grid[fromY][fromX] = Cell.EMPTY;
        grid[toY][toX] = Cell.ROCK;
    }
    private Cell atOrWall(int x, int y) { return inside(x, y) ? grid[y][x] : Cell.SOLID; }
    private boolean inside(int x, int y) { return x >= 0 && y >= 0 && x < width && y < height; }
    private void checkBounds(int x, int y) {
        if (!inside(x, y)) throw new IndexOutOfBoundsException("Position outside grid: " + x + "," + y);
    }

    /** Run deterministic, dependency-free checks. */
    public static void main(String[] args) {
        testGravityAndMass();
        testPush();
        testCollision();
        System.out.println("BoulderGridPhysics: PASS — 3 test groups; gravity, pushing, collision and mass conservation.");
    }

    private static void testGravityAndMass() {
        BoulderGridPhysics physics = new BoulderGridPhysics(7, 7);
        physics.set(3, 1, Cell.ROCK);
        for (int x = 1; x <= 5; x++) physics.set(x, 6, Cell.SOLID);
        for (int i = 0; i < 4; i++) physics.step();
        require(physics.get(3, 5) == Cell.ROCK, "Rock should rest above the floor.");
        require(physics.count(Cell.ROCK) == 1, "Rock count must remain constant.");
    }

    private static void testPush() {
        BoulderGridPhysics physics = new BoulderGridPhysics(7, 5);
        physics.set(2, 2, Cell.UNIT);
        physics.set(3, 2, Cell.ROCK);
        require(physics.pushFromUnit(2, 2, 1), "Expected push to succeed.");
        require(physics.get(3, 2) == Cell.UNIT, "Unit should move into the old rock cell.");
        require(physics.get(4, 2) == Cell.ROCK, "Rock should move one cell forward.");
        require(physics.count(Cell.ROCK) == 1, "Push must conserve rock count.");
    }

    private static void testCollision() {
        BoulderGridPhysics physics = new BoulderGridPhysics(5, 5);
        physics.set(2, 1, Cell.ROCK);
        physics.set(2, 2, Cell.UNIT);
        StepReport report = physics.step();
        require(report.collisions() == 1, "Falling rock should register a unit collision.");
        require(physics.get(2, 1) == Cell.ROCK, "Rock should remain above the unit.");
        require(physics.count(Cell.ROCK) == 1, "Collision must conserve rock count.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
