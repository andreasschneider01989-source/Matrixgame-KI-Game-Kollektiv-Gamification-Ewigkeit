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
