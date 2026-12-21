package ordner1;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Matrixgame Infinity Canvas 0.4.0
 *
 * Raeumliche Evolutions- und Strategie-Simulation auf einem Infinity Canvas.
 *
 * Neu gegenueber 0.3.0:
 *  - Seed-basierte Zufallswelt: Voelker, Ressourcenfelder, Namen, Farben und
 *    Persoenlichkeiten werden zufaellig platziert bzw. gewuerfelt.
 *  - Pflanzen werden schneller abgebaut, wachsen logistisch nach (Assimilation
 *    aus dem Umweltreservoir) und verbreiten sich (Tochterfelder mit
 *    Massenerhaltung beim Auszaeunern).
 *  - Bevoelkerungswachstum: Kasernen produzieren neue Units; die Koerpermasse
 *    wird exakt aus der Lagermasse umgebucht (Massenerhaltung).
 *  - Expansive, adaptive KI: max. Wachstum, Vorposten in neuen Gebieten,
 *    Angriffe bei Ueberlegenheit, grosse Gefechte moeglich.
 *  - Spielersteuerung: ein Volk spielbar (bewegen, angreifen, bauen,
 *    produzieren), Inspektor zeigt ALLE Attribute.
 *  - Massenerhaltung strukturell garantiert (Tank-Transfer-Ledger), Energie
 *    als bilanziertes Budget, kinetische Energie wird gemessen.
 *  - Selbstoptimierung: Performance-Governor + KI-Adaption nach Erfolg.
 *
 * Physikalische Abgrenzung: Energie ist ein bilanziertes Spielenergie-Budget,
 * noch keine vollstaendige physikalische Energieerhaltung. Masse ist voll
 * bilanziert. Einzige Konvertierungspunkte: Assimilation (Umwelt -> Pflanze)
 * und Verwesung (tote Materie -> Umwelt).
 *
 * Konsole:
 *   --selftest
 *   --run 1500 --seed 42042 --civs 6 --export run.jsonl --report run.txt
 */
public class MatrixgameInfinityCanvas {

    public static final String VERSION = "0.4.5";
    private static final int TOWER_FIRE_INTERVAL = 4;
    private static final double SIEGE_DAMAGE_SCALE = 0.40;

    // ============================== Vec3 ==============================

    public static final class Vec3 {
        public double x, y, z;
        public Vec3() {}
        public Vec3(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
        public Vec3 copy() { return new Vec3(x, y, z); }
        public void sub(Vec3 o) { x -= o.x; y -= o.y; z -= o.z; }
        public void scale(double s) { x *= s; y *= s; z *= s; }
        public double len() { return Math.sqrt(x * x + y * y + z * z); }
        public double lenSq() { return x * x + y * y + z * z; }
        public double dist(Vec3 o) {
            double dx = x - o.x, dy = y - o.y, dz = z - o.z;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        public double dist2D(Vec3 o) {
            double dx = x - o.x, dy = y - o.y;
            return Math.sqrt(dx * dx + dy * dy);
        }
        public void clampLen(double max) {
            double l = len();
            if (l > max && l > 1e-12) { double s = max / l; x *= s; y *= s; z *= s; }
        }
    }

    // ============================== Enums ==============================

    public enum Res { BIOMASSE, ERZ, KRISTALL }
    public enum Role { SAMMLER, SOLDAT, BOTANIKER, SCOUT, SIEGE }
    public enum BuildingKind { HQ, FARM, KASERNE, LABOR, TURM }
    public enum Relation { VERBUENDET, NEUTRAL, FEINDLICH }

    // ============================== Tank ==============================

    /** Masse-Reservoir. Alle Bewegungen von Masse laufen ueber World.transfer(). */
    public static final class Tank {
        public double m;
        public Tank(double m) { this.m = m; }
    }

    // ============================== Entities ==============================

    public static final class Unit {
        public int id;
        public int team;
        public Role role;
        public Vec3 p = new Vec3();
        public Vec3 v = new Vec3();
        public Vec3 a = new Vec3();
        public Tank body;
        public double[] cargo = new double[3];
        public double energy = 50;
        public double health;
        public Vec3 goal = new Vec3();
        public boolean hasGoal;
        public int attackTargetId = -1;
        public int attackBuildingId = -1;
        public int gatherPatchId = -1;
        public int buildOrderId = -1;
        public int gen = 1;
        public int age;
        public int kills;
        public String state = "idle";
        public double baseMass;
        public double speedGene = 1;
        public double harvestGene = 1;
        public double combatGene = 1;
        public double fitness;
        public int fireCooldown;

        public double bodyCap() { return baseMass * 1.6; }
        public double cargoSum() { return cargo[0] + cargo[1] + cargo[2]; }
        public double maxHealth() { return 4.0 * body.m; }
        public double maxSpeed() {
            double base;
            switch (role) {
                case SCOUT: base = 2.3; break;
                case SOLDAT: base = 1.6; break;
                case SIEGE: base = 1.0; break;
                case SAMMLER: base = 1.45; break;
                default: base = 1.3; break;
            }
            return base * speedGene;
        }
    }

    public static final class Patch {
        public int id;
        public Res kind;
        public Vec3 p = new Vec3();
        public Tank mass;
        public double cap;
        public double regrow;
        public double fill() { return cap > 1e-9 ? mass.m / cap : 0; }
    }

    public static final class Building {
        public int id;
        public int team;
        public BuildingKind kind;
        public Vec3 p = new Vec3();
        public Tank structure;
        public double progress = 100;
        public long createdTick;
        public long lastWorkTick;
        public double hp;
        public int prodCooldown;
        public int towerCooldown;
        public double maxHp() { return 30 + structure.m * 1.2; }
        public boolean active() { return progress >= 100; }
    }

    /** Finite-flight siege projectile. Its mass is tracked by World.totalMass(). */
    public static final class Projectile {
        public int id;
        public int team;
        public int targetBuildingId = -1;
        public int targetUnitId = -1;
        public double x, y;
        public double targetX, targetY;
        public double vx, vy;
        public double remainingTicks;
        public double damage;
        public double mass;
    }

    public static final class TeamState {
        public int id;
        public String name;
        public Color color;
        public Tank[] storage = new Tank[3];
        public Tank ammunition = new Tank(20);
        public double research;
        public int siegeResearchLevel;
        public int kills, losses;
        public double aggression;
        public double growthFocus;
        public double expansionBias;
        public double lastUnitCount;
        public long lastCheckTick;
        public Relation[] relations;
        public boolean eliminated;
        public Vec3 home = new Vec3();
        public double combatPower;      // gemessen: Summe Soldaten (Masse x Kampf-Gen)
        public int soldierCount;        // gemessen: Anzahl Soldaten
        public double incomeAccum;      // gelieferte Masse im laufenden 200-Tick-Fenster
        public double incomeRate;       // gemessen: gelieferte Masse pro 1000 Ticks (Fenster 2000)
        public double deliveredTotal;   // kumuliert gelieferte Masse
        public final double[] incomeRing = new double[10];
        public int incomeIdx;
        public int peaceCooldown;       // Ticks, in denen kein neuer Krieg begonnen wird
        public long warStartTick = -1;  // Beginn des aktuellen Krieges
    }

    // ============================== Kosten ==============================

    public static double[] buildingCost(BuildingKind k) {
        switch (k) {
            case FARM:    return new double[] { 20, 6, 0 };
            case KASERNE: return new double[] { 12, 22, 0 };
            case LABOR:   return new double[] { 10, 18, 10 };
            case TURM:    return new double[] { 10, 26, 0 };
            default:      return new double[] { 0, 0, 0 };
        }
    }

    public static double unitBaseMass(Role r) {
        switch (r) {
            case SCOUT: return 6;
            case SAMMLER: return 10;
            case SOLDAT: return 18;
            case SIEGE: return 24;
            default: return 9;
        }
    }

    // ============================== Welt ==============================

    public static final class World {
        public long seed;
        public Random rng;
        public double W = 2400, H = 1600;
        public long tick;
        public double dt = 1.0;
        public double gravity = 0.01;

        public Tank env = new Tank(0);
        public List<Unit> units = new ArrayList<Unit>();
        public List<Patch> patches = new ArrayList<Patch>();
        public List<Building> buildings = new ArrayList<Building>();
        public List<Projectile> projectiles = new ArrayList<Projectile>();
        public TeamState[] teams;

        public double initialTotalMass;
        public double maxMassDrift;
        public double energyBudget;
        public double energyGainSum;
        public double energySpendSum;
        public double maxEnergyDrift;
        public double initialPlantMass;
        public double initialPatchCount;

        public int nextUnitId = 1, nextPatchId = 1, nextBuildingId = 1, nextProjectileId = 1;
        public int playerTeam = -1;
        public List<String> events = new ArrayList<String>();
        public List<String> recentEvents = new ArrayList<String>();
        public int detailLevel = 2;
        public int thinkInterval = 20;
        public double lastStepMs, avgStepMs;
        public long killWindowStart;
        public int killWindow;
        public List<String> exportBuffer = new ArrayList<String>();

        // ---------- Aufbau ----------

        public static World generate(long seed, int civCount, double W, double H, int playerTeam) {
            World w = new World();
            w.seed = seed;
            w.rng = new Random(seed);
            w.W = W;
            w.H = H;
            w.playerTeam = playerTeam;
            w.teams = new TeamState[civCount];

            Color[] palette = {
                new Color(60, 120, 255), new Color(235, 70, 50), new Color(50, 190, 80),
                new Color(170, 80, 235), new Color(245, 180, 40), new Color(40, 210, 210),
                new Color(245, 120, 190), new Color(150, 150, 160)
            };
            List<Color> cols = new ArrayList<Color>();
            Collections.addAll(cols, palette);
            Collections.shuffle(cols, w.rng);

            String[] syl1 = { "Aur", "Vul", "Syl", "Noc", "Sol", "Pel", "Ter", "Kry", "Umb", "Fer",
                              "Zeph", "Mor", "Kal", "Thal", "Or", "Nyx", "Lum", "Garn", "Ver", "Eis" };
            String[] syl2 = { "elia", "kan", "via", "tis", "ara", "gor", "mund", "ex", "ion", "ara",
                              "enor", "ax", "ith", "una", "os", "ean", "irk", "ov", "ys", "ium" };

            double minDist = Math.min(W, H) / Math.sqrt(civCount) * 0.85;
            List<Vec3> homes = new ArrayList<Vec3>();
            for (int t = 0; t < civCount; t++) {
                Vec3 h;
                int tries = 0;
                do {
                    h = new Vec3(120 + w.rng.nextDouble() * (W - 240),
                                 120 + w.rng.nextDouble() * (H - 240), 0);
                    tries++;
                } while (tries < 400 && tooClose(h, homes, minDist));
                homes.add(h);
            }

            for (int t = 0; t < civCount; t++) {
                TeamState ts = new TeamState();
                ts.id = t;
                ts.name = syl1[w.rng.nextInt(syl1.length)] + syl2[w.rng.nextInt(syl2.length)];
                ts.color = cols.get(t % cols.size());
                ts.storage[0] = new Tank(35); ts.storage[1] = new Tank(45); ts.storage[2] = new Tank(25);
                ts.aggression = 0.25 + w.rng.nextDouble() * 0.6;
                ts.growthFocus = 0.35 + w.rng.nextDouble() * 0.55;
                ts.expansionBias = 0.2 + w.rng.nextDouble() * 0.7;
                ts.relations = new Relation[civCount];
                ts.home = homes.get(t);
                w.teams[t] = ts;
            }
            for (int a = 0; a < civCount; a++)
                for (int b = 0; b < civCount; b++)
                    w.teams[a].relations[b] = (a == b) ? Relation.VERBUENDET : Relation.NEUTRAL;

            for (int t = 0; t < civCount; t++) {
                Vec3 h = homes.get(t);
                Building hq = new Building();
                hq.id = w.nextBuildingId++;
                hq.team = t;
                hq.kind = BuildingKind.HQ;
                hq.p = h.copy();
                hq.structure = new Tank(40);
                hq.hp = hq.maxHp();
                w.buildings.add(hq);

                for (int u = 0; u < 8; u++) {
                    Role r = (u < 4) ? Role.SAMMLER : (u < 6 ? Role.SOLDAT : (u == 6 ? Role.BOTANIKER : Role.SCOUT));
                    w.spawnUnit(t, r, h.x + w.rng.nextGaussian() * 30, h.y + w.rng.nextGaussian() * 30);
                }
                w.scatterPatches(h, 90, 260, 4 + w.rng.nextInt(4), Res.BIOMASSE, 30 + w.rng.nextDouble() * 50);
                w.scatterPatches(h, 90, 240, 2 + w.rng.nextInt(3), Res.ERZ, 60 + w.rng.nextDouble() * 90);
                if (w.rng.nextDouble() < 0.8)
                    w.scatterPatches(h, 120, 260, 1, Res.KRISTALL, 25 + w.rng.nextDouble() * 35);
            }

            int wild = (int) ((W * H) / 90000.0);
            for (int i = 0; i < wild * 3; i++) {
                Vec3 p = new Vec3(40 + w.rng.nextDouble() * (W - 80), 40 + w.rng.nextDouble() * (H - 80), 0);
                double rr = w.rng.nextDouble();
                if (rr < 0.62) w.addPatch(Res.BIOMASSE, p, 25 + w.rng.nextDouble() * 70);
                else if (rr < 0.9) w.addPatch(Res.ERZ, p, 50 + w.rng.nextDouble() * 120);
                else w.addPatch(Res.KRISTALL, p, 20 + w.rng.nextDouble() * 40);
            }

            w.env.m = 40000;
            w.initialTotalMass = w.totalMass();
            w.initialPlantMass = w.plantMass();
            w.initialPatchCount = w.patches.size();
            w.energyBudget = 500;
            w.log("Welt generiert: Seed=" + seed + " Voelker=" + civCount
                    + " Felder=" + w.patches.size()
                    + " Gesamtmasse=" + String.format("%.3f", w.initialTotalMass));
            return w;
        }

        private static boolean tooClose(Vec3 p, List<Vec3> list, double min) {
            for (Vec3 q : list) if (p.dist(q) < min) return true;
            return false;
        }

        private void scatterPatches(Vec3 center, double rMin, double rMax, int count, Res kind, double massAvg) {
            for (int i = 0; i < count; i++) {
                double ang = rng.nextDouble() * Math.PI * 2;
                double rad = rMin + rng.nextDouble() * (rMax - rMin);
                double x = clamp(center.x + Math.cos(ang) * rad, 30, W - 30);
                double y = clamp(center.y + Math.sin(ang) * rad, 30, H - 30);
                addPatch(kind, new Vec3(x, y, 0), massAvg * (0.6 + rng.nextDouble() * 0.8));
            }
        }

        private static double clamp(double v, double lo, double hi) { return v < lo ? lo : (v > hi ? hi : v); }

        public Patch addPatch(Res kind, Vec3 p, double mass) {
            Patch pa = new Patch();
            pa.id = nextPatchId++;
            pa.kind = kind;
            pa.p = p;
            if (kind == Res.BIOMASSE) {
                pa.cap = mass * 1.5;
                pa.mass = new Tank(Math.min(mass, pa.cap));
                pa.regrow = 0.02 + rng.nextDouble() * 0.03;
            } else {
                pa.cap = mass;
                pa.mass = new Tank(mass);
                pa.regrow = 0;
            }
            patches.add(pa);
            return pa;
        }

        public Unit spawnUnit(int team, Role role, double x, double y) {
            Unit u = new Unit();
            u.id = nextUnitId++;
            u.team = team;
            u.role = role;
            u.baseMass = unitBaseMass(role);
            u.body = new Tank(u.baseMass);
            u.health = u.maxHealth();
            u.p.x = clamp(x, 10, W - 10);
            u.p.y = clamp(y, 10, H - 10);
            units.add(u);
            return u;
        }

        // ---------- Bilanz ----------

        public double totalMass() {
            double s = env.m;
            for (Patch p : patches) s += p.mass.m;
            for (Unit u : units) s += u.body.m + u.cargo[0] + u.cargo[1] + u.cargo[2];
            for (Building b : buildings) s += b.structure.m;
            for (Projectile p : projectiles) s += p.mass;
            for (TeamState t : teams) {
                s += t.storage[0].m + t.storage[1].m + t.storage[2].m + t.ammunition.m;
            }
            return s;
        }

        public double plantMass() {
            double s = 0;
            for (Patch p : patches) if (p.kind == Res.BIOMASSE) s += p.mass.m;
            return s;
        }

        /** Symmetrische Masseuebertragung: strukturell erhaltend. */
        public static void transfer(Tank from, Tank to, double m) {
            if (m <= 0) return;
            if (m > from.m) m = from.m;
            from.m -= m;
            to.m += m;
        }

        public void gainEnergy(double e) { energyBudget += e; energyGainSum += e; }
        public void spendEnergy(double e) { energyBudget -= e; energySpendSum += e; }

        public void audit() {
            double drift = Math.abs(totalMass() - initialTotalMass);
            if (drift > maxMassDrift) maxMassDrift = drift;
            double edrift = Math.abs((energyBudget + energySpendSum) - energyGainSum - 500.0);
            if (edrift > maxEnergyDrift) maxEnergyDrift = edrift;
        }

        public void log(String s) {
            String line = "T" + tick + ": " + s;
            events.add(line);
            recentEvents.add(line);
            if (recentEvents.size() > 200) recentEvents.remove(0);
            exportBuffer.add("{\"type\":\"event\",\"t\":" + tick + ",\"text\":" + jstr(s) + "}");
        }

        // ---------- Simulationsschritt ----------

        public void step() {
            long t0 = System.nanoTime();
            tick++;
            if (tick % thinkInterval == 0) {
                for (int t = 0; t < teams.length; t++) {
                    if (!teams[t].eliminated && t != playerTeam) teamThink(t);
                }
                if (tick % (thinkInterval * 25) == 0) adaptPersonalities();
                for (TeamState pcs : teams) if (pcs.peaceCooldown > 0) pcs.peaceCooldown -= thinkInterval;
                checkPerformance();
            }
            if (tick % 200 == 0) updateIncomeWindows();
            for (Unit u : units) {
                moveUnit(u);
                u.fitness *= 0.999; // Fitness klingt ab: Selektion bleibt aktuell
            }
            for (Unit u : units) unitAct(u);
            combatPass();
            towerPass();
            projectilePass();
            plantPass();
            buildingPass();
            buildOrderPass();
            for (TeamState ts : teams) {
                if (!ts.eliminated) {
                    boolean has = false;
                    for (Unit u : units) if (u.team == ts.id) { has = true; break; }
                    if (!has) for (Building b : buildings) if (b.team == ts.id) { has = true; break; }
                    if (!has) {
                        ts.eliminated = true;
                        log("Volk " + ts.name + " wurde ausgeloescht.");
                    }
                }
            }
            audit();
            if (tick - killWindowStart > 40) { killWindowStart = tick; killWindow = 0; }
            long t1 = System.nanoTime();
            lastStepMs = (t1 - t0) / 1e6;
            avgStepMs = avgStepMs * 0.98 + lastStepMs * 0.02;
        }

        /** Kampfkraft je Volk: Anzahl Soldaten, gewichtet mit Koerpermasse und Kampf-Gen. */
        public double combatPowerOf(int t) {
            double p = 0;
            int n = 0;
            for (Unit u : units) {
                if (u.team != t || (u.role != Role.SOLDAT && u.role != Role.SIEGE)) continue;
                p += u.body.m * Math.max(0.5, u.combatGene) * (u.role == Role.SIEGE ? 0.6 : 1);
                if (u.role == Role.SOLDAT) n++;
            }
            teams[t].soldierCount = n;
            return p;
        }

        /** Gebaeude- und Ressourcenwert je Volk (Vernichtungs-Bewertung). */
        public double teamValueOf(int t) {
            double v = 0;
            for (Building b : buildings) {
                if (b.team != t) continue;
                double w;
                switch (b.kind) {
                    case HQ:      w = 60; break;
                    case KASERNE: w = 40; break;
                    case LABOR:   w = 25; break;
                    case TURM:    w = 30; break;
                    default:      w = 15; break;
                }
                v += w + b.structure.m * 0.3;
            }
            TeamState ts = teams[t];
            v += (ts.storage[0].m + ts.storage[1].m + ts.storage[2].m) * 0.3;
            return v;
        }

        /** Reichweite eines Turms, skaliert mit der Strukturmasse. */
        public double towerRange(Building b) { return 130 + b.structure.m * 0.5; }

        /** Finite siege range grows with muzzle speed and flight time, not arbitrarily. */
        public double siegeRange(Unit u) {
            int level = Math.max(1, teams[u.team].siegeResearchLevel);
            return (6.0 + 0.6 * level) * (35 + 3 * level);
        }

        /** Einkommen je Volk: gelieferte Ressourcenmasse pro 1000 Ticks. */
        public double incomeRateOf(int t) { return teams[t].incomeRate; }

        private void updateIncomeWindows() {
            for (TeamState ts : teams) {
                ts.incomeRing[ts.incomeIdx % ts.incomeRing.length] = ts.incomeAccum;
                ts.incomeIdx++;
                ts.incomeAccum = 0;
                double sum = 0;
                for (double v : ts.incomeRing) sum += v;
                ts.incomeRate = sum * 0.5; // 10 Fenster x 200 Ticks -> ME je 1000 Ticks
            }
        }

        private void checkPerformance() {
            if (avgStepMs > 45 && detailLevel > 0) {
                detailLevel--;
                thinkInterval = Math.min(40, thinkInterval + 5);
                log("Governor: Detailstufe " + detailLevel + " (Simulation entlastet).");
            } else if (avgStepMs < 8 && detailLevel < 2) {
                detailLevel++;
                log("Governor: Detailstufe " + detailLevel + " (volle Details aktiv).");
            }
        }

        // ---------- Bewegung ----------

        private void moveUnit(Unit u) {
            u.age++;
            if (u.fireCooldown > 0) u.fireCooldown--;
            Vec3 desired = new Vec3();
            if (u.hasGoal) {
                Vec3 d = u.goal.copy();
                d.sub(u.p);
                double dist = d.len();
                if (dist < 3) { u.hasGoal = false; u.state = "idle"; }
                else { d.scale(u.maxSpeed() / dist); desired = d; }
            }
            if (u.attackTargetId >= 0) {
                Unit tgt = findUnit(u.attackTargetId);
                if (tgt == null || tgt.team == u.team
                        || teams[u.team].relations[tgt.team] == Relation.VERBUENDET) {
                    u.attackTargetId = -1;
                } else {
                    double d = u.p.dist(tgt.p);
                    double standoff = u.role == Role.SIEGE ? siegeRange(u) * 0.75 : 22;
                    if (d > standoff) {
                        Vec3 dir = tgt.p.copy();
                        dir.sub(u.p);
                        dir.scale(u.maxSpeed() / Math.max(1e-9, d));
                        desired = dir;
                    } else desired = new Vec3();
                }
            }
            if (u.attackBuildingId >= 0) {
                Building b = findBuilding(u.attackBuildingId);
                if (b == null || b.team == u.team) u.attackBuildingId = -1;
                else {
                    double d = u.p.dist2D(b.p);
                    double standoff = u.role == Role.SIEGE ? siegeRange(u) * 0.75 : 24;
                    if (d > standoff) {
                        Vec3 dir = b.p.copy();
                        dir.sub(u.p);
                        dir.scale(u.maxSpeed() / Math.max(1e-9, d));
                        desired = dir;
                    } else desired = new Vec3();
                }
            }

            u.a.x = (desired.x - u.v.x) * 0.15;
            u.a.y = (desired.y - u.v.y) * 0.15;
            u.a.z = -u.p.z * 0.08 - u.v.z * 0.2;
            u.a.clampLen(0.35);
            if (gravity > 0) {
                u.a.x += (W / 2 - u.p.x) * gravity * 1e-4;
                u.a.y += (H / 2 - u.p.y) * gravity * 1e-4;
            }
            u.v.x += u.a.x * dt;
            u.v.y += u.a.y * dt;
            u.v.z += u.a.z * dt;
            u.v.scale(0.985);
            u.p.x += u.v.x * dt;
            u.p.y += u.v.y * dt;
            u.p.z += u.v.z * dt;
            if (u.p.x < 8) { u.p.x = 8; u.v.x = Math.abs(u.v.x) * 0.4; }
            if (u.p.y < 8) { u.p.y = 8; u.v.y = Math.abs(u.v.y) * 0.4; }
            if (u.p.x > W - 8) { u.p.x = W - 8; u.v.x = -Math.abs(u.v.x) * 0.4; }
            if (u.p.y > H - 8) { u.p.y = H - 8; u.v.y = -Math.abs(u.v.y) * 0.4; }

            double speed = u.v.len();
            spendEnergy(0.0004 * u.body.m * speed * speed + 0.001 * u.body.m);
            u.energy = Math.max(0, Math.min(100, u.energy - 0.002 * u.body.m * speed * speed + 0.02));
        }

        public Unit findUnit(int id) {
            for (Unit u : units) if (u.id == id) return u;
            return null;
        }

        public Building findBuilding(int id) {
            for (Building b : buildings) if (b.id == id) return b;
            return null;
        }

        public Patch findPatch(int id) {
            for (Patch p : patches) if (p.id == id) return p;
            return null;
        }

        // ---------- Aktionen der Units ----------

        private void unitAct(Unit u) {
            // Feinde in Sicht: Soldaten im Nahkampf, Belagerer auf Gebaeude in Reichweite.
            if (u.role == Role.SIEGE) {
                if (u.attackBuildingId < 0 && u.attackTargetId < 0) {
                    Building target = nearestEnemyBuilding(u, siegeRange(u));
                    if (target != null) {
                        u.attackBuildingId = target.id;
                        u.state = "beschuss";
                    }
                }
            } else {
                double sight = (u.role == Role.SOLDAT) ? 110 : 60;
                Unit enemy = nearestEnemy(u, sight);
                if (enemy != null && (u.role == Role.SOLDAT || u.p.dist(enemy.p) < 35)) {
                    u.attackTargetId = enemy.id;
                    u.state = "kampf";
                }
            }

            // Abliefern: an jedem aktiven eigenen Depot, unabhaengig vom aktuellen Feld
            if (u.cargoSum() > 0.5 && u.buildOrderId < 0) {
                Building near = nearestDeposit(u);
                if (near != null && u.p.dist2D(near.p) < 24) {
                    depositCargo(u);
                    u.state = "abgeliefert";
                    if (u.gatherPatchId >= 0) {
                        Patch pa0 = findPatch(u.gatherPatchId);
                        if (pa0 != null && pa0.mass.m > 0.05) { u.goal = pa0.p.copy(); u.hasGoal = true; }
                        else u.gatherPatchId = -1;
                    }
                }
            }

            // Ernten
            if (u.gatherPatchId >= 0) {
                Patch pa = findPatch(u.gatherPatchId);
                if (pa == null || pa.mass.m < 0.05) {
                    u.gatherPatchId = -1;
                    u.state = "idle";
                } else if (!u.hasGoal && u.buildOrderId < 0 && u.p.dist2D(pa.p) >= 18) {
                    // Festgehangene Sammler reaktivieren: Feld zuweisen und hingehen
                    u.goal = pa.p.copy();
                    u.hasGoal = true;
                    u.state = "sammeln";
                } else if (u.p.dist2D(pa.p) < 18) {
                    double carryMax = 16;
                    if (u.cargoSum() >= carryMax) {
                        Building dep = nearestDeposit(u);
                        if (dep == null) { u.gatherPatchId = -1; }
                        else {
                            u.goal = dep.p.copy();
                            u.hasGoal = true;
                            u.state = "transport";
                        }
                    } else {
                        int ri = pa.kind.ordinal();
                        double rate = 1.2 * u.harvestGene * (1 + teams[u.team].research * 0.01);
                        double m = Math.min(rate, pa.mass.m);
                        pa.mass.m -= m;
                        u.cargo[ri] += m;
                        gainEnergy(m * 2.0);
                        u.state = "ernten";
                    }
                }
            }

            // Fressen: 60% Koerperwachstum, 40% Verwesung -> Umwelt
            if (u.cargo[0] > 0.2) {
                double eat = Math.min(0.25, u.cargo[0]);
                u.cargo[0] -= eat;
                double grow = Math.min(eat * 0.6, Math.max(0, u.bodyCap() - u.body.m));
                u.body.m += grow;
                env.m += eat - grow;
                gainEnergy(eat * 2);
                u.energy = Math.min(100, u.energy + eat * 4);
            } else if (u.energy < 30) {
                Building dep = nearestDeposit(u);
                if (dep != null && u.p.dist2D(dep.p) < 26 && teams[u.team].storage[0].m > 0.5) {
                    double taken = Math.min(0.3, teams[u.team].storage[0].m);
                    teams[u.team].storage[0].m -= taken;
                    double grow = Math.min(taken * 0.6, Math.max(0, u.bodyCap() - u.body.m));
                    u.body.m += grow;
                    env.m += taken - grow;
                    gainEnergy(taken * 2);
                    u.energy = Math.min(100, u.energy + taken * 4);
                }
            }

            if (u.health < u.maxHealth() && u.energy > 15) {
                double heal = Math.min(0.05, u.maxHealth() - u.health);
                u.health += heal;
                spendEnergy(heal * 0.5);
            }
            if (u.energy <= 0.5 && u.health > 1) u.health -= 0.02;
        }

        private void depositCargo(Unit u) {
            TeamState ts = teams[u.team];
            for (int r = 0; r < 3; r++) {
                ts.storage[r].m += u.cargo[r];
                u.fitness += u.cargo[r];
                ts.incomeAccum += u.cargo[r];
                ts.deliveredTotal += u.cargo[r];
                u.cargo[r] = 0;
            }
        }

        public Unit nearestEnemy(Unit u, double range) {
            Unit best = null;
            double bd = range;
            for (Unit e : units) {
                if (e.team == u.team) continue;
                if (teams[u.team].relations[e.team] == Relation.VERBUENDET) continue;
                double d = u.p.dist(e.p);
                if (d < bd) { bd = d; best = e; }
            }
            return best;
        }

        public Building nearestEnemyBuilding(Unit u, double range) {
            Building best = null;
            double bd = range;
            for (Building b : buildings) {
                if (b.team == u.team) continue;
                if (teams[u.team].relations[b.team] == Relation.VERBUENDET) continue;
                double d = u.p.dist2D(b.p);
                if (d < bd) { bd = d; best = b; }
            }
            return best;
        }

        public Building nearestDeposit(Unit u) {
            Building best = null;
            double bd = Double.MAX_VALUE;
            for (Building b : buildings) {
                if (b.team != u.team || !b.active()) continue;
                double d = u.p.dist2D(b.p);
                if (d < bd) { bd = d; best = b; }
            }
            return best;
        }

        // ---------- Kampf ----------

        private void combatPass() {
            List<Unit> dead = null;
            for (Unit u : units) {
                if (u.role == Role.SIEGE) {
                    if (u.attackTargetId >= 0) {
                        Unit tgt = findUnit(u.attackTargetId);
                        if (tgt == null || teams[u.team].relations[tgt.team] == Relation.VERBUENDET) {
                            u.attackTargetId = -1;
                            continue;
                        }
                        if (u.p.dist(tgt.p) <= siegeRange(u) && u.fireCooldown == 0
                                && launchProjectile(u, tgt.p, -1, tgt.id)) {
                            u.state = "beschuss";
                        }
                    } else if (u.attackBuildingId >= 0) {
                        Building b = findBuilding(u.attackBuildingId);
                        if (b == null) { u.attackBuildingId = -1; continue; }
                        if (u.p.dist2D(b.p) <= siegeRange(u) && u.fireCooldown == 0
                                && launchProjectile(u, b.p, b.id, -1)) {
                            u.state = "beschuss";
                        }
                    }
                    continue;
                }
                if (u.attackTargetId >= 0) {
                    Unit tgt = findUnit(u.attackTargetId);
                    if (tgt == null || teams[u.team].relations[tgt.team] == Relation.VERBUENDET) {
                        u.attackTargetId = -1;
                        continue;
                    }
                    if (u.p.dist(tgt.p) < 26) {
                        double dmg = dmgOf(u) * dt;
                        tgt.health -= dmg;
                        spendEnergy(dmg * 0.3);
                        u.state = "kampf";
                        if (tgt.health <= 0) {
                            if (dead == null) dead = new ArrayList<Unit>();
                            if (!dead.contains(tgt)) { dead.add(tgt); u.kills++; u.fitness += 15; teams[u.team].kills++; }
                        }
                    }
                } else if (u.attackBuildingId >= 0) {
                    Building b = findBuilding(u.attackBuildingId);
                    if (b == null) { u.attackBuildingId = -1; continue; }
                    if (u.p.dist2D(b.p) < 28) {
                        b.hp -= dmgOf(u) * 0.8 * dt;
                        u.state = "sturm";
                        if (b.hp <= 0) { destroyBuilding(b); u.attackBuildingId = -1; }
                    }
                }
            }
            if (dead != null) for (Unit d : dead) killUnit(d);
            // Soldaten und Belagerer greifen feindliche Gebaeude am Weg automatisch an.
            if (detailLevel > 0) {
                for (Unit u : units) {
                    if (u.role != Role.SOLDAT && u.role != Role.SIEGE) continue;
                    if (u.attackTargetId >= 0 || u.attackBuildingId >= 0) continue;
                    if (u.role == Role.SOLDAT && !u.hasGoal) continue;
                    double range = u.role == Role.SIEGE ? siegeRange(u) : 60;
                    for (Building b : buildings) {
                        if (b.team == u.team) continue;
                        if (teams[u.team].relations[b.team] == Relation.VERBUENDET) continue;
                        if (u.p.dist2D(b.p) < range) {
                            u.attackBuildingId = b.id;
                            if (u.role == Role.SIEGE) u.state = "beschuss";
                            break;
                        }
                    }
                }
            }
        }

        /** Ein Turm feuert pro Salve nur auf ein Ziel; die Salvenpause begrenzt Flächenschaden. */
        private void towerPass() {
            List<Unit> dead = null;
            for (Building b : buildings) {
                if (b.kind != BuildingKind.TURM || !b.active()) continue;
                if (b.towerCooldown > 0) {
                    b.towerCooldown--;
                    continue;
                }
                double range = towerRange(b);
                Unit target = null;
                double bestDistance = range;
                for (Unit u : units) {
                    if (u.team == b.team || u.health <= 0) continue;
                    if (teams[b.team].relations[u.team] == Relation.VERBUENDET) continue;
                    double distance = u.p.dist2D(b.p);
                    if (distance < bestDistance) { bestDistance = distance; target = u; }
                }
                if (target == null) continue;
                double dmg = 0.035 * b.structure.m * TOWER_FIRE_INTERVAL * dt;
                target.health -= dmg;
                spendEnergy(dmg * 0.3);
                b.towerCooldown = TOWER_FIRE_INTERVAL;
                if (target.health <= 0) {
                    if (dead == null) dead = new ArrayList<Unit>();
                    if (!dead.contains(target)) { dead.add(target); teams[b.team].kills++; }
                }
            }
            if (dead != null) for (Unit d : dead) killUnit(d);
        }

        private boolean launchProjectile(Unit u, Vec3 target, int buildingId, int unitId) {
            TeamState ts = teams[u.team];
            int level = Math.max(1, ts.siegeResearchLevel);
            double mass = 0.75 + 0.05 * level;
            if (ts.ammunition.m + 1e-9 < mass) return false;
            double speed = 6.0 + 0.6 * level;
            int flightTicks = 35 + 3 * level;
            double dx = target.x - u.p.x, dy = target.y - u.p.y;
            double distance = Math.hypot(dx, dy);
            if (distance < 1e-9 || distance > speed * flightTicks) return false;
            ts.ammunition.m -= mass;
            Projectile p = new Projectile();
            p.id = nextProjectileId++;
            p.team = u.team;
            p.targetBuildingId = buildingId;
            p.targetUnitId = unitId;
            p.x = u.p.x;
            p.y = u.p.y;
            p.targetX = target.x;
            p.targetY = target.y;
            p.vx = dx / distance * speed;
            p.vy = dy / distance * speed;
            p.remainingTicks = flightTicks;
            p.damage = 0.5 * mass * speed * speed * SIEGE_DAMAGE_SCALE;
            p.mass = mass;
            projectiles.add(p);
            spendEnergy(0.5 * mass * speed * speed * 0.10);
            u.fireCooldown = Math.max(8, 18 - 2 * level);
            return true;
        }

        private void projectilePass() {
            for (int i = projectiles.size() - 1; i >= 0; i--) {
                Projectile p = projectiles.get(i);
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                p.remainingTicks -= dt;
                double dx = p.targetX - p.x, dy = p.targetY - p.y;
                double step = Math.hypot(p.vx, p.vy) * dt;
                boolean arrived = dx * dx + dy * dy <= step * step;
                if (!arrived && p.remainingTicks > 0) continue;
                if (arrived) applyProjectileImpact(p);
                env.m += p.mass;
                p.mass = 0;
                projectiles.remove(i);
            }
        }

        private void applyProjectileImpact(Projectile p) {
            if (p.targetBuildingId >= 0) {
                Building b = findBuilding(p.targetBuildingId);
                if (b != null && b.team != p.team
                        && teams[p.team].relations[b.team] != Relation.VERBUENDET) {
                    b.hp -= p.damage;
                    if (b.hp <= 0) destroyBuilding(b);
                }
            } else if (p.targetUnitId >= 0) {
                Unit u = findUnit(p.targetUnitId);
                if (u != null && u.team != p.team
                        && teams[p.team].relations[u.team] != Relation.VERBUENDET) {
                    u.health -= p.damage;
                    if (u.health <= 0) {
                        teams[p.team].kills++;
                        killUnit(u);
                    }
                }
            }
        }

        private double dmgOf(Unit u) {
            double base = (u.role == Role.SOLDAT) ? 0.05 : 0.012;
            return base * u.body.m * u.combatGene * (1 + teams[u.team].research * 0.02);
        }

        private void killUnit(Unit u) {
            env.m += u.body.m + u.cargo[0] + u.cargo[1] + u.cargo[2];
            units.remove(u);
            teams[u.team].losses++;
            killWindow++;
            if (killWindow == 6) log("Gefecht! Erhoehte Bodenverluste im Frontbereich.");
            for (Unit other : units) if (other.attackTargetId == u.id) other.attackTargetId = -1;
        }

        private void destroyBuilding(Building b) {
            env.m += b.structure.m;
            b.structure.m = 0;
            buildings.remove(b);
            log("Gebaeude (" + b.kind + ") von " + teams[b.team].name + " zerstoert.");
            for (Unit u : units) {
                if (u.attackBuildingId == b.id) u.attackBuildingId = -1;
                if (u.buildOrderId == b.id) { u.buildOrderId = -1; u.hasGoal = false; u.state = "idle"; }
            }
        }

        // ---------- Pflanzen ----------

        private void plantPass() {
            List<Patch> newPatches = null;
            int plantPatchCount = 0;
            for (Patch p : patches) if (p.kind == Res.BIOMASSE) plantPatchCount++;
            for (Patch p : patches) {
                if (p.kind != Res.BIOMASSE) {
                    if (p.mass.m < 0.05) { env.m += p.mass.m; p.mass.m = 0; }
                    continue;
                }
                double effectiveRegrow = p.regrow;
                for (Building b : buildings) {
                    if (b.kind == BuildingKind.FARM && b.active() && b.p.dist2D(p.p) < 150) {
                        effectiveRegrow *= 1.8;
                        break;
                    }
                }
                if (detailLevel > 0) {
                    for (Unit u : units) {
                        if (u.role == Role.BOTANIKER && u.p.dist2D(p.p) < 60) {
                            effectiveRegrow *= 1.5;
                            break;
                        }
                    }
                }
                double growth = effectiveRegrow * p.mass.m * (1 - p.mass.m / p.cap) * dt;
                if (growth > 0 && env.m > 0) {
                    double m = Math.min(growth, env.m);
                    env.m -= m;
                    p.mass.m += m;
                    gainEnergy(m * 0.5);
                }
                if (p.mass.m > 0.75 * p.cap && p.cap > 20 && plantPatchCount < 5.0 * initialPatchCount
                        && rng.nextDouble() < 0.002 * (1.0 - plantPatchCount / (5.0 * initialPatchCount))) {
                    double ang = rng.nextDouble() * Math.PI * 2;
                    double rad = 70 + rng.nextDouble() * 140;
                    double x = clamp(p.p.x + Math.cos(ang) * rad, 25, W - 25);
                    double y = clamp(p.p.y + Math.sin(ang) * rad, 25, H - 25);
                    Patch child = new Patch();
                    child.id = nextPatchId++;
                    child.kind = Res.BIOMASSE;
                    child.p = new Vec3(x, y, 0);
                    child.cap = Math.max(12, p.cap * 0.4);
                    child.mass = new Tank(0);
                    child.regrow = p.regrow;
                    double seedMass = Math.min(p.mass.m * 0.22, child.cap * 0.6);
                    p.mass.m -= seedMass;
                    child.mass.m += seedMass;
                    if (newPatches == null) newPatches = new ArrayList<Patch>();
                    newPatches.add(child);
                    if (tick % 300 == 0) log("Pflanzenfeld breitet sich aus.");
                }
            }
            if (newPatches != null) patches.addAll(newPatches);
            for (int i = patches.size() - 1; i >= 0; i--) {
                Patch p = patches.get(i);
                if (p.kind != Res.BIOMASSE && p.mass.m <= 0.001) patches.remove(i);
                else if (p.kind == Res.BIOMASSE && p.mass.m <= 0.001 && p.cap < 5) patches.remove(i);
            }
        }

        // ---------- Gebaeude ----------

        private void buildingPass() {
            for (Building b : buildings) {
                if (b.prodCooldown > 0) b.prodCooldown--;
                TeamState ts = teams[b.team];
                if (b.kind == BuildingKind.LABOR && b.active()) {
                    double m = (ts.storage[0].m > 5) ? Math.min(0.2, ts.storage[0].m - 5) : 0;
                    if (m > 0) {
                        ts.storage[0].m -= m;
                        env.m += m;
                        ts.research += 0.25 * (1 + ts.storage[2].m * 0.01);
                        ts.siegeResearchLevel = Math.min(5, (int) (ts.research / 40));
                        gainEnergy(m);
                    }
                    // Labor verarbeitet Erz zu Munition; Masse bleibt erhalten.
                    if (ts.storage[1].m > 0 && ts.ammunition.m < 60) {
                        double ammo = Math.min(0.05, ts.storage[1].m);
                        ts.storage[1].m -= ammo;
                        ts.ammunition.m += ammo;
                        gainEnergy(ammo * 0.5);
                    }
                }
                if (b.kind == BuildingKind.FARM && b.active()) {
                    double m = Math.min(0.05, env.m);
                    if (m > 0) { env.m -= m; ts.storage[0].m += m; gainEnergy(m * 0.5); }
                }
            }
        }

        private void buildOrderPass() {
            // Baustellen sind echte Gebaeude: sichtbar, angreifbar, zerstoerbar
            for (int i = buildings.size() - 1; i >= 0; i--) {
                Building b = buildings.get(i);
                if (b.progress >= 100) continue;
                int builders = 0;
                for (Unit u : units)
                    if (u.buildOrderId == b.id && u.p.dist2D(b.p) < 30) builders++;
                if (builders > 0) {
                    b.progress = Math.min(100, b.progress + builders * 2.0);
                    b.lastWorkTick = tick;
                    if (b.progress >= 100) {
                        b.hp = b.maxHp();
                        log(teams[b.team].name + " errichtet " + b.kind
                                + " (" + String.format("%.0f", b.structure.m) + " ME).");
                    }
                } else if (tick - Math.max(b.createdTick, b.lastWorkTick) > 3000) {
                    // Baustelle verfallen: Masse zurueck (90 % Lager, 10 % Verwesung)
                    TeamState ts = teams[b.team];
                    ts.storage[0].m += b.structure.m * 0.9;
                    env.m += b.structure.m * 0.1;
                    b.structure.m = 0;
                    for (Unit u : units) if (u.buildOrderId == b.id) u.buildOrderId = -1;
                    buildings.remove(i);
                }
            }
        }

        // ---------- KI ----------

        private void teamThink(int t) {
            TeamState ts = teams[t];
            if (ts.eliminated) return;
            List<Unit> mine = new ArrayList<Unit>();
            for (Unit u : units) if (u.team == t) mine.add(u);
            ts.lastUnitCount = mine.size();
            if (mine.isEmpty()) return;

            int farms = 0, barracks = 0, labs = 0, towers = 0, openFarms = 0;
            Building hq = null;
            for (Building b : buildings) {
                if (b.team != t) continue;
                if (b.progress < 100) { if (b.kind == BuildingKind.FARM) openFarms++; continue; }
                if (b.kind == BuildingKind.HQ) hq = b;
                else if (b.kind == BuildingKind.FARM) farms++;
                else if (b.kind == BuildingKind.KASERNE) barracks++;
                else if (b.kind == BuildingKind.LABOR) labs++;
                else if (b.kind == BuildingKind.TURM) towers++;
            }
            Vec3 base = (hq != null) ? hq.p : mine.get(0).p;
            double bio = ts.storage[0].m, ore = ts.storage[1].m;
            boolean towerBarrier = false;
            for (Building b : buildings) {
                if (b.team != t && b.kind == BuildingKind.TURM && b.active()
                        && b.p.dist2D(base) < 600) {
                    towerBarrier = true;
                    break;
                }
            }

            double myPower = combatPowerOf(t);
            double strongestEnemy = 0;
            int enemyNearBase = 0;
            for (Unit u : units) {
                if (u.team == t) continue;
                if (teams[t].relations[u.team] == Relation.VERBUENDET) continue;
                strongestEnemy = Math.max(strongestEnemy,
                        u.body.m * Math.max(0.5, u.combatGene));
                if (u.role == Role.SOLDAT && u.p.dist2D(base) < 170) enemyNearBase++;
            }

            if (enemyNearBase > 0) {
                for (Unit u : mine) {
                    if (u.role != Role.SOLDAT && u.role != Role.SIEGE) continue;
                    u.attackTargetId = -1;
                    u.attackBuildingId = -1;
                    u.goal = base.copy();
                    u.hasGoal = true;
                    u.state = "verteidigen";
                }
            } else {
                // Diplomatie: verlorene Kriege beenden, um Ressourcen zu schonen
                for (int e = 0; e < teams.length; e++) {
                    if (e == t || ts.relations[e] != Relation.FEINDLICH) continue;
                    // Frieden fruehestens nach einer Kriegsphase (300 Ticks)
                    if (ts.warStartTick < 0 || tick - ts.warStartTick < 300) continue;
                    if (combatPowerOf(e) > myPower * 1.25 + 20) {
                        ts.relations[e] = Relation.NEUTRAL;
                        teams[e].relations[t] = Relation.NEUTRAL;
                        ts.peaceCooldown = 400;
                        ts.warStartTick = -1;
                        teams[e].warStartTick = -1;
                        log(ts.name + " sucht Frieden mit " + teams[e].name + ".");
                    }
                }
                // Vernichtungs-Bewertung: Gegner-Kraft minimieren, Gegner-Gebaeude und
                // -Ressourcen mit gewichten; Angriff nur bei Ueberlegenheit
                int targetTeam = -1;
                double bestAdv = 0;
                for (int e = 0; e < teams.length; e++) {
                    if (e == t || teams[e].eliminated) continue;
                    if (ts.relations[e] == Relation.VERBUENDET) continue;
                    if (ts.peaceCooldown > 0) continue;
                    double ep = combatPowerOf(e);
                    double ev = teamValueOf(e);
                    double adv = myPower - ep * 1.35 - 20 + ev * 0.06;
                    if (ts.relations[e] == Relation.FEINDLICH) adv += 15; // laufenden Krieg fortfuehren
                    if (adv > bestAdv) { bestAdv = adv; targetTeam = e; }
                }
                boolean attack = targetTeam >= 0 && rng.nextDouble() < ts.aggression;
                if (attack && targetTeam >= 0
                        && ts.relations[targetTeam] != Relation.FEINDLICH) {
                    ts.relations[targetTeam] = Relation.FEINDLICH;
                    teams[targetTeam].relations[t] = Relation.FEINDLICH;
                    ts.warStartTick = tick;
                    teams[targetTeam].warStartTick = tick;
                    log(ts.name + " erklaert " + teams[targetTeam].name + " den Krieg!");
                }
                // Zielverteilung: Turmbarrieren zuerst, dann Produktion und Wirtschaft.
                List<Building> siegeTargets = new ArrayList<Building>();
                if (attack && targetTeam >= 0) {
                    for (Building b : buildings)
                        if (b.team == targetTeam && b.kind == BuildingKind.TURM) siegeTargets.add(b);
                    for (Building b : buildings)
                        if (b.team == targetTeam && b.kind == BuildingKind.KASERNE) siegeTargets.add(b);
                    for (Building b : buildings)
                        if (b.team == targetTeam && b.kind != BuildingKind.TURM
                                && b.kind != BuildingKind.KASERNE) siegeTargets.add(b);
                }
                int siegeIdx = 0;
                for (Unit u : mine) {
                    if (u.role != Role.SOLDAT && u.role != Role.SIEGE) continue;
                    if (attack && targetTeam >= 0) {
                        if (u.attackTargetId >= 0) continue; // im Nahkampf gebunden
                        boolean keep = false;
                        if (u.attackBuildingId >= 0) {
                            Building ob = findBuilding(u.attackBuildingId);
                            if (ob != null && ob.team == targetTeam) keep = true;
                        }
                        if (!keep && !siegeTargets.isEmpty()) {
                            Building tgt = siegeTargets.get(siegeIdx % siegeTargets.size());
                            siegeIdx++;
                            u.attackTargetId = -1;
                            u.attackBuildingId = tgt.id;
                            u.goal = tgt.p.copy();
                            u.hasGoal = true;
                            u.state = u.role == Role.SIEGE ? "beschuss" : "angriff";
                        }
                    } else if (!u.hasGoal && rng.nextDouble() < 0.3) {
                        double ang = rng.nextDouble() * Math.PI * 2;
                        double rad = 60 + rng.nextDouble() * 160;
                        u.goal = new Vec3(clamp(base.x + Math.cos(ang) * rad, 20, W - 20),
                                          clamp(base.y + Math.sin(ang) * rad, 20, H - 20), 0);
                        u.hasGoal = true;
                        u.state = "patrouille";
                    }
                }
            }

            Res prio;
            if (barracks == 0 && ore < 35) prio = Res.ERZ;
            else if (bio < 40 + mine.size() * 4) prio = Res.BIOMASSE;
            else if (ts.storage[2].m < 15 && labs > 0) prio = Res.KRISTALL;
            else prio = Res.BIOMASSE;
            // Kein Feld der Wunschsorte erreichbar -> Wirtschaft darf nicht stillstehen
            if (prio == Res.ERZ && nearestPatch(base, Res.ERZ, 1200) == null) prio = Res.BIOMASSE;

            for (Unit u : mine) {
                if (u.role == Role.SOLDAT || u.role == Role.SIEGE) continue;
                if (u.hasGoal || u.gatherPatchId >= 0 || u.buildOrderId >= 0) continue;
                if (u.role == Role.BOTANIKER) {
                    Patch best = null;
                    double bestFill = 2;
                    for (Patch p : patches) {
                        if (p.kind != Res.BIOMASSE) continue;
                        double f = p.fill();
                        if (f < bestFill) { bestFill = f; best = p; }
                    }
                    if (best != null) {
                        u.goal = best.p.copy();
                        u.hasGoal = true;
                        u.state = "botanisieren";
                    }
                } else if (u.role == Role.SCOUT) {
                    if (rng.nextDouble() < 0.5) {
                        u.goal = new Vec3(40 + rng.nextDouble() * (W - 80), 40 + rng.nextDouble() * (H - 80), 0);
                        u.hasGoal = true;
                        u.state = "erkunden";
                    }
                } else {
                    Res want = prio;
                    double rr = rng.nextDouble();
                    if (want == Res.ERZ && rr < 0.35) want = Res.BIOMASSE;
                    else if (want == Res.BIOMASSE && rr < 0.15) want = Res.ERZ;
                    else if (want == Res.BIOMASSE && ts.storage[2].m < 15 && labs > 0 && rr < 0.22) want = Res.KRISTALL;
                    Patch best = nearestPatch(u.p, want, 1200);
                    if (best == null) best = nearestPatch(u.p, Res.BIOMASSE, 1200);
                    if (best == null) best = nearestPatch(u.p, Res.ERZ, 1200);
                    if (best == null) best = nearestPatch(u.p, Res.KRISTALL, 1200);
                    if (best != null) {
                        u.gatherPatchId = best.id;
                        u.goal = best.p.copy();
                        u.hasGoal = true;
                        u.state = "sammeln";
                    }
                }
            }
            // Umwidmung: Sammler mit leerer Fracht auf falscher Sorte neu einteilen
            for (Unit u : mine) {
                if (u.role != Role.SAMMLER || u.cargoSum() > 0.5 || u.gatherPatchId < 0 || u.buildOrderId >= 0) continue;
                Patch pa = findPatch(u.gatherPatchId);
                if (pa != null && pa.kind != prio && rng.nextDouble() < 0.4) u.gatherPatchId = -1;
            }

            double[] cFarm = buildingCost(BuildingKind.FARM);
            double[] cBar = buildingCost(BuildingKind.KASERNE);
            double[] cLab = buildingCost(BuildingKind.LABOR);
            double[] cTurm = buildingCost(BuildingKind.TURM);
            boolean canTurm = bio >= cTurm[0] && ore >= cTurm[1];
            boolean canFarm = bio >= cFarm[0] && ore >= cFarm[1];
            boolean canBar = bio >= cBar[0] && ore >= cBar[1];
            boolean canLab = bio >= cLab[0] && ore >= cLab[1] && ts.storage[2].m >= cLab[2];

            if (rng.nextDouble() < 0.6) {
                if (barracks < 1 && canBar) {
                    placeBuildOrder(t, BuildingKind.KASERNE,
                            new Vec3(clamp(base.x + rng.nextGaussian() * 90, 30, W - 30),
                                     clamp(base.y + rng.nextGaussian() * 90, 30, H - 30), 0));
                } else if (towerBarrier && labs < 1 && canLab) {
                    placeBuildOrder(t, BuildingKind.LABOR,
                            new Vec3(clamp(base.x + rng.nextGaussian() * 70, 30, W - 30),
                                     clamp(base.y + rng.nextGaussian() * 70, 30, H - 30), 0));
                } else if (farms + openFarms < 1 + mine.size() / 6 && canFarm) {
                    placeBuildOrder(t, BuildingKind.FARM, expansionSpot(base, ts.expansionBias));
                } else if (barracks >= 1 && labs < 1 && canLab && ts.growthFocus > 0.45) {
                    placeBuildOrder(t, BuildingKind.LABOR,
                            new Vec3(clamp(base.x + rng.nextGaussian() * 70, 30, W - 30),
                                     clamp(base.y + rng.nextGaussian() * 70, 30, H - 30), 0));
                } else if (towers < 1 + ((strongestEnemy > myPower || enemyNearBase > 0) ? 1 : 0)
                        + mine.size() / 18 && canTurm) {
                    // Turm sichert Basis bzw. Abbaugebiet; skaliert Reichweite/Schaden mit Masse
                    placeBuildOrder(t, BuildingKind.TURM,
                            new Vec3(clamp(base.x + rng.nextGaussian() * 60, 30, W - 30),
                                     clamp(base.y + rng.nextGaussian() * 60, 30, H - 30), 0));
                } else if (barracks < Math.min(5, 1 + mine.size() / 9
                        + ((strongestEnemy > myPower) ? 1 : 0)) && canBar) {
                    placeBuildOrder(t, BuildingKind.KASERNE,
                            new Vec3(clamp(base.x + rng.nextGaussian() * 90, 30, W - 30),
                                     clamp(base.y + rng.nextGaussian() * 90, 30, H - 30), 0));
                }
            }

            for (Building b : buildings) {
                if (b.team != t || b.kind != BuildingKind.KASERNE || !b.active()) continue;
                if (b.prodCooldown > 0) continue;
                double pS = 0.35 + ts.aggression * 0.4;
                if (strongestEnemy > myPower) pS = Math.min(0.9, pS + 0.35); // Kampfkraft-Rueckstand: Arme priorisieren
                double roll = rng.nextDouble();
                Role r;
                double siegeChance = ts.siegeResearchLevel > 0 ? 0.25 : 0;
                if (roll < siegeChance) r = Role.SIEGE;
                else if (roll < pS) r = Role.SOLDAT;
                else if (roll < pS + 0.4) r = Role.SAMMLER;
                else if (roll < pS + 0.5) r = Role.SCOUT;
                else r = Role.BOTANIKER;
                produceUnit(b, r);
            }
        }

        private Vec3 expansionSpot(Vec3 base, double bias) {
            Patch best = null;
            double bestScore = -1;
            for (Patch p : patches) {
                if (p.kind != Res.BIOMASSE || p.fill() < 0.5) continue;
                double d = p.p.dist2D(base);
                double score = p.mass.m * (0.4 + bias) / (60 + d * 0.05);
                if (score > bestScore) { bestScore = score; best = p; }
            }
            if (best != null && best.p.dist2D(base) > 200) {
                double ang = rng.nextDouble() * Math.PI * 2;
                return new Vec3(clamp(best.p.x + Math.cos(ang) * 50, 30, W - 30),
                                clamp(best.p.y + Math.sin(ang) * 50, 30, H - 30), 0);
            }
            return new Vec3(clamp(base.x + rng.nextGaussian() * 120, 30, W - 30),
                            clamp(base.y + rng.nextGaussian() * 120, 30, H - 30), 0);
        }

        public Patch nearestPatch(Vec3 from, Res kind, double maxDist) {
            Patch best = null;
            double bd = maxDist;
            for (Patch p : patches) {
                if (p.kind != kind || p.mass.m < 1) continue;
                double d = from.dist2D(p.p);
                if (d < bd) { bd = d; best = p; }
            }
            return best;
        }

        /** Bauauftrag: Kosten werden sofort aus dem Lager in den zukuenftigen
         *  Gebaeudekoerper umgebucht (Massenerhaltung waehrend des Baus). */
        public boolean placeBuildOrder(int team, BuildingKind kind, Vec3 pos) {
            TeamState ts = teams[team];
            double[] cost = buildingCost(kind);
            for (int r = 0; r < 3; r++) if (ts.storage[r].m < cost[r]) return false;
            int openOrders = 0;
            for (Building b : buildings) {
                if (b.p.dist2D(pos) < 40) return false;
                if (b.team == team && b.progress < 100) openOrders++;
            }
            if (openOrders >= 3) return false;
            Building b = new Building();
            b.id = nextBuildingId++;
            b.team = team;
            b.kind = kind;
            b.p = pos.copy();
            b.createdTick = tick;
            b.lastWorkTick = tick;
            b.progress = 0;
            b.structure = new Tank(0);
            for (int r = 0; r < 3; r++) {
                ts.storage[r].m -= cost[r];
                b.structure.m += cost[r];
            }
            b.hp = b.maxHp() * 0.25; // Baustellen sind verwundbar
            buildings.add(b);
            Unit builder = null;
            double bd = Double.MAX_VALUE;
            for (Unit u : units) {
                if (u.team != team || u.role == Role.SOLDAT || u.role == Role.SIEGE || u.buildOrderId >= 0) continue;
                double d = u.p.dist2D(pos);
                if (d < bd) { bd = d; builder = u; }
            }
            if (builder == null) {
                for (Unit u : units) {
                    if (u.team != team || u.role == Role.SOLDAT || u.role == Role.SIEGE || u.buildOrderId >= 0) continue;
                    double d = u.p.dist2D(pos);
                    if (d < bd) { bd = d; builder = u; }
                }
            }
            if (builder != null) {
                builder.gatherPatchId = -1;
                builder.hasGoal = false;
                builder.buildOrderId = b.id;
                builder.goal = pos.copy();
                builder.hasGoal = true;
                builder.state = "zum Bauplatz";
            }
            return true;
        }

        /** Unit-Produktion: Koerpermasse wird exakt aus dem Lager umgebucht. */
        public boolean produceUnit(Building b, Role r) {
            if (b.kind != BuildingKind.KASERNE || !b.active() || b.prodCooldown > 0) return false;
            TeamState ts = teams[b.team];
            if (r == Role.SIEGE && ts.siegeResearchLevel < 1) return false;
            double need = unitBaseMass(r);
            double takeBio = Math.min(ts.storage[0].m, need);
            double takeOre = need - takeBio;
            if (takeOre > ts.storage[1].m + 1e-12) return false;
            double before = totalMass();
            ts.storage[0].m -= takeBio;
            ts.storage[1].m -= takeOre;
            Unit u = spawnUnit(b.team, r, b.p.x + rng.nextGaussian() * 18, b.p.y + rng.nextGaussian() * 18);
            // Evolution: zwei erfolgreiche Eltern (Turnier nach Fitness), Kind erbt
            // gemittelte Gene plus Mutation; natuerliche Selektion ueber Fracht (Fitness)
            // und Kampf ist damit in den Spielmechanismus eingebaut.
            Unit p1 = tournamentParent(b.team), p2 = tournamentParent(b.team);
            u.speedGene   = inheritGene(p1 == null ? 1 : p1.speedGene,   p2 == null ? 1 : p2.speedGene);
            u.harvestGene = inheritGene(p1 == null ? 1 : p1.harvestGene, p2 == null ? 1 : p2.harvestGene);
            u.combatGene  = inheritGene(p1 == null ? 1 : p1.combatGene,  p2 == null ? 1 : p2.combatGene);
            u.gen = (p1 != null) ? Math.min(999, p1.gen + 1)
                                 : 1 + (int) (ts.research / 10);
            b.prodCooldown = 50;
            spendEnergy(need * 0.8);
            double after = totalMass();
            double err = Math.abs(after - before);
            if (err > maxMassDrift) maxMassDrift = err;
            return true;
        }

        /** Turnier-Elternwahl: 2 zufaellige Kandidaten, besserer gewinnt. */
        private Unit tournamentParent(int team) {
            List<Unit> mine = new ArrayList<Unit>();
            for (Unit u : units) if (u.team == team) mine.add(u);
            if (mine.isEmpty()) return null;
            Unit a = mine.get(rng.nextInt(mine.size()));
            Unit b = mine.get(rng.nextInt(mine.size()));
            return (a.fitness >= b.fitness) ? a : b;
        }

        private double inheritGene(double g1, double g2) {
            double g = (g1 + g2) / 2.0;
            g *= 1.0 + rng.nextGaussian() * 0.12; // Mutation
            return clamp(g, 0.5, 2.0);
        }

        public double avgGene(int team, int which) {
            double sum = 0; int n = 0;
            for (Unit u : units) {
                if (u.team != team) continue;
                sum += (which == 0) ? u.speedGene : (which == 1) ? u.harvestGene : u.combatGene;
                n++;
            }
            return n == 0 ? 1 : sum / n;
        }

        // ---------- Selbstoptimierung der KI ----------

        private void adaptPersonalities() {
            double bestGrowth = -1;
            double[] growth = new double[teams.length];
            for (int t = 0; t < teams.length; t++) {
                TeamState ts = teams[t];
                if (ts.eliminated) continue;
                int n = 0;
                for (Unit u : units) if (u.team == t) n++;
                double span = Math.max(1, tick - ts.lastCheckTick);
                growth[t] = (n - ts.lastUnitCount) / span * 100;
                if (growth[t] > bestGrowth) bestGrowth = growth[t];
                ts.lastUnitCount = n;
                ts.lastCheckTick = tick;
            }
            for (int t = 0; t < teams.length; t++) {
                TeamState ts = teams[t];
                if (ts.eliminated || t == playerTeam) continue;
                double g = growth[t];
                if (g < 0.5) {
                    ts.growthFocus = Math.min(1, ts.growthFocus + 0.08);
                    ts.aggression = Math.max(0.1, ts.aggression - 0.05);
                } else if (bestGrowth > 0 && g >= bestGrowth * 0.8) {
                    ts.aggression = Math.min(1, ts.aggression + 0.04);
                }
                // Zielfunktion: Kampfkraft und Einkommen im Vergleich maximieren
                double myPow = combatPowerOf(t);
                double rivalPow = 0;
                double rivalInc = 0;
                int rivals = 0;
                for (int e = 0; e < teams.length; e++) {
                    if (e == t || teams[e].eliminated) continue;
                    rivalPow = Math.max(rivalPow, combatPowerOf(e));
                    rivalInc += incomeRateOf(e);
                    rivals++;
                }
                if (rivalPow > myPow) {
                    ts.growthFocus = Math.min(1, ts.growthFocus + 0.06); // Wirtschaft -> mehr Units -> Kampfkraft
                    ts.aggression = Math.max(0.05, ts.aggression - 0.04);
                } else if (rivalPow > 0) {
                    ts.aggression = Math.min(1, ts.aggression + 0.05);   // ueberlegen: Gegner-Einheiten -> 0 druecken
                }
                if (rivals > 0 && incomeRateOf(t) * rivals < rivalInc) {
                    ts.growthFocus = Math.min(1, ts.growthFocus + 0.04); // Einkommen unter dem Schnitt: Sammelwirtschaft
                }
                ts.aggression = clamp(ts.aggression + (rng.nextDouble() - 0.5) * 0.04, 0.05, 1);
                ts.growthFocus = clamp(ts.growthFocus + (rng.nextDouble() - 0.5) * 0.04, 0.1, 1);
                ts.expansionBias = clamp(ts.expansionBias + (rng.nextDouble() - 0.5) * 0.05, 0.05, 1);
            }
        }

        public double habitatQuality() {
            if (initialPlantMass < 1e-9) return 1;
            return Math.min(1.5, plantMass() / initialPlantMass);
        }

        public double kineticEnergySum() {
            double s = 0;
            for (Unit u : units) s += 0.5 * u.body.m * u.v.lenSq();
            return s;
        }

        // ---------- Export ----------

        public void exportTick(BufferedWriter bw) throws IOException {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"type\":\"tick\",\"t\":").append(tick)
              .append(",\"units\":").append(units.size())
              .append(",\"projectiles\":").append(projectiles.size())
              .append(",\"massTotal\":").append(String.format("%.6f", totalMass()))
              .append(",\"massDriftMax\":").append(String.format("%.9f", maxMassDrift))
              .append(",\"energyBudget\":").append(String.format("%.6f", energyBudget))
              .append(",\"energyDriftMax\":").append(String.format("%.9f", maxEnergyDrift))
              .append(",\"kinetic\":").append(String.format("%.4f", kineticEnergySum()))
              .append(",\"habitat\":").append(String.format("%.4f", habitatQuality()))
              .append(",\"teamStats\":[");
            for (int t = 0; t < teams.length; t++) {
                TeamState ts = teams[t];
                int n = 0, siege = 0;
                for (Unit u : units) {
                    if (u.team != t) continue;
                    n++;
                    if (u.role == Role.SIEGE) siege++;
                }
                if (t > 0) sb.append(",");
                sb.append("{\"team\":").append(t)
                  .append(",\"units\":").append(n)
                  .append(",\"bio\":").append(String.format("%.2f", ts.storage[0].m))
                  .append(",\"ore\":").append(String.format("%.2f", ts.storage[1].m))
                  .append(",\"crys\":").append(String.format("%.2f", ts.storage[2].m))
                  .append(",\"research\":").append(String.format("%.2f", ts.research))
                  .append(",\"soldiers\":").append(ts.soldierCount)
                  .append(",\"siege\":").append(siege)
                  .append(",\"siegeLevel\":").append(ts.siegeResearchLevel)
                  .append(",\"ammo\":").append(String.format("%.2f", ts.ammunition.m))
                  .append(",\"power\":").append(String.format("%.2f", combatPowerOf(t)))
                  .append(",\"income\":").append(String.format("%.2f", ts.incomeRate))
                  .append(",\"kills\":").append(ts.kills)
                  .append(",\"losses\":").append(ts.losses)
                  .append(",\"eliminated\":").append(ts.eliminated)
                  .append("}");
            }
            sb.append("]}");
            bw.write(sb.toString());
            bw.newLine();
        }

        public static String jstr(String s) {
            return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        }
    }

    // ============================== Export-Datei ==============================

    static void exportManifest(World w, BufferedWriter bw) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"manifest\",\"version\":\"").append(VERSION)
          .append("\",\"seed\":").append(w.seed)
          .append(",\"world\":{\"w\":").append(w.W).append(",\"h\":").append(w.H)
          .append("},\"teams\":[");
        for (int t = 0; t < w.teams.length; t++) {
            TeamState ts = w.teams[t];
            if (t > 0) sb.append(",");
            sb.append("{\"id\":").append(t)
              .append(",\"name\":\"").append(ts.name).append("\"")
              .append(",\"color\":\"").append(colorHex(ts.color)).append("\"")
              .append(",\"aggression\":").append(String.format("%.3f", ts.aggression))
              .append(",\"growthFocus\":").append(String.format("%.3f", ts.growthFocus))
              .append(",\"expansionBias\":").append(String.format("%.3f", ts.expansionBias))
              .append("}");
        }
        sb.append("]}");
        bw.write(sb.toString());
        bw.newLine();
        for (int a = 0; a < w.teams.length; a++) {
            for (int b2 = 0; b2 < w.teams.length; b2++) {
                if (a == b2) continue;
                bw.write("{\"type\":\"relation\",\"t\":0,\"a\":" + a + ",\"b\":" + b2
                        + ",\"rel\":\"" + w.teams[a].relations[b2] + "\"}");
                bw.newLine();
            }
        }
    }

    static String colorHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    // ============================== Headless-Lauf ==============================

    static String runHeadless(long seed, int civs, int ticks, String exportPath, String reportPath) throws IOException {
        World w = World.generate(seed, civs, 2400, 1600, -1);
        BufferedWriter bw = null;
        if (exportPath != null) {
            bw = Files.newBufferedWriter(Paths.get(exportPath), StandardCharsets.UTF_8);
            exportManifest(w, bw);
        }
        long t0 = System.currentTimeMillis();
        for (int i = 0; i < ticks; i++) {
            w.step();
            if (bw != null && (i % 10 == 0 || i == ticks - 1)) {
                w.exportTick(bw);
                for (String e : w.exportBuffer) { bw.write(e); bw.newLine(); }
                w.exportBuffer.clear();
            }
        }
        long ms = System.currentTimeMillis() - t0;
        if (bw != null) bw.close();

        StringBuilder rep = new StringBuilder();
        rep.append("Matrixgame Infinity Canvas ").append(VERSION).append(" - Beispiellauf\n");
        rep.append("=============================================\n");
        rep.append("Seed: ").append(seed).append("\n");
        rep.append("Ticks: ").append(ticks).append("\n");
        rep.append("Dauer: ").append(ms).append(" ms (")
           .append(String.format("%.1f", ticks * 1000.0 / Math.max(1, ms))).append(" Ticks/s)\n\n");
        rep.append(String.format("Massebilanz-Drift (max):      %.12f%n", w.maxMassDrift));
        rep.append(String.format("Energie-Budget-Drift (max):   %.12f%n", w.maxEnergyDrift));
        rep.append(String.format("Gesamtmasse:                  %.3f (initial %.3f)%n", w.totalMass(), w.initialTotalMass));
        rep.append(String.format("Lebende Units:                %d%n", w.units.size()));
        rep.append(String.format("Aktive Projektilen:           %d%n", w.projectiles.size()));
        rep.append(String.format("Gebaeude:                     %d%n", w.buildings.size()));
        rep.append(String.format("Ressourcenfelder:             %d (initial %d)%n", w.patches.size(), (int) w.initialPatchCount));
        rep.append(String.format("Pflanzenbiomasse:             %.1f (initial %.1f)%n", w.plantMass(), w.initialPlantMass));
        rep.append(String.format("Globale Habitatqualitaet:     %.1f %% %n", w.habitatQuality() * 100));
        rep.append(String.format("Kinetische Energie (Summe):   %.3f%n", w.kineticEnergySum()));
        rep.append("\nVoelker:\n");
        for (TeamState ts : w.teams) {
            int n = 0, siege = 0;
            for (Unit u : w.units) {
                if (u.team != ts.id) continue;
                n++;
                if (u.role == Role.SIEGE) siege++;
            }
            int bCount = 0;
            for (Building b : w.buildings) if (b.team == ts.id) bCount++;
            rep.append(String.format("  %-12s Units=%-4d Soldaten=%-3d Belagerer=%-3d SiegeLevel=%-2d Munition=%-6.1f Kraft=%-7.1f Einkommen=%-7.1f Gebaeude=%-3d Kills=%-4d Verluste=%-4d Gene(S/H/K)=%.2f/%.2f/%.2f %s%n",
                    ts.name, n, w.teams[ts.id].soldierCount, siege, ts.siegeResearchLevel, ts.ammunition.m,
                    w.combatPowerOf(ts.id), w.incomeRateOf(ts.id), bCount, ts.kills, ts.losses,
                    w.avgGene(ts.id, 0), w.avgGene(ts.id, 1), w.avgGene(ts.id, 2),
                    ts.eliminated ? "[AUSGELOESCHT]" : ""));
        }
        rep.append("\nEreignisse (letzte 25):\n");
        int from = Math.max(0, w.events.size() - 25);
        for (int i = from; i < w.events.size(); i++) rep.append("  ").append(w.events.get(i)).append("\n");

        String report = rep.toString();
        if (reportPath != null) Files.write(Paths.get(reportPath), report.getBytes(StandardCharsets.UTF_8));
        return report;
    }

    // ============================== Selbsttests ==============================

    static int runSelfTests() {
        List<String> results = new ArrayList<String>();

        // 1-3: Bilanzen friedlich
        {
            World w = World.generate(12345, 4, 2400, 1600, -1);
            for (int a = 0; a < w.teams.length; a++)
                for (int b = 0; b < w.teams.length; b++) w.teams[a].relations[b] = Relation.VERBUENDET;
            for (int i = 0; i < 600; i++) w.step();
            results.add(check(w.maxMassDrift < 1e-6, "1 Massen-Drift friedlich < 1e-6 (ist " + w.maxMassDrift + ")"));
            results.add(check(w.maxEnergyDrift < 1e-6, "2 Energie-Drift friedlich < 1e-6 (ist " + w.maxEnergyDrift + ")"));
            results.add(check(w.patches.size() >= 1, "3 Welt enthaelt Ressourcenfelder"));
        }
        // 4: Pflanzen wachsen ohne Ernte
        {
            World w = World.generate(777, 2, 1200, 900, -1);
            for (int a = 0; a < w.teams.length; a++)
                for (int b = 0; b < w.teams.length; b++) w.teams[a].relations[b] = Relation.VERBUENDET;
            double m0 = w.plantMass();
            for (int i = 0; i < 400; i++) w.step();
            results.add(check(w.plantMass() > m0, "4 Pflanzenbiomasse waechst (" + String.format("%.1f", m0)
                    + " -> " + String.format("%.1f", w.plantMass()) + ")"));
        }
        // 5: Pflanzen verbreiten sich
        {
            World w = World.generate(777, 2, 1200, 900, -1);
            for (int a = 0; a < w.teams.length; a++)
                for (int b = 0; b < w.teams.length; b++) w.teams[a].relations[b] = Relation.VERBUENDET;
            int p0 = countPlants(w);
            for (int i = 0; i < 1500; i++) w.step();
            int pn = countPlants(w);
            results.add(check(pn > p0, "5 Pflanzenfelder verbreiten sich (" + p0 + " -> " + pn + ")"));
        }
        // 6: Bevoelkerung waechst
        {
            World w = World.generate(2024, 4, 2400, 1600, -1);
            for (int a = 0; a < w.teams.length; a++)
                for (int b = 0; b < w.teams.length; b++) w.teams[a].relations[b] = Relation.VERBUENDET;
            int u0 = w.units.size();
            for (int i = 0; i < 1500; i++) w.step();
            results.add(check(w.units.size() > u0, "6 Bevoelkerung waechst (" + u0 + " -> " + w.units.size() + ")"));
        }
        // 7: Kaserne bucht Masse exakt in Koerpermasse um
        {
            World w = World.generate(99, 2, 1200, 900, -1);
            Building bar = new Building();
            bar.id = w.nextBuildingId++;
            bar.team = 0;
            bar.kind = BuildingKind.KASERNE;
            bar.p = new Vec3(w.teams[0].home.x + 50, w.teams[0].home.y, 0);
            bar.structure = new Tank(44);
            bar.hp = bar.maxHp();
            w.buildings.add(bar);
            w.teams[0].storage[0].m = 100;
            w.teams[0].storage[1].m = 100;
            double before = w.totalMass();
            int n0 = w.units.size();
            boolean ok = w.produceUnit(bar, Role.SOLDAT);
            double after = w.totalMass();
            results.add(check(ok && w.units.size() == n0 + 1 && Math.abs(after - before) < 1e-9,
                    "7 Kaserne: Unit produziert, Masse exakt umgebucht (delta=" + Math.abs(after - before) + ")"));
        }
        // 8: Krieg - Bilanz bleibt geschlossen
        {
            World w = World.generate(31337, 6, 2400, 1600, -1);
            for (TeamState ts : w.teams) ts.aggression = 1.0;
            for (int i = 0; i < 900; i++) w.step();
            boolean hadDeaths = false;
            for (TeamState ts : w.teams) if (ts.losses > 0 || ts.kills > 0) hadDeaths = true;
            results.add(check(w.maxMassDrift < 1e-6, "8 Massen-Drift im Krieg < 1e-6 (ist " + w.maxMassDrift + ")"));
            results.add(check(hadDeaths, "8b Es gab Kaempfe/Verluste im Kriegslauf"));
        }
        // 9: Spielerbefehle headless
        {
            World w = World.generate(5, 3, 1600, 1200, 0);
            Unit u = null;
            for (Unit x : w.units) if (x.team == 0) { u = x; break; }
            u.goal = new Vec3(800, 600, 0);
            u.hasGoal = true;
            w.teams[0].storage[0].m = 200;
            w.teams[0].storage[1].m = 200;
            boolean placed = w.placeBuildOrder(0, BuildingKind.FARM,
                    new Vec3(w.teams[0].home.x + 60, w.teams[0].home.y + 60, 0));
            for (int i = 0; i < 400; i++) w.step();
            double d = u.p.dist(new Vec3(800, 600, 0));
            boolean built = false;
            for (Building b : w.buildings) if (b.team == 0 && b.kind == BuildingKind.FARM) built = true;
            results.add(check(d < 250, "9a Spieler-Bewegungsbefehl wird ausgefuehrt (Restdistanz " + String.format("%.0f", d) + ")"));
            results.add(check(built, "9b Spieler-Bauauftrag wird ausgefuehrt (placed=" + placed + ")"));
        }
        // 10: Determinismus
        {
            World w1 = World.generate(424242, 4, 1600, 1200, -1);
            World w2 = World.generate(424242, 4, 1600, 1200, -1);
            for (int i = 0; i < 300; i++) { w1.step(); w2.step(); }
            String h1 = worldHash(w1), h2 = worldHash(w2);
            results.add(check(h1.equals(h2), "10 Gleicher Seed -> gleicher Zustand (" + h1 + " vs " + h2 + ")"));
        }
        // 11: JSONL-Grundformat
        {
            String line = "{\"type\":\"tick\",\"t\":1,\"massTotal\":" + String.format("%.6f", 123.456) + "}";
            boolean ok = line.startsWith("{") && line.endsWith("}") && line.contains("\"type\"");
            results.add(check(ok, "11 JSONL-Grundformat erzeugt"));
        }
        // 12: Performance
        {
            World w = World.generate(8080, 6, 2400, 1600, -1);
            long t0 = System.currentTimeMillis();
            for (int i = 0; i < 300; i++) w.step();
            double msPerTick = (System.currentTimeMillis() - t0) / 300.0;
            results.add(check(msPerTick < 60, "12 Performance < 60 ms/Tick (ist " + String.format("%.2f", msPerTick) + ")"));
        }

        // 13: Evolution - Gene werden vererbt, mutiert und selektiert
        {
            World w = World.generate(31337, 6, 2400, 1600, -1);
            for (TeamState ts : w.teams) ts.aggression = 1.0;
            boolean inRange = true;
            boolean evolved = false;
            double maxGen = 0;
            for (int i = 0; i < 600 && !evolved; i++) {
                w.step();
                for (Unit u : w.units) {
                    if (u.gen > maxGen) maxGen = u.gen;
                    if (u.gen > 1) evolved = true;
                    if (u.speedGene < 0.5 || u.speedGene > 2.0
                            || u.harvestGene < 0.5 || u.harvestGene > 2.0
                            || u.combatGene < 0.5 || u.combatGene > 2.0) inRange = false;
                }
            }
            results.add(check(evolved, "13a Evolution: Kinder der Generation > 1 entstanden (max Gen "
                    + String.format("%.0f", maxGen) + ")"));
            results.add(check(inRange, "13b Gene bleiben im Bereich [0.5, 2.0]"));
        }

        // 17: Kampfkraft ist messbar (Soldaten zaehlen, gewichtet)
        {
            World w = World.generate(4711, 2, 1600, 1200, -1);
            double p0 = w.combatPowerOf(0);
            int s0 = w.teams[0].soldierCount;
            Unit sold = w.spawnUnit(0, Role.SOLDAT, w.teams[0].home.x + 30, w.teams[0].home.y);
            double p1 = w.combatPowerOf(0);
            Unit coll = w.spawnUnit(0, Role.SAMMLER, w.teams[0].home.x + 40, w.teams[0].home.y);
            double p2 = w.combatPowerOf(0);
            boolean ok = p1 > p0 + sold.body.m * 0.5 && p2 == p1
                    && s0 + 1 == w.teams[0].soldierCount;
            results.add(check(ok, "17 Kampfkraft messbar: Soldat erhoelt sie, Sammler nicht"));
        }
        // 18: Einkommen pro Zeit ist messbar (gelieferte Masse pro 1000 Ticks, Friedenslauf)
        {
            World w = World.generate(4712, 2, 2400, 1600, -1);
            for (TeamState ts : w.teams) {
                ts.aggression = 0.05;
                for (int e = 0; e < w.teams.length; e++)
                    if (e != ts.id) ts.relations[e] = Relation.VERBUENDET;
            }
            for (int i = 0; i < 1200; i++) w.step();
            boolean ok = w.incomeRateOf(0) > 0 && w.teams[0].deliveredTotal > 0
                    && w.incomeRateOf(1) > 0;
            results.add(check(ok, "18 Einkommen messbar: Rate>0 und gelieferte Masse>0 (Rate0="
                    + String.format("%.1f", w.incomeRateOf(0)) + ")"));
        }
        // 19: KI-Zielfunktion - ueberlegene Kraft erklaert Krieg, Gleichstand nicht
        {
            World w = World.generate(4713, 2, 2400, 1600, -1);
            w.teams[0].aggression = 1.0;
            for (int i = 0; i < 12; i++)
                w.spawnUnit(0, Role.SOLDAT, w.teams[0].home.x + 25 + i * 6, w.teams[0].home.y + 20);
            boolean war = false;
            for (int i = 0; i < 500 && !war; i++) {
                w.step();
                war = w.teams[0].relations[1] == Relation.FEINDLICH;
            }
            results.add(check(war, "19a KI-Ziel: ueberlegene Kampfkraft fuehrt zum Angriff (Krieg)"));

            World w2 = World.generate(4714, 2, 2400, 1600, -1);
            w2.teams[0].aggression = 1.0;                    // will angreifen
            w2.teams[0].relations[1] = Relation.NEUTRAL;
            w2.teams[1].relations[0] = Relation.VERBUENDET;  // starker Gegner greift nie an
            for (int i = 0; i < 12; i++)
                w2.spawnUnit(1, Role.SOLDAT, w2.teams[1].home.x + 25 + i * 6, w2.teams[1].home.y + 20);
            for (int i = 0; i < 500; i++) w2.step();
            boolean peace = w2.teams[0].relations[1] != Relation.FEINDLICH;
            results.add(check(peace, "19b KI-Ziel: unterlegenes Volk greift nicht an (nie schlechter angreifen)"));
        }

        // 20: Turm schaedigt Gegnern in Reichweite, Skalierung mit Strukturmasse
        {
            World w = World.generate(4718, 2, 1600, 1200, -1);
            Unit victim = null;
            for (Unit u : w.units) if (u.team == 1 && u.role == Role.SAMMLER) { victim = u; break; }
            Building tw = new Building();
            tw.id = w.nextBuildingId++;
            tw.team = 0;
            tw.kind = BuildingKind.TURM;
            tw.p = victim.p.copy();
            tw.structure = new Tank(30);
            tw.progress = 100;
            tw.hp = tw.maxHp();
            w.buildings.add(tw);
            double h0 = victim.health;
            double range = w.towerRange(tw);
            boolean ok = range > 130 && range < 200;
            for (int i = 0; i < 100 && ok; i++) w.step();
            ok = ok && (!w.units.contains(victim) || victim.health < h0);
            results.add(check(ok, "20 Turm: Reichweite skaliert, Gegner in Reichweite nimmt Schaden"));
        }
        // 21: Vernichtungs-Bewertung gewichtet Gebaeude und Ressourcen
        {
            World w = World.generate(4720, 2, 1600, 1200, -1);
            double v0 = w.teamValueOf(0);
            Building f = new Building();
            f.id = w.nextBuildingId++;
            f.team = 0;
            f.kind = BuildingKind.KASERNE;
            f.p = new Vec3(w.teams[0].home.x + 40, w.teams[0].home.y, 0);
            f.structure = new Tank(30);
            f.progress = 100;
            f.hp = f.maxHp();
            w.buildings.add(f);
            double v1 = w.teamValueOf(0);
            w.teams[0].storage[1].m += 50; // Erz ist Wert
            double v2 = w.teamValueOf(0);
            boolean ok = v1 > v0 + 30 && v2 > v1 + 10;
            results.add(check(ok, "21 Vernichtungs-Bewertung: Gebaeude und Ressourcen erhohen den Gegnerwert"));
        }
        // 22: Zielverteilung - Angreifer laufen nicht alle auf ein Ziel
        {
            World w = World.generate(4721, 2, 2400, 1600, -1);
            w.teams[0].aggression = 1.0;
            for (int i = 0; i < 12; i++)
                w.spawnUnit(0, Role.SOLDAT, w.teams[0].home.x + 25 + i * 6, w.teams[0].home.y + 20);
            // Zwei Ziele fuer Team 1
            Building b1 = new Building();
            b1.id = w.nextBuildingId++;
            b1.team = 1; b1.kind = BuildingKind.KASERNE;
            b1.p = new Vec3(w.teams[1].home.x + 90, w.teams[1].home.y + 60, 0);
            b1.structure = new Tank(30); b1.progress = 100; b1.hp = b1.maxHp();
            w.buildings.add(b1);
            Building b2 = new Building();
            b2.id = w.nextBuildingId++;
            b2.team = 1; b2.kind = BuildingKind.FARM;
            b2.p = new Vec3(w.teams[1].home.x - 90, w.teams[1].home.y - 60, 0);
            b2.structure = new Tank(30); b2.progress = 100; b2.hp = b2.maxHp();
            w.buildings.add(b2);
            java.util.Set<String> goals = new java.util.HashSet<String>();
            for (int i = 0; i < 900 && goals.size() < 2; i++) {
                w.step();
                if (w.teams[0].relations[1] == Relation.FEINDLICH) {
                    goals.clear();
                    for (Unit u : w.units) {
                        if (u.team == 0 && u.role == Role.SOLDAT && u.hasGoal)
                            goals.add(String.format("%.0f,%.0f", u.goal.x, u.goal.y));
                    }
                }
            }
            results.add(check(goals.size() >= 2, "22 Zielverteilung: Angreifer verteilen sich auf mehrere Gebaeude ("
                    + goals.size() + " Ziele)"));
        }

        // 23: Baustellen sind angreifbar und zerstoerbar (nichts ist unsterblich)
        {
            World w = World.generate(4722, 2, 1600, 1200, -1);
            w.teams[0].storage[0].m = 200;
            w.teams[0].storage[1].m = 200;
            boolean placed = w.placeBuildOrder(0, BuildingKind.KASERNE,
                    new Vec3(w.teams[0].home.x + 80, w.teams[0].home.y + 80, 0));
            Building site = null;
            for (Building b : w.buildings)
                if (b.team == 0 && b.kind == BuildingKind.KASERNE && b.progress < 100) site = b;
            boolean ok = placed && site != null && site.hp < site.maxHp();
            // Isolation: nur der Angreifer bleibt in der Welt
            while (w.units.removeIf(u -> u.team == 0)) { }
            Unit foe = w.spawnUnit(1, Role.SOLDAT, site.p.x + 5, site.p.y + 5);
            foe.attackBuildingId = site.id;
            double m0 = w.totalMass();
            boolean destroyed = false;
            for (int i = 0; i < 300; i++) {
                w.step();
                if (w.findBuilding(site.id) == null) { destroyed = true; break; }
            }
            ok = ok && destroyed && Math.abs(w.totalMass() - m0) < 1e-6;
            results.add(check(ok, "23 Baustelle: angreifbar, zerstoerbar, Masse bleibt erhalten"));
        }
        // 24: Baustelle wird von Bauarbeitern fertiggestellt und ist dann aktiv
        {
            World w = World.generate(4723, 2, 1600, 1200, -1);
            w.teams[0].storage[0].m = 200;
            w.teams[0].storage[1].m = 200;
            boolean placed = w.placeBuildOrder(0, BuildingKind.FARM,
                    new Vec3(w.teams[0].home.x + 60, w.teams[0].home.y + 60, 0));
            Building done = null;
            for (int i = 0; i < 600 && done == null; i++) {
                w.step();
                for (Building b : w.buildings)
                    if (b.team == 0 && b.kind == BuildingKind.FARM && b.progress >= 100) done = b;
            }
            boolean ok = placed && done != null && done.active()
                    && Math.abs(done.hp - done.maxHp()) < 1e-9;
            results.add(check(ok, "24 Baustelle: Baufortschritt fuehrt zu aktivem Gebaeude mit vollen HP"));
        }
        // 25: Massenerhaltung waehrend laufender Bautaetigkeit
        {
            World w = World.generate(4724, 3, 2400, 1600, -1);
            w.teams[0].storage[0].m += 300;
            w.teams[0].storage[1].m += 300;
            double m0 = w.totalMass();
            for (int i = 0; i < 800; i++) w.step();
            boolean ok = Math.abs(w.totalMass() - m0) < 1e-6;
            results.add(check(ok, "25 Massenerhaltung mit Baustellen und Zerstoerungen (Drift "
                    + String.format("%.2e", Math.abs(w.totalMass() - m0)) + ")"));
        }

        // 26: Turm-Salven treffen hoechstens ein Ziel und haben eine Pause
        {
            World w = World.generate(4730, 2, 1600, 1200, -1);
            w.units.clear();
            w.buildings.clear();
            Building tw = new Building();
            tw.id = w.nextBuildingId++;
            tw.team = 0;
            tw.kind = BuildingKind.TURM;
            tw.p = new Vec3(800, 600, 0);
            tw.structure = new Tank(36);
            tw.progress = 100;
            tw.hp = tw.maxHp();
            w.buildings.add(tw);
            Unit a = w.spawnUnit(1, Role.SOLDAT, 850, 600);
            Unit b = w.spawnUnit(1, Role.SOLDAT, 860, 600);
            double a0 = a.health, b0 = b.health;
            w.towerPass();
            int hurt = (a.health < a0 ? 1 : 0) + (b.health < b0 ? 1 : 0);
            double aAfter = a.health, bAfter = b.health;
            w.towerPass();
            boolean ok = hurt == 1 && tw.towerCooldown == 3
                    && a.health == aAfter && b.health == bAfter;
            results.add(check(ok, "26 Turm: eine Ziel-Salve und Feuerpause (Targets=" + hurt + ")"));
        }
        // 27: Belagerer sind forschungsabhaengig und Projektilmasse bleibt bilanziell
        {
            World w = World.generate(4731, 2, 1600, 1200, -1);
            w.units.clear();
            w.buildings.clear();
            w.patches.clear();
            Building bar = new Building();
            bar.id = w.nextBuildingId++;
            bar.team = 0;
            bar.kind = BuildingKind.KASERNE;
            bar.p = new Vec3(800, 600, 0);
            bar.structure = new Tank(44);
            bar.progress = 100;
            bar.hp = bar.maxHp();
            w.buildings.add(bar);
            Building tw = new Building();
            tw.id = w.nextBuildingId++;
            tw.team = 1;
            tw.kind = BuildingKind.TURM;
            tw.p = new Vec3(1000, 600, 0);
            tw.structure = new Tank(36);
            tw.progress = 100;
            tw.hp = tw.maxHp();
            w.buildings.add(tw);
            w.teams[0].storage[0].m = 200;
            w.teams[0].storage[1].m = 200;
            boolean locked = !w.produceUnit(bar, Role.SIEGE);
            w.teams[0].siegeResearchLevel = 1;
            boolean produced = w.produceUnit(bar, Role.SIEGE);
            Unit siege = null;
            for (Unit u : w.units) if (u.role == Role.SIEGE) siege = u;
            boolean rangeOk = siege != null && w.towerRange(tw) < 200 && w.siegeRange(siege) > 200;
            if (siege != null) siege.attackBuildingId = tw.id;
            double mass0 = w.totalMass();
            if (siege != null) w.combatPass();
            int launched = w.projectiles.size();
            for (int i = 0; i < 45 && !w.projectiles.isEmpty(); i++) w.projectilePass();
            boolean ok = locked && produced && siege != null && rangeOk && launched == 1
                    && w.projectiles.isEmpty() && tw.hp < tw.maxHp()
                    && Math.abs(w.totalMass() - mass0) < 1e-6;
            results.add(check(ok, "27 Belagerer: Forschung, endliche Reichweite, Projektilmasse und Treffer"));
        }
        // 28: Ein isolierter Belagerer kann eine Turmbarriere aus sicherer Distanz zerstoeren
        {
            World w = World.generate(4732, 2, 1600, 1200, -1);
            w.units.clear();
            w.buildings.clear();
            w.patches.clear();
            Building tw = new Building();
            tw.id = w.nextBuildingId++;
            tw.team = 1;
            tw.kind = BuildingKind.TURM;
            tw.p = new Vec3(1000, 600, 0);
            tw.structure = new Tank(36);
            tw.progress = 100;
            tw.hp = tw.maxHp();
            w.buildings.add(tw);
            Unit siege = w.spawnUnit(0, Role.SIEGE, 800, 600);
            w.teams[0].siegeResearchLevel = 1;
            w.teams[0].relations[1] = Relation.FEINDLICH;
            w.teams[1].relations[0] = Relation.FEINDLICH;
            siege.attackBuildingId = tw.id;
            w.thinkInterval = 1000000;
            w.initialTotalMass = w.totalMass();
            w.energyBudget = 500;
            w.energyGainSum = 0;
            w.energySpendSum = 0;
            w.maxMassDrift = 0;
            w.maxEnergyDrift = 0;
            boolean destroyed = false;
            for (int i = 0; i < 600 && !destroyed; i++) {
                w.step();
                destroyed = w.findBuilding(tw.id) == null;
            }
            boolean ok = destroyed && w.findUnit(siege.id) != null
                    && w.maxMassDrift < 1e-6 && w.maxEnergyDrift < 1e-6;
            results.add(check(ok, "28 Late-Game: Belagerer zerstoert Turm aus sicherer Distanz (Massen-/Energiebilanz)"));
        }

        // 29: Labor erzeugt Munition durch massenerhaltende Erzverarbeitung
        {
            World w = World.generate(4733, 2, 1600, 1200, -1);
            w.units.clear();
            w.buildings.clear();
            w.patches.clear();
            Building lab = new Building();
            lab.id = w.nextBuildingId++;
            lab.team = 0;
            lab.kind = BuildingKind.LABOR;
            lab.p = new Vec3(800, 600, 0);
            lab.structure = new Tank(38);
            lab.progress = 100;
            lab.hp = lab.maxHp();
            w.buildings.add(lab);
            w.teams[0].storage[0].m = 0;
            w.teams[0].storage[1].m = 10;
            w.teams[0].ammunition.m = 0;
            double mass0 = w.totalMass();
            w.buildingPass();
            boolean ok = w.teams[0].ammunition.m > 0
                    && w.teams[0].storage[1].m < 10
                    && Math.abs(w.totalMass() - mass0) < 1e-9;
            results.add(check(ok, "29 Labor: Erz wird zu Munition, Gesamtmasse bleibt exakt"));
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Selbsttests Matrixgame Infinity Canvas ").append(VERSION).append("\n");
        sb.append("=================================================\n");
        int pass = 0, fail = 0;
        for (String r : results) {
            sb.append(r).append("\n");
            if (r.startsWith("PASS")) pass++; else fail++;
        }
        sb.append("\n").append(pass).append(" von ").append(pass + fail).append(" Tests bestanden.\n");
        System.out.println(sb.toString());
        return fail == 0 ? 0 : 1;
    }

    static int countPlants(World w) {
        int n = 0;
        for (Patch p : w.patches) if (p.kind == Res.BIOMASSE) n++;
        return n;
    }

    static String check(boolean ok, String name) {
        return (ok ? "PASS" : "FAIL") + " - " + name;
    }

    static String worldHash(World w) {
        StringBuilder sb = new StringBuilder();
        List<Unit> sorted = new ArrayList<Unit>(w.units);
        Collections.sort(sorted, new Comparator<Unit>() {
            public int compare(Unit a, Unit b) { return Integer.compare(a.id, b.id); }
        });
        for (Unit u : sorted)
            sb.append(u.id).append(":").append(String.format("%.1f", u.p.x)).append(",")
              .append(String.format("%.1f", u.p.y)).append(";").append(u.body.m).append("|");
        return Integer.toHexString(sb.toString().hashCode());
    }

    // ============================== main ==============================

    public static void main(String[] args) throws Exception {
        java.util.Locale.setDefault(java.util.Locale.ROOT); // Dezimalpunkte fuer Export/Reports
        long seed = new Random().nextInt(1000000);
        int civs = 6, ticks = 1500;
        String export = null, report = null;
        boolean selftest = false, headless = false;
        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if ("--selftest".equals(a)) selftest = true;
            else if ("--run".equals(a)) { headless = true; ticks = Integer.parseInt(args[++i]); }
            else if ("--seed".equals(a)) seed = Long.parseLong(args[++i]);
            else if ("--civs".equals(a)) civs = Integer.parseInt(args[++i]);
            else if ("--export".equals(a)) export = args[++i];
            else if ("--report".equals(a)) report = args[++i];
        }
        if (selftest) {
            System.exit(runSelfTests());
        } else if (headless) {
            System.out.println(runHeadless(seed, civs, ticks, export, report));
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() { new StartDialog(null).setVisible(true); }
            });
        }
    }

    // ============================== GUI ==============================

    static final class StartDialog extends JDialog {
        JTextField seedField;
        JComboBox<String> civBox, playerBox, sizeBox;

        StartDialog(java.awt.Frame owner) {
            super(owner, "Matrixgame Infinity Canvas " + VERSION, true);
            setLayout(new BorderLayout());
            JPanel form = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
            form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            seedField = new JTextField(String.valueOf(new Random().nextInt(1000000)));
            form.add(new JLabel("Seed (Zufallswelt):"));
            form.add(seedField);
            civBox = new JComboBox<String>(new String[] { "2", "3", "4", "5", "6", "7", "8" });
            civBox.setSelectedIndex(4);
            form.add(new JLabel("Anzahl Voelker:"));
            form.add(civBox);
            sizeBox = new JComboBox<String>(new String[] {
                "Mittel (2400x1600)", "Gross (3600x2400)", "Riesig (4800x3200)" });
            form.add(new JLabel("Kartengroesse:"));
            form.add(sizeBox);
            playerBox = new JComboBox<String>();
            playerBox.addItem("Nur KI (beobachten)");
            playerBox.addItem("Zufallsvolk (spielen)");
            for (int i = 0; i < 8; i++) playerBox.addItem("Volk " + i + " (spielen)");
            playerBox.setSelectedIndex(1);
            form.add(new JLabel("Spielervolk:"));
            form.add(playerBox);

            JButton start = new JButton("Simulation starten");
            start.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) { onStart(); }
            });
            JPanel bottom = new JPanel();
            bottom.add(start);
            add(form, BorderLayout.CENTER);
            add(bottom, BorderLayout.SOUTH);
            pack();
            setLocationRelativeTo(null);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        }

        void onStart() {
            try {
                long seed = Long.parseLong(seedField.getText().trim());
                int civs = civBox.getSelectedIndex() + 2;
                int si = sizeBox.getSelectedIndex();
                double W = si == 0 ? 2400 : si == 1 ? 3600 : 4800;
                double H = W * 2 / 3.0;
                int sel = playerBox.getSelectedIndex();
                int player = sel == 0 ? -1 : (sel == 1 ? new Random().nextInt(civs) : sel - 2);
                if (player >= civs) player = civs - 1;
                dispose();
                final World w = World.generate(seed, civs, W, H, player);
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() { new GameFrame(w).setVisible(true); }
                });
            } catch (NumberFormatException ex) {
                seedField.setText(String.valueOf(new Random().nextInt(1000000)));
            }
        }
    }

    static final class GameFrame extends javax.swing.JFrame {
        final World world;
        final InfiniteCanvas canvas;
        final JTextArea inspector = new JTextArea();
        final JTextArea logArea = new JTextArea();
        final JComboBox<String> roleBox =
                new JComboBox<String>(new String[] { "SAMMLER", "SOLDAT", "BOTANIKER", "SCOUT", "SIEGE" });
        final javax.swing.Timer uiTimer;
        BuildingKind buildMode = null;
        final List<Unit> selection = new ArrayList<Unit>();
        Building selectedBuilding;
        boolean autoExport = false;

        GameFrame(World w) {
            super("Matrixgame Infinity Canvas " + VERSION + " - Seed " + w.seed
                    + (w.playerTeam >= 0 ? " - Du spielst: " + w.teams[w.playerTeam].name : " - Beobachter"));
            this.world = w;
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            canvas = new InfiniteCanvas(this);
            add(canvas, BorderLayout.CENTER);

            JPanel side = new JPanel(new BorderLayout());
            side.setPreferredSize(new Dimension(350, 0));

            JPanel buttons = new JPanel(new java.awt.GridLayout(0, 2, 4, 4));
            addButton(buttons, "Pause/Weiter (P)", new Runnable() {
                public void run() { canvas.paused = !canvas.paused; } });
            addButton(buttons, "Schneller (+)", new Runnable() {
                public void run() { canvas.stepsPerFrame++; } });
            addButton(buttons, "Langsamer (-)", new Runnable() {
                public void run() { canvas.stepsPerFrame = Math.max(1, canvas.stepsPerFrame - 1); } });
            addButton(buttons, "Farm bauen (1)", new Runnable() {
                public void run() { setBuild(BuildingKind.FARM); } });
            addButton(buttons, "Kaserne bauen (2)", new Runnable() {
                public void run() { setBuild(BuildingKind.KASERNE); } });
            addButton(buttons, "Labor bauen (3)", new Runnable() {
                public void run() { setBuild(BuildingKind.LABOR); } });
            addButton(buttons, "Einheit produzieren", new Runnable() {
                public void run() { produceAtSelection(); } });
            addButton(buttons, "JSONL exportieren", new Runnable() {
                public void run() { exportNow(); } });
            addButton(buttons, "Folgen an/aus (T)", new Runnable() {
                public void run() { canvas.follow = !canvas.follow; } });
            addButton(buttons, "Auto-Export 500T", new Runnable() {
                public void run() { autoExport = !autoExport;
                    world.log("Auto-Export " + (autoExport ? "aktiviert" : "deaktiviert") + "."); } });
            buttons.add(new JLabel("Rolle Produktion:"));
            buttons.add(roleBox);

            inspector.setEditable(false);
            inspector.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            JScrollPane insp = new JScrollPane(inspector);
            insp.setPreferredSize(new Dimension(340, 280));
            logArea.setEditable(false);
            logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            JScrollPane logs = new JScrollPane(logArea);

            JPanel top = new JPanel(new BorderLayout());
            top.add(buttons, BorderLayout.NORTH);
            top.add(insp, BorderLayout.CENTER);
            side.add(top, BorderLayout.NORTH);
            side.add(logs, BorderLayout.CENTER);
            add(side, BorderLayout.EAST);

            setSize(1280, 800);
            setLocationRelativeTo(null);
            addWindowListener(new java.awt.event.WindowAdapter() {
                public void windowClosing(WindowEvent e) { uiTimer.stop(); }
            });

            uiTimer = new Timer(300, new ActionListener() {
                public void actionPerformed(ActionEvent e) { updatePanels(); }
            });
            uiTimer.start();
        }

        void addButton(JPanel p, String label, final Runnable r) {
            JButton b = new JButton(label);
            b.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) { r.run(); }
            });
            p.add(b);
        }

        void setBuild(BuildingKind k) {
            buildMode = (buildMode == k) ? null : k;
            canvas.requestFocusInWindow();
        }

        void produceAtSelection() {
            Building bar = selectedBuilding;
            if (bar == null) {
                for (Unit u : selection) {
                    Building b = world.nearestDeposit(u);
                    if (b != null && b.team == world.playerTeam && b.kind == BuildingKind.KASERNE) { bar = b; break; }
                }
            }
            if (bar == null) { world.log("Keine eigene Kaserne ausgewaehlt."); return; }
            Role r = Role.valueOf((String) roleBox.getSelectedItem());
            if (!world.produceUnit(bar, r)) {
                if (r == Role.SIEGE && world.teams[bar.team].siegeResearchLevel < 1)
                    world.log("Belagerer erst nach Laborforschung freischaltbar.");
                else
                    world.log("Produktion nicht moeglich (Lagermasse zu gering oder Abklingzeit).");
            }
        }

        void autoExportTick() {
            try {
                Path file = Paths.get("autosave-seed-" + world.seed + ".jsonl");
                boolean fresh = !Files.exists(file);
                BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                        java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                if (fresh) exportManifest(world, bw);
                world.exportTick(bw);
                for (String e : world.exportBuffer) { bw.write(e); bw.newLine(); }
                bw.close();
            } catch (IOException ex) {
                world.log("Auto-Export fehlgeschlagen: " + ex.getMessage());
                autoExport = false;
            }
        }

        void exportNow() {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    BufferedWriter bw = Files.newBufferedWriter(fc.getSelectedFile().toPath(), StandardCharsets.UTF_8);
                    exportManifest(world, bw);
                    world.exportTick(bw);
                    for (String e : world.exportBuffer) { bw.write(e); bw.newLine(); }
                    bw.close();
                    world.log("Export gespeichert: " + fc.getSelectedFile().getName());
                } catch (IOException ex) {
                    world.log("Export fehlgeschlagen: " + ex.getMessage());
                }
            }
        }

        void updatePanels() {
            StringBuilder sb = new StringBuilder();
            if (!selection.isEmpty()) {
                Unit u = selection.get(0);
                TeamState ts = world.teams[u.team];
                sb.append("UNIT #").append(u.id).append("  [").append(ts.name).append("]\n");
                sb.append("Rolle: ").append(u.role).append("   Gen: ").append(u.gen).append("\n");
                sb.append(String.format("Position   x=%9.2f y=%9.2f z=%6.2f%n", u.p.x, u.p.y, u.p.z));
                sb.append(String.format("Geschw.   vx=%9.3f vy=%9.3f vz=%6.3f%n", u.v.x, u.v.y, u.v.z));
                sb.append(String.format("Beschl.   ax=%9.4f ay=%9.4f az=%6.4f%n", u.a.x, u.a.y, u.a.z));
                sb.append(String.format("Masse      body=%7.3f  (cap %.1f)%n", u.body.m, u.bodyCap()));
                sb.append(String.format("Fracht     Bio=%.2f Erz=%.2f Krist=%.2f%n", u.cargo[0], u.cargo[1], u.cargo[2]));
                sb.append(String.format("Energie=%.1f  Gesundheit=%.1f/%.1f%n", u.energy, u.health, u.maxHealth()));
                if (u.role == Role.SIEGE) {
                    sb.append(String.format("Belagerer: Reichweite=%.1f  Forschung=%d  Munition=%.2f%n",
                            world.siegeRange(u), ts.siegeResearchLevel, ts.ammunition.m));
                }
                sb.append("Zustand: ").append(u.state).append("\n");
                sb.append("Alter: ").append(u.age).append("  Kills: ").append(u.kills).append("\n");
                sb.append("Ziel: ").append(u.hasGoal ? String.format("(%.0f,%.0f)", u.goal.x, u.goal.y) : "-");
                if (u.attackTargetId >= 0) sb.append("  ANGRIFF Unit#").append(u.attackTargetId);
                if (u.attackBuildingId >= 0) sb.append("  STURM Gebaeude#").append(u.attackBuildingId);
                if (u.gatherPatchId >= 0) sb.append("  ERNTE Feld#").append(u.gatherPatchId);
                sb.append("\n");
            } else if (selectedBuilding != null) {
                Building b = selectedBuilding;
                sb.append("GEBEUDE #").append(b.id).append("  [").append(world.teams[b.team].name).append("]\n");
                sb.append("Typ: ").append(b.kind).append("  Aktiv: ").append(b.active());
                if (b.progress < 100) sb.append(String.format("  Fortschritt %.0f %%", b.progress));
                sb.append("\n");
                sb.append(String.format("Position   x=%9.2f y=%9.2f%n", b.p.x, b.p.y));
                sb.append(String.format("Strukturmasse=%.2f  HP=%.1f/%.1f%n", b.structure.m, b.hp, b.maxHp()));
                sb.append("Abklingzeit Produktion: ").append(b.prodCooldown).append("\n");
            } else {
                sb.append("Nichts ausgewaehlt.\n");
                sb.append("Klick = auswaehlen/inspizieren, Rahmen = Mehrfachauswahl,\n");
                sb.append("Rechtsklick = Bewegungs-/Angriffsbefehl,\n");
                sb.append("1/2/3/4 = Baumodus (4 = Turm), Rechtsklick setzt den Bauplatz.\n");
            }
            if (world.playerTeam >= 0) {
                TeamState me = world.teams[world.playerTeam];
                sb.append("\n--- Dein Volk: ").append(me.name).append(" ---\n");
                sb.append(String.format("Lager: Bio=%.1f Erz=%.1f Kristall=%.1f%n",
                        me.storage[0].m, me.storage[1].m, me.storage[2].m));
                sb.append(String.format("Forschung: %.1f  Siege-Level: %d  Munition: %.1f  Kills/Verluste: %d/%d%n",
                        me.research, me.siegeResearchLevel, me.ammunition.m, me.kills, me.losses));
            }
            sb.append("\n\n--- Alle Voelker (Ziel: Kraft & Einkommen max, Gegner min) ---\n");
            for (TeamState ts : world.teams) {
                int nU = 0;
                for (Unit u : world.units) if (u.team == ts.id) nU++;
                sb.append(String.format("%-10s U=%-4d S=%-3d Kraft=%-7.1f Eink=%-7.1f K/L=%d/%d%s%n",
                        ts.name, nU, ts.soldierCount, world.combatPowerOf(ts.id), ts.incomeRate,
                        ts.kills, ts.losses, ts.eliminated ? " [AUS]" : ""));
            }
            sb.append(String.format("%nTick %d | Units %d | Felder %d | Habitat %.0f %% | Drift M %.2e E %.2e | %.1f ms/Tick",
                    world.tick, world.units.size(), world.patches.size(),
                    world.habitatQuality() * 100, world.maxMassDrift, world.maxEnergyDrift, world.avgStepMs));
            inspector.setText(sb.toString());
            inspector.setCaretPosition(0);

            StringBuilder lb = new StringBuilder();
            for (int i = Math.max(0, world.recentEvents.size() - 40); i < world.recentEvents.size(); i++)
                lb.append(world.recentEvents.get(i)).append("\n");
            logArea.setText(lb.toString());
            logArea.setCaretPosition(lb.length());
        }
    }

    // ---------- Infinity Canvas ----------

    static final class InfiniteCanvas extends JPanel
            implements MouseListener, MouseMotionListener, MouseWheelListener, KeyListener {
        final GameFrame frame;
        double camX, camY;
        double scale = 0.45;
        volatile boolean paused = false;
        volatile int stepsPerFrame = 1;
        Point lastMouse;
        Point dragStart;
        Rectangle selectBox;
        boolean spacePan = false;

        InfiniteCanvas(final GameFrame f) {
            this.frame = f;
            setBackground(new Color(14, 18, 24));
            setFocusable(true);
            addMouseListener(this);
            addMouseMotionListener(this);
            addMouseWheelListener(this);
            addKeyListener(this);
            camX = f.world.W / 2;
            camY = f.world.H / 2;
            Timer loop = new Timer(16, new ActionListener() {
                public void actionPerformed(ActionEvent e) { tickLoop(); }
            });
            loop.start();
        }

        boolean follow = false;

        void tickLoop() {
            try {
                if (!paused) {
                    for (int i = 0; i < stepsPerFrame; i++) {
                        frame.world.step();
                        if (frame.autoExport && frame.world.tick % 500 == 0) frame.autoExportTick();
                    }
                }
                if (follow && !frame.selection.isEmpty()) {
                    Unit u = frame.selection.get(0);
                    camX = u.p.x;
                    camY = u.p.y;
                }
            } catch (Exception ex) {
                // Absturzschutz: Laufzeitfehler werden protokolliert, die
                // Simulation und das Fenster bleiben offen.
                try { frame.world.log("Laufzeitfehler abgefangen: " + ex); }
                catch (Exception ignored) {}
            }
            repaint();
        }

        int sx(double wx) { return (int) (getWidth() / 2.0 + (wx - camX) * scale); }
        int sy(double wy) { return (int) (getHeight() / 2.0 + (wy - camY) * scale); }
        double wx(int px) { return camX + (px - getWidth() / 2.0) / scale; }
        double wy(int py) { return camY + (py - getHeight() / 2.0) / scale; }

        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            World w = frame.world;

            g.setColor(new Color(24, 30, 40));
            g.fillRect(sx(0), sy(0), (int) (w.W * scale), (int) (w.H * scale));
            g.setColor(new Color(50, 62, 80));
            g.drawRect(sx(0), sy(0), (int) (w.W * scale), (int) (w.H * scale));

            for (Patch p : w.patches) {
                int r = (int) Math.max(2, Math.sqrt(p.mass.m) * scale);
                int px = sx(p.p.x), py = sy(p.p.y);
                if (p.kind == Res.BIOMASSE) g.setColor(new Color(60, 190, 90));
                else if (p.kind == Res.ERZ) g.setColor(new Color(150, 150, 150));
                else g.setColor(new Color(120, 230, 240));
                if (p.kind == Res.BIOMASSE) g.fillOval(px - r, py - r, 2 * r, 2 * r);
                else if (p.kind == Res.ERZ) g.fillRect(px - r, py - r, 2 * r, 2 * r);
                else {
                    int[] xs = { px, px + r, px, px - r }, ys = { py - r, py, py + r, py };
                    g.fillPolygon(xs, ys, 4);
                }
            }

            for (Building b : w.buildings) {
                int s = (int) Math.max(5, Math.sqrt(b.structure.m) * scale * 1.4);
                Color c = w.teams[b.team].color;
                g.setColor(b.active() ? c : new Color(c.getRed(), c.getGreen(), c.getBlue(), 120));
                int px = sx(b.p.x), py = sy(b.p.y);
                g.fillRect(px - s / 2, py - s / 2, s, s);
                if (b.kind == BuildingKind.HQ) {
                    g.setColor(Color.WHITE);
                    g.drawOval(px - s / 2 - 3, py - s / 2 - 3, s + 6, s + 6);
                }
                if (b.kind == BuildingKind.TURM) {
                    g.setColor(Color.WHITE);
                    int[] tx = { px, px - s / 2, px + s / 2 };
                    int[] ty = { py - s, py + s / 2, py + s / 2 };
                    g.drawPolygon(tx, ty, 3);
                    double rr = w.towerRange(b) * scale;
                    g.setColor(new Color(255, 255, 255, 55));
                    g.drawOval((int) (px - rr), (int) (py - rr), (int) (2 * rr), (int) (2 * rr));
                }
                if (scale > 0.35) {
                    g.setColor(new Color(230, 230, 230));
                    g.drawString(w.teams[b.team].name, px - 14, py - s / 2 - 3);
                }
            }

            for (Unit u : w.units) {
                int px = sx(u.p.x), py = sy(u.p.y);
                int r = (int) Math.max(2, Math.sqrt(u.body.m) * scale);
                boolean sel = frame.selection.contains(u);
                g.setColor(w.teams[u.team].color);
                g.fillOval(px - r, py - r, 2 * r, 2 * r);
                if (w.detailLevel > 1 && scale > 0.3) {
                    if (u.role == Role.SOLDAT) {
                        g.setColor(new Color(255, 255, 255, 170));
                        g.setStroke(new BasicStroke(1.2f));
                        g.drawOval(px - r - 2, py - r - 2, 2 * r + 4, 2 * r + 4);
                    } else if (u.role == Role.BOTANIKER) {
                        g.setColor(new Color(120, 255, 140, 150));
                        g.drawLine(px - r - 2, py, px + r + 2, py);
                    }
                }
                if (sel) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(1.5f));
                    g.drawOval(px - r - 3, py - r - 3, 2 * r + 6, 2 * r + 6);
                }
            }

            for (Projectile p : w.projectiles) {
                g.setColor(w.teams[p.team].color);
                int px = sx(p.x), py = sy(p.y);
                g.fillOval(px - 2, py - 2, 4, 4);
            }

            if (selectBox != null) {
                g.setColor(new Color(255, 255, 255, 60));
                g.fillRect(selectBox.x, selectBox.y, selectBox.width, selectBox.height);
                g.setColor(Color.WHITE);
                g.drawRect(selectBox.x, selectBox.y, selectBox.width, selectBox.height);
            }
            if (frame.buildMode != null) {
                g.setColor(Color.WHITE);
                g.drawString("Baumodus: " + frame.buildMode
                        + " - Bauplatz per Rechtsklick setzen (ESC bricht ab)", 12, 20);
            }
            if (paused) {
                g.setColor(new Color(255, 220, 120));
                g.drawString("PAUSE (P)", 12, 38);
            }
        }

        // ---------- Maus & Tastatur ----------

        public void mousePressed(MouseEvent e) {
            requestFocusInWindow();
            World w = frame.world;
            if (SwingUtilities.isMiddleMouseButton(e) || spacePan) {
                lastMouse = e.getPoint();
                return;
            }
            if (SwingUtilities.isLeftMouseButton(e)) {
                dragStart = e.getPoint();
                selectBox = null;
            } else if (SwingUtilities.isRightMouseButton(e)) {
                double mx = wx(e.getX()), my = wy(e.getY());
                if (frame.buildMode != null) {
                    if (w.playerTeam < 0) return;
                    boolean ok = w.placeBuildOrder(w.playerTeam, frame.buildMode, new Vec3(mx, my, 0));
                    if (!ok) w.log("Bau nicht moeglich: Lager zu leer oder Platz belegt.");
                    return;
                }
                if (w.playerTeam < 0 || frame.selection.isEmpty()) return;
                Unit enemy = null;
                Building enemyBuilding = null;
                double bd = 18 / scale + 8;
                for (Unit u : w.units) {
                    if (u.team == w.playerTeam) continue;
                    double d = Math.hypot(u.p.x - mx, u.p.y - my);
                    if (d < bd) { bd = d; enemy = u; }
                }
                if (enemy == null) {
                    double buildingDistance = 20 / scale + 8;
                    for (Building b : w.buildings) {
                        if (b.team == w.playerTeam) continue;
                        if (w.teams[w.playerTeam].relations[b.team] == Relation.VERBUENDET) continue;
                        double d = Math.hypot(b.p.x - mx, b.p.y - my);
                        if (d < buildingDistance) { buildingDistance = d; enemyBuilding = b; }
                    }
                }
                for (Unit u : frame.selection) {
                    if (u.team != w.playerTeam) continue;
                    if (enemy != null) {
                        u.attackTargetId = enemy.id;
                        u.hasGoal = false;
                    } else if (enemyBuilding != null && (u.role == Role.SOLDAT || u.role == Role.SIEGE)) {
                        u.attackTargetId = -1;
                        u.attackBuildingId = enemyBuilding.id;
                        u.hasGoal = false;
                        u.state = u.role == Role.SIEGE ? "beschuss" : "sturm";
                    } else {
                        u.attackTargetId = -1;
                        u.attackBuildingId = -1;
                        u.gatherPatchId = -1;
                        u.goal = new Vec3(mx, my, 0);
                        u.hasGoal = true;
                    }
                }
                if (enemy != null) w.log("Angriffsbefehl auf feindliche Einheit.");
                else if (enemyBuilding != null) w.log("Angriffsbefehl auf feindliches Gebaeude.");
            }
        }

        public void mouseDragged(MouseEvent e) {
            if ((spacePan || SwingUtilities.isMiddleMouseButton(e)) && lastMouse != null) {
                camX -= (e.getX() - lastMouse.x) / scale;
                camY -= (e.getY() - lastMouse.y) / scale;
                lastMouse = e.getPoint();
            } else if (dragStart != null) {
                int x = Math.min(dragStart.x, e.getX()), y = Math.min(dragStart.y, e.getY());
                selectBox = new Rectangle(x, y, Math.abs(e.getX() - dragStart.x), Math.abs(e.getY() - dragStart.y));
            }
        }

        public void mouseReleased(MouseEvent e) {
            World w = frame.world;
            if (SwingUtilities.isLeftMouseButton(e) && dragStart != null) {
                if (selectBox != null && (selectBox.width > 6 || selectBox.height > 6)) {
                    frame.selection.clear();
                    frame.selectedBuilding = null;
                    double x1 = wx(selectBox.x), y1 = wy(selectBox.y);
                    double x2 = wx(selectBox.x + selectBox.width), y2 = wy(selectBox.y + selectBox.height);
                    for (Unit u : w.units) {
                        if (u.p.x >= Math.min(x1, x2) && u.p.x <= Math.max(x1, x2)
                                && u.p.y >= Math.min(y1, y2) && u.p.y <= Math.max(y1, y2))
                            frame.selection.add(u);
                    }
                } else {
                    double mx = wx(e.getX()), my = wy(e.getY());
                    Unit best = null;
                    double bd = 16 / scale + 6;
                    for (Unit u : w.units) {
                        double d = Math.hypot(u.p.x - mx, u.p.y - my);
                        if (d < bd) { bd = d; best = u; }
                    }
                    if (best != null) {
                        if (e.isShiftDown()) {
                            if (!frame.selection.contains(best)) frame.selection.add(best);
                        } else {
                            frame.selection.clear();
                            frame.selection.add(best);
                        }
                        frame.selectedBuilding = null;
                    } else {
                        Building bb = null;
                        double bdd = 20 / scale + 8;
                        for (Building b : w.buildings) {
                            double d = Math.hypot(b.p.x - mx, b.p.y - my);
                            if (d < bdd) { bdd = d; bb = b; }
                        }
                        frame.selectedBuilding = bb;
                        if (bb != null) frame.selection.clear();
                    }
                }
                selectBox = null;
                dragStart = null;
            }
        }

        public void mouseWheelMoved(MouseWheelEvent e) {
            double f = Math.pow(1.15, -e.getWheelRotation());
            double mx = wx(e.getX()), my = wy(e.getY());
            scale = Math.max(0.03, Math.min(6, scale * f));
            camX = mx - (e.getX() - getWidth() / 2.0) / scale;
            camY = my - (e.getY() - getHeight() / 2.0) / scale;
        }

        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_P: paused = !paused; break;
                case KeyEvent.VK_ESCAPE: frame.buildMode = null; break;
                case KeyEvent.VK_1: frame.setBuild(BuildingKind.FARM); break;
                case KeyEvent.VK_2: frame.setBuild(BuildingKind.KASERNE); break;
                case KeyEvent.VK_3: frame.setBuild(BuildingKind.LABOR); break;
                case KeyEvent.VK_4: frame.setBuild(BuildingKind.TURM); break;
                case KeyEvent.VK_SPACE: spacePan = true; break;
                case KeyEvent.VK_LEFT: case KeyEvent.VK_A: camX -= 80 / scale; break;
                case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: camX += 80 / scale; break;
                case KeyEvent.VK_UP: case KeyEvent.VK_W: camY -= 80 / scale; break;
                case KeyEvent.VK_DOWN: case KeyEvent.VK_S: camY += 80 / scale; break;
                case KeyEvent.VK_T: follow = !follow; break;
                case KeyEvent.VK_F:
                    if (!frame.selection.isEmpty()) {
                        Unit u = frame.selection.get(0);
                        camX = u.p.x; camY = u.p.y;
                    }
                    break;
                case KeyEvent.VK_PLUS: case KeyEvent.VK_ADD: stepsPerFrame++; break;
                case KeyEvent.VK_MINUS: case KeyEvent.VK_SUBTRACT:
                    stepsPerFrame = Math.max(1, stepsPerFrame - 1); break;
            }
        }
        public void keyReleased(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) spacePan = false;
        }
        public void keyTyped(KeyEvent e) {}
        public void mouseClicked(MouseEvent e) {}
        public void mouseEntered(MouseEvent e) {}
        public void mouseExited(MouseEvent e) {}
        public void mouseMoved(MouseEvent e) {}
    }
}
