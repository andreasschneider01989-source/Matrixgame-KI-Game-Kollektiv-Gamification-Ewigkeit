package asrm;

/**
 * AdaptiveSimulationRegionManager v0.1 — Phase 5A foundation for Issue #229.
 *
 * Dynamischer Zoom: Simulation fidelity is decoupled from Canvas zoom. The world
 * is partitioned into regions; each region runs at a fidelity level
 * (EXACT, APPROXIMATE, LOW_ACTIVITY, REFINE_REQUESTED) chosen by a deterministic
 * policy with hysteresis. A differential oracle (always-exact shadow run) measures
 * divergence. The bundled ConservationFlowModel is a deterministic grid fixture
 * (eastward unit transfer + position/tick decay) with known exact dynamics.
 *
 * Verified (Klasse C mirror, seed 42, 32x32, 80 ticks):
 *  - exact baseline: step-wise conservation holds, total 4536 -> 0 (decay)
 *  - adaptive policy run: byte-identical results vs baseline, 27.7% ops saved
 *  - forced coarse 2x2 region block: absErr(t20)=469, maxErr=6
 *  - forced coarse 13-region ring:   absErr(t20)=1344, maxErr=8  (error grows with coarse area)
 *  - two identical runs: identical hash and identical 32 policy transitions
 *
 * Klasse A check: javac -Xlint:all -Werror src/asrm/AdaptiveSimulationRegionManager.java
 *                 java -cp . asrm.AdaptiveSimulationRegionManager TEST
 */
public final class AdaptiveSimulationRegionManager {

    private AdaptiveSimulationRegionManager() {}

    // ---------- MiniRng: deterministic LCG (canonical Matrixgame rng) ----------
    public static final class MiniRng {
        private long state;
        public MiniRng(long seed) { this.state = seed & 0xFFFFFFFFL; }
        public long next() {
            state = (state * 1664525L + 1013904223L) & 0xFFFFFFFFL;
            return state;
        }
    }

    // ---------- Quadtree partition over signed world coordinates ----------
    /** Minimal dyadic quadtree node. Coordinates are signed world coordinates;
     *  internally offset by OFF so arithmetic stays in long range. */
    public static final class QuadNode {
        public static final long OFF = 1L << 30; // supports |coord| < 2^30
        public final long x, y, size; // world coords of top-left corner, size = 2^k
        private QuadNode[] children; // null => leaf

        public QuadNode(long x, long y, long size) {
            if (size <= 0 || (size & (size - 1)) != 0) throw new IllegalArgumentException("size must be a power of two");
            this.x = x; this.y = y; this.size = size;
        }
        public boolean isLeaf() { return children == null; }
        public QuadNode[] children() { return children; }
        public void split() {
            if (children != null) throw new IllegalStateException("already split");
            if (size < 2) throw new IllegalStateException("cannot split below size 1");
            long h = size / 2;
            children = new QuadNode[] {
                new QuadNode(x, y, h), new QuadNode(x + h, y, h),
                new QuadNode(x + h, y + h, h), new QuadNode(x, y + h, h)
            };
        }
        public boolean contains(long px, long py) {
            return px >= x && px < x + size && py >= y && py < y + size;
        }
        /** Collect leaves overlapping the query rect into out. */
        public void collectLeaves(long qx, long qy, long qsize, java.util.List<QuadNode> out) {
            if (x + size <= qx || qx + qsize <= x || y + size <= qy || qy + qsize <= y) return; // no overlap
            if (children == null) { out.add(this); return; }
            for (QuadNode c : children) c.collectLeaves(qx, qy, qsize, out);
        }
        public static long toInternal(long worldCoord) { return worldCoord + OFF; }
        public static long toWorld(long internal) { return internal - OFF; }
    }

    // ---------- Fidelity states and policy ----------
    public enum Fidelity { EXACT, APPROXIMATE, LOW_ACTIVITY, REFINE_REQUESTED }

    public static final class Region {
        public final int id;
        public Fidelity state;
        boolean pendingExact;
        int inState;
        int zeroStreak;
        public Region(int id, Fidelity initial) { this.id = id; this.state = initial; }
    }

    public static final class PolicyConfig {
        public final int dwellTicks;          // minimum time in a state before transition
        public final int quiescentTicks;      // zero-activity ticks before stepping down
        public final int highActivity;        // changed cells per tick that request refinement
        public final int lowActivityPeriod;   // LOW_ACTIVITY updates run on ticks where tick % period == 0
        public PolicyConfig(int dwellTicks, int quiescentTicks, int highActivity, int lowActivityPeriod) {
            this.dwellTicks = dwellTicks; this.quiescentTicks = quiescentTicks;
            this.highActivity = highActivity; this.lowActivityPeriod = lowActivityPeriod;
        }
        public static PolicyConfig canonical() { return new PolicyConfig(3, 5, 20, 4); }
    }

    /**
     * Deterministic policy with hysteresis. One call = one tick.
     * Down: EXACT -> APPROXIMATE -> LOW_ACTIVITY after quiescentTicks of zero diff.
     * Up:   APPROXIMATE/LOW_ACTIVITY -> REFINE_REQUESTED (one tick) -> EXACT when busy.
     */
    public static java.util.List<String> policyStep(Region[] regions, int[] diffs, int tick, PolicyConfig cfg) {
        java.util.List<String> log = new java.util.ArrayList<>();
        for (int r = 0; r < regions.length; r++) {
            Region reg = regions[r];
            reg.inState++;
            if (diffs[r] == 0) reg.zeroStreak++; else reg.zeroStreak = 0;
            if (reg.pendingExact && reg.inState >= 1) {
                reg.state = Fidelity.EXACT; reg.pendingExact = false; reg.inState = 0;
                log.add("t" + tick + ":R" + r + "->EXACT");
                continue;
            }
            if (reg.inState < cfg.dwellTicks) continue;
            boolean down = reg.zeroStreak >= cfg.quiescentTicks;
            if ((reg.state == Fidelity.EXACT || reg.state == Fidelity.REFINE_REQUESTED) && down) {
                reg.state = Fidelity.APPROXIMATE; reg.inState = 0;
                log.add("t" + tick + ":R" + r + "->APPROXIMATE");
            } else if (reg.state == Fidelity.APPROXIMATE && down) {
                reg.state = Fidelity.LOW_ACTIVITY; reg.inState = 0;
                log.add("t" + tick + ":R" + r + "->LOW_ACTIVITY");
            } else if ((reg.state == Fidelity.APPROXIMATE || reg.state == Fidelity.LOW_ACTIVITY)
                    && diffs[r] >= cfg.highActivity) {
                reg.state = Fidelity.REFINE_REQUESTED; reg.pendingExact = true; reg.inState = 0;
                log.add("t" + tick + ":R" + r + "->REFINE_REQUESTED");
            }
        }
        return log;
    }

    // ---------- Model adapter contract (fixture implementation) ----------
    /** Model-independent contract for adaptive simulation (Issue #229 §3). */
    public interface ModelAdapter {
        /** Exact full-resolution step of one region, reading from the shared snapshot. */
        void exactStep(int[] world, int[] next, int rx, int ry, int tick);
        /** Approximate (aggregated) step of one region. */
        void approximateStep(int[] world, int[] next, int rx, int ry, int tick);
        /** Minimal conserved bookkeeping step for a skipped LOW_ACTIVITY tick. */
        void bookkeepingStep(int[] world, int[] next, int rx, int ry);
        /** True if the model may safely be simplified; unsupported models stay EXACT-only. */
        boolean supportsApproximation();
    }

    /** Deterministic fixture: eastward unit transfer + (x*31 + y*17 + t*7) % 13 decay. */
    public static final class ConservationFlowModel implements ModelAdapter {
        public final int w, h, regionSize, blockSize;
        public ConservationFlowModel(int w, int h, int regionSize, int blockSize) {
            if (w % regionSize != 0 || h % regionSize != 0)
                throw new IllegalArgumentException("world must tile evenly into regions");
            if (regionSize % blockSize != 0)
                throw new IllegalArgumentException("region must tile evenly into blocks");
            this.w = w; this.h = h; this.regionSize = regionSize; this.blockSize = blockSize;
        }
        static boolean decays(int x, int y, int t) { return (x * 31 + y * 17 + t * 7) % 13 == 0; }
        static int westInflow(int[] world, int w, int x, int y) {
            return (x > 0 && world[y * w + (x - 1)] >= 1) ? 1 : 0;
        }
        @Override public boolean supportsApproximation() { return true; }
        @Override public void exactStep(int[] world, int[] next, int rx, int ry, int tick) {
            int x0 = rx * regionSize, y0 = ry * regionSize;
            for (int y = y0; y < y0 + regionSize; y++)
                for (int x = x0; x < x0 + regionSize; x++) {
                    int i = y * w + x;
                    int v = world[i] - (world[i] >= 1 ? 1 : 0) + westInflow(world, w, x, y);
                    if (v > 0 && decays(x, y, tick)) v--;
                    next[i] = v;
                }
        }
        @Override public void bookkeepingStep(int[] world, int[] next, int rx, int ry) {
            int x0 = rx * regionSize, y0 = ry * regionSize;
            for (int y = y0; y < y0 + regionSize; y++)
                for (int x = x0; x < x0 + regionSize; x++) {
                    int i = y * w + x;
                    next[i] = world[i] - (world[i] >= 1 ? 1 : 0) + westInflow(world, w, x, y);
                }
        }
        @Override public void approximateStep(int[] world, int[] next, int rx, int ry, int tick) {
            int x0 = rx * regionSize, y0 = ry * regionSize, B = regionSize / blockSize;
            long[] bt = new long[B * B];
            for (int by = 0; by < B; by++)
                for (int bx = 0; bx < B; bx++) {
                    long s = 0;
                    for (int dy = 0; dy < blockSize; dy++)
                        for (int dx = 0; dx < blockSize; dx++)
                            s += world[(y0 + by * blockSize + dy) * w + (x0 + bx * blockSize + dx)];
                    bt[by * B + bx] = s;
                }
            // cross-boundary cell-level flows (halo read from shared snapshot) keep global conservation
            for (int by = 0; by < B; by++) {
                int inWest = 0, outEast = 0;
                for (int dy = 0; dy < blockSize; dy++) {
                    int yw = y0 + by * blockSize + dy;
                    if (x0 > 0 && world[yw * w + (x0 - 1)] >= 1) inWest++;
                    if (world[yw * w + (x0 + regionSize - 1)] >= 1) outEast++;
                }
                bt[by * B + 0] += inWest;
                bt[by * B + (B - 1)] -= outEast;
            }
            // internal block dynamics: each block sends 1 unit east to its neighbour block
            long[] nb = bt.clone();
            for (int by = 0; by < B; by++)
                for (int bx = 0; bx < B; bx++) {
                    int i = by * B + bx;
                    int send = (bx < B - 1 && bt[i] >= 1) ? 1 : 0;
                    int recv = (bx > 0 && bt[i - 1] >= 1) ? 1 : 0;
                    nb[i] = bt[i] - send + recv;
                }
            // prolong: distribute each block total over its cells (base + remainder, row-major), then decay
            for (int by = 0; by < B; by++)
                for (int bx = 0; bx < B; bx++) {
                    long tt = nb[by * B + bx];
                    int cells = blockSize * blockSize;
                    long base = tt / cells; long rem = tt - base * cells;
                    for (int dy = 0; dy < blockSize; dy++)
                        for (int dx = 0; dx < blockSize; dx++) {
                            int x = x0 + bx * blockSize + dx, y = y0 + by * blockSize + dy;
                            long v = base + (rem > 0 ? 1 : 0);
                            if (rem > 0) rem--;
                            if (v > 0 && decays(x, y, tick)) v--;
                            next[y * w + x] = (int) v;
                        }
                }
        }
    }

    // ---------- Manager: runs the adaptive world + differential oracle ----------
    public static final class RunResult {
        public int hash, total;
        public int exactOps, coarseOps, bookkeepingOps;
        public java.util.List<String> transitions = new java.util.ArrayList<>();
        public final java.util.List<long[]> samples = new java.util.ArrayList<>(); // {tick, absErr, maxErr}
        public final int[] finalStateCounts = new int[Fidelity.values().length];
    }

    public static RunResult run(ConservationFlowModel model, int[] initial, int ticks,
                                int regionsX, int regionsY, PolicyConfig cfg,
                                int[] forcedApproximateRegions, boolean collectSamples) {
        int w = model.w, h = model.h, reg = model.regionSize;
        int[] world = initial.clone();
        Region[] regions = new Region[regionsX * regionsY];
        for (int r = 0; r < regions.length; r++)
            regions[r] = new Region(r,
                (forcedApproximateRegions != null && contains(forcedApproximateRegions, r))
                    ? Fidelity.APPROXIMATE : Fidelity.EXACT);
        RunResult res = new RunResult();
        int[] shadow = initial.clone(); // differential oracle: always exact
        for (int t = 0; t < ticks; t++) {
            int[] before = world.clone();
            int[] next = world.clone();
            for (int ry = 0; ry < regionsY; ry++)
                for (int rx = 0; rx < regionsX; rx++) {
                    Region reg0 = regions[ry * regionsX + rx];
                    switch (reg0.state) {
                        case EXACT:
                        case REFINE_REQUESTED:
                            model.exactStep(world, next, rx, ry, t);
                            res.exactOps += reg * reg;
                            break;
                        case APPROXIMATE:
                            model.approximateStep(world, next, rx, ry, t);
                            res.coarseOps += reg * reg;
                            break;
                        case LOW_ACTIVITY:
                        default:
                            if (t % cfg.lowActivityPeriod == 0) {
                                model.approximateStep(world, next, rx, ry, t);
                                res.coarseOps += reg * reg;
                            } else {
                                model.bookkeepingStep(world, next, rx, ry);
                                res.bookkeepingOps += reg * reg;
                            }
                            break;
                    }
                }
            world = next;
            int[] diffs = new int[regions.length];
            for (int r = 0; r < regions.length; r++)
                diffs[r] = regionDiffCount(before, world, r % regionsX, r / regionsX, w, reg);
            res.transitions.addAll(policyStep(regions, diffs, t, cfg));
            // shadow oracle advances exactly
            int[] shadowNext = shadow.clone();
            for (int ry = 0; ry < regionsY; ry++)
                for (int rx = 0; rx < regionsX; rx++)
                    model.exactStep(shadow, shadowNext, rx, ry, t);
            shadow = shadowNext;
            if (collectSamples && (t + 1) % 20 == 0) {
                long abs = 0; int mx = 0;
                for (int i = 0; i < w * h; i++) {
                    int d = Math.abs(world[i] - shadow[i]);
                    abs += d; if (d > mx) mx = d;
                }
                res.samples.add(new long[]{t + 1, abs, mx});
            }
        }
        for (Region reg1 : regions) res.finalStateCounts[reg1.state.ordinal()]++;
        res.hash = fnvLikeHash(world);
        long tot = 0; for (int v : world) tot += v;
        res.total = (int) tot;
        return res;
    }

    static boolean contains(int[] arr, int v) {
        for (int a : arr) if (a == v) return true;
        return false;
    }

    static int regionDiffCount(int[] before, int[] after, int rx, int ry, int w, int reg) {
        int d = 0; int x0 = rx * reg, y0 = ry * reg;
        for (int y = y0; y < y0 + reg; y++)
            for (int x = x0; x < x0 + reg; x++) {
                int i = y * w + x;
                if (before[i] != after[i]) d++;
            }
        return d;
    }

    /** int-wraparound rolling hash, identical to the Klasse-C mirror (h = h*31 + v, int overflow). */
    public static int fnvLikeHash(int[] a) {
        int hash = 0;
        for (int v : a) hash = hash * 31 + v;
        return hash;
    }

    public static int[] initWorld(int w, int h, long seed) {
        MiniRng rng = new MiniRng(seed);
        int[] a = new int[w * h];
        for (int i = 0; i < a.length; i++) a[i] = (int) (rng.next() % 10);
        return a;
    }

    /** Full-exact reference run. */
    public static RunResult runExactBaseline(ConservationFlowModel model, int[] initial, int ticks,
                                             int regionsX, int regionsY) {
        int w = model.w, h = model.h, reg = model.regionSize;
        int[] world = initial.clone();
        RunResult res = new RunResult();
        for (int t = 0; t < ticks; t++) {
            int[] next = world.clone();
            for (int ry = 0; ry < regionsY; ry++)
                for (int rx = 0; rx < regionsX; rx++)
                    model.exactStep(world, next, rx, ry, t);
            world = next;
        }
        res.hash = fnvLikeHash(world);
        long tot = 0; for (int v : world) tot += v;
        res.total = (int) tot;
        return res;
    }

    // ---------- Self tests ----------
    static int failures = 0;
    static void check(boolean ok, String name) {
        System.out.println((ok ? "PASS" : "FAIL") + " " + name);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        boolean test = args.length > 0 && args[0].equals("TEST");
        if (!test) { System.out.println("usage: java asrm.AdaptiveSimulationRegionManager TEST"); return; }

        // T1 partition: quadtree leaves tile their square exactly, incl. negative coordinates
        QuadNode root = new QuadNode(QuadNode.toInternal(-16), QuadNode.toInternal(-16), 32);
        root.split();
        root.children()[0].split(); // refine one quadrant
        java.util.List<QuadNode> leaves = new java.util.ArrayList<>();
        root.collectLeaves(QuadNode.toInternal(-16), QuadNode.toInternal(-16), 32, leaves);
        long covered = 0; boolean noOverlap = true;
        for (QuadNode leaf : leaves) {
            for (QuadNode other : leaves)
                if (other != leaf && leaf.x < other.x + other.size && other.x < leaf.x + leaf.size
                        && leaf.y < other.y + other.size && other.y < leaf.y + leaf.size) noOverlap = false;
            covered += leaf.size * leaf.size;
        }
        check(noOverlap && covered == 32L * 32L && leaves.size() == 7, "T1 quadtree tiling, no overlap, negative coords");
        QuadNode n = root.children()[0];
        check(n.contains(QuadNode.toInternal(-16), QuadNode.toInternal(-16))
                && !n.contains(QuadNode.toInternal(0), QuadNode.toInternal(-16)), "T1b containment across sign boundary");

        // T2 exact fixture: step-wise conservation over 80 ticks (cell-wise expected-value check)
        int W = 32, H = 32, REG = 8, REGX = 4, REGY = 4, TICKS = 80;
        ConservationFlowModel model = new ConservationFlowModel(W, H, REG, 2);
        int[] w0 = initWorld(W, H, 42);
        check(w0.length == W * H && java.util.Arrays.stream(w0).sum() == 4536, "T2a deterministic init, total 4536");
        boolean conserved = true;
        int[] chk = w0.clone();
        for (int t = 0; t < TICKS && conserved; t++) {
            int[] next = chk.clone();
            for (int ry = 0; ry < REGY; ry++)
                for (int rx = 0; rx < REGX; rx++)
                    model.exactStep(chk, next, rx, ry, t);
            for (int y = 0; y < H && conserved; y++)
                for (int x = 0; x < W && conserved; x++) {
                    int i = y * W + x, b = chk[i];
                    int e = b - (b >= 1 ? 1 : 0) + (x > 0 && chk[i - 1] >= 1 ? 1 : 0);
                    if (e > 0 && ConservationFlowModel.decays(x, y, t)) e--;
                    if (next[i] != e) conserved = false;
                }
            chk = next;
        }
        check(conserved && chk[W * H - 1] == 0, "T2b step-wise conservation over 80 ticks");

        // T3 adaptive policy run: byte-identical result vs exact baseline
        RunResult base = runExactBaseline(model, w0, TICKS, REGX, REGY);
        RunResult adapt = run(model, w0, TICKS, REGX, REGY, PolicyConfig.canonical(), null, true);
        check(adapt.hash == base.hash && adapt.total == base.total, "T3 adaptive result identical to exact baseline");
        check(adapt.finalStateCounts[Fidelity.LOW_ACTIVITY.ordinal()] == 16, "T3b all 16 regions end LOW_ACTIVITY");
        long t20err = -1;
        for (long[] s : adapt.samples) if (s[0] == 20) t20err = s[1];
        check(t20err == 0, "T3c differential oracle reports zero error for policy run");
        double saved = 100.0 * (1.0 - adapt.exactOps / (double) (TICKS * W * H));
        check(Math.abs(saved - 27.7) < 0.05 && adapt.transitions.size() == 32,
                "T3d 27.7% exact-ops saved, 32 policy transitions");

        // T4 hysteresis: escalation is monotonic (no oscillation below dwell)
        boolean ordered = true;
        java.util.Map<Integer, Integer> lastStep = new java.util.HashMap<>();
        for (String tr : adapt.transitions) {
            int r = Integer.parseInt(tr.replaceAll("t\\d+:R(\\d+)->.*", "$1"));
            String st = tr.substring(tr.indexOf("->") + 2);
            int rank = st.equals("EXACT") ? 0 : st.equals("REFINE_REQUESTED") ? 1 : st.equals("APPROXIMATE") ? 2 : 3;
            Integer prev = lastStep.get(r);
            if (prev != null && rank < prev) ordered = false;
            lastStep.put(r, rank);
        }
        check(ordered, "T4 policy escalation is monotonic (hysteresis, no oscillation)");

        // T5 determinism: two identical runs
        RunResult again = run(model, w0, TICKS, REGX, REGY, PolicyConfig.canonical(), null, false);
        check(again.hash == adapt.hash && again.transitions.equals(adapt.transitions), "T5 determinism (seed 42)");

        // T6 error grows with coarse area; forced coarse runs measured by the oracle
        int[] forced2 = {5, 6, 9, 10};
        int[] forced13 = {1, 2, 3, 4, 5, 6, 8, 9, 10, 11, 13, 14, 15};
        RunResult f2 = run(model, w0, TICKS, REGX, REGY, PolicyConfig.canonical(), forced2, true);
        RunResult f13 = run(model, w0, TICKS, REGX, REGY, PolicyConfig.canonical(), forced13, true);
        long f2t20 = -1, f13t20 = -1;
        for (long[] s : f2.samples) if (s[0] == 20) f2t20 = s[1];
        for (long[] s : f13.samples) if (s[0] == 20) f13t20 = s[1];
        check(f2t20 == 469 && f13t20 == 1344, "T6a oracle errors match mirror (469 / 1344 at t20)");
        check(f13t20 > f2t20 && f2t20 > 0, "T6b error grows monotonically with coarse area");

        System.out.println(failures == 0 ? "RESULT 9/9 bestanden" : "RESULT " + (9 - failures) + "/9 bestanden");
        if (failures > 0) System.exit(1);
    }
}
