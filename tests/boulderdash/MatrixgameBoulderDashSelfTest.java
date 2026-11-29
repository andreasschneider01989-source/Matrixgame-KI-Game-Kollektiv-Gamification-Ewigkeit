package matrixgame.boulderdash;

import java.util.Arrays;

/** Dependency-free regression checks for the BoulderDash model. */
public final class MatrixgameBoulderDashSelfTest {
    private MatrixgameBoulderDashSelfTest() { }
    public static void main(String[] args) {
        testDefaults(); testDeterminism(); testConfiguredCounts(); testMoveTurn(); testInvalidMove(); testWaitTurn(); testValidation();
        System.out.println("BoulderDash self-tests: 7 passed.");
    }
    private static MatrixgameBoulderDash.GameModel emptyModel() {
        return new MatrixgameBoulderDash.GameModel(new MatrixgameBoulderDash.GameConfig(12,10,7L,0.0,0,0,0,130,false));
    }
    private static void testDefaults() {
        MatrixgameBoulderDash.GameConfig c=MatrixgameBoulderDash.GameConfig.defaultConfig();
        check(c.width==28 && c.height==18 && c.seed==42L && !c.realtimeMode,"defaults changed");
    }
    private static void testDeterminism() {
        MatrixgameBoulderDash.GameConfig c=MatrixgameBoulderDash.GameConfig.defaultConfig();
        MatrixgameBoulderDash.GameModel a=new MatrixgameBoulderDash.GameModel(c), b=new MatrixgameBoulderDash.GameModel(c);
        check(Arrays.deepEquals(a.map,b.map),"same seed must generate same map");
        a.performMove(1,0); a.reset();
        check(Arrays.deepEquals(a.map,b.map),"reset must restore same map");
        check(a.ticks==0 && a.score==0 && a.gemsCollected==0,"reset did not clear counters");
    }
    private static void testConfiguredCounts() {
        MatrixgameBoulderDash.GameModel m=new MatrixgameBoulderDash.GameModel(
                new MatrixgameBoulderDash.GameConfig(12,10,9L,0.0,4,3,2,130,false));
        int rocks=0, gems=0;
        for (int y=1;y<m.height-1;y++) for (int x=1;x<m.width-1;x++) {
            MatrixgameBoulderDash.Tile tile=m.map[y][x];
            if (tile==MatrixgameBoulderDash.Tile.ROCK) rocks++;
            if (tile==MatrixgameBoulderDash.Tile.GEM) gems++;
        }
        check(rocks==4 && gems==3,"configured object counts must be exact");
    }
    private static void testMoveTurn() {
        MatrixgameBoulderDash.GameModel m=emptyModel(); double age=m.player.age;
        check(m.performMove(1,0),"open-corridor move should succeed");
        check(m.ticks==1 && m.player.age==age+1,"move must advance one tick and one age");
    }
    private static void testInvalidMove() {
        MatrixgameBoulderDash.GameModel m=emptyModel();
        check(!m.performMove(-1,0),"border move must be rejected");
        check(m.ticks==0 && m.player.x==1 && m.player.y==1,"invalid move changed world");
    }
    private static void testWaitTurn() {
        MatrixgameBoulderDash.GameModel m=emptyModel(); double age=m.player.age;
        check(m.performWait(),"wait should succeed");
        check(m.ticks==1 && m.player.age==age+1,"wait must advance exactly one turn and one age");
    }
    private static void testEntityIndexSync() {
        MatrixgameBoulderDash.GameModel m = emptyModel();
        m.map[1][2] = MatrixgameBoulderDash.Tile.GEM;
        m.rebuildEntities();
        long before = m.entityRebuildCount;
        check(m.performMove(1, 0), "move onto gem");
        check(m.entityRebuildCount == before + 1,
                "accepted player action rebuilds entity projection exactly once");
        check(m.entities.stream().noneMatch(e -> e.type == MatrixgameBoulderDash.EntityType.GEM),
                "collected gem is removed from entity projection");

        m = emptyModel();
        m.map[1][2] = MatrixgameBoulderDash.Tile.ROCK;
        m.rebuildEntities();
        check(m.performMove(1, 0), "push rock in open corridor");
        check(m.map[2][3] == MatrixgameBoulderDash.Tile.ROCK,
                "pushed rock receives its normal environment gravity step");
        check(m.entities.stream().anyMatch(e -> e.type == MatrixgameBoulderDash.EntityType.ROCK
                        && (int) e.x == 3 && (int) e.y == 2),
                "rock entity projection matches post-tick grid");
        check(m.entities.stream().noneMatch(e -> e.type == MatrixgameBoulderDash.EntityType.ROCK
                        && (int) e.x == 2 && (int) e.y == 1),
                "old rock entity position is absent");
    }
    private static void testValidation() {
        boolean rejected=false;
        try { new MatrixgameBoulderDash.GameConfig(4,4,1L,0.5,0,0,0,130,false); }
        catch (IllegalArgumentException expected) { rejected=true; }
        check(rejected,"invalid dimensions must be rejected");
    }
    private static void check(boolean ok,String message) { if(!ok) throw new AssertionError(message); }
}