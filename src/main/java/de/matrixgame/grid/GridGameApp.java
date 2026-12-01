package de.matrixgame.grid;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Spielbarer Basistyp des Matrixgame-Kollektivs: "Grid Quest".
 *
 * Start ohne Argumente     -> interaktive Swing-Oberflaeche (Pfeiltasten steuern Agent A)
 * Start mit --auto [ticks] -> deterministische Auto-Simulation im Terminal (CI/Tests)
 *
 * Gamification: Quests, XP, Level, Bewusstseinsskala (Hawkins), Score, Kooperation vs. Kampf.
 */
public class GridGameApp {

    // ---------- Auto-Modus (headless, reproduzierbar) ----------
    public static int runAuto(long seed, int ticks) {
        GridMap map = GridMap.generate(28, 16, seed);
        GridGameSim sim = new GridGameSim(map, seed);
        sim.spawnAgent(0); // Team A (Spieler-Fraktion)
        sim.spawnAgent(0);
        sim.spawnAgent(1); // Team B (Rivalen)
        sim.setupDefaultQuests();

        System.out.println("=== GRID QUEST – Auto-Simulation seed=" + seed + " ===");
        System.out.println(sim.render());
        for (int i = 0; i < ticks && !sim.isGameOver(); i++) {
            List<String> events = sim.step();
            for (String e : events) System.out.println("T" + sim.getTick() + " | " + e);
        }
        System.out.println("--- ENDSTATE ---");
        System.out.println(sim.render());
        GridAgent w = sim.winner();
        System.out.println(w == null ? "Kein Sieger." : "Sieger: " + w.getName()
            + " (Score " + (int) w.getScore() + ", Level " + w.getLevel() + ")");
        return 0;
    }

    // ---------- Interaktiver Modus ----------
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--auto")) {
            long seed = args.length > 1 ? Long.parseLong(args[1]) : 42;
            int ticks = args.length > 2 ? Integer.parseInt(args[2]) : 120;
            System.exit(runAuto(seed, ticks));
        }
        SwingUtilities.invokeLater(() -> new GridGameApp().startUi(42));
    }

    private GridGameSim sim;
    private GridAgent player;
    private int cell = 24;

    public void startUi(long seed) {
        GridMap map = GridMap.generate(28, 16, seed);
        sim = new GridGameSim(map, seed);
        player = sim.spawnAgent(0);
        sim.spawnAgent(0);
        sim.spawnAgent(1);
        sim.setupDefaultQuests();

        JFrame f = new JFrame("Matrixgame Grid Quest – Pfeiltasten = bewegen, P = Pause, R = Neustart");
        JPanel canvas = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                draw(g);
            }
        };
        canvas.setPreferredSize(new Dimension(map.getWidth() * cell, map.getHeight() * cell + 140));
        canvas.setFocusable(true);
        canvas.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { onKey(e.getKeyCode(), canvas); }
        });
        f.add(canvas);
        f.pack();
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
        canvas.requestFocusInWindow();

        Timer timer = new Timer(350, ev -> {
            if (!sim.isGameOver()) {
                sim.step();
                canvas.repaint();
            }
        });
        timer.start();
    }

    private boolean paused = false;

    private void onKey(int code, Component c) {
        if (code == KeyEvent.VK_P) { paused = !paused; c.repaint(); return; }
        Direction d = switch (code) {
            case KeyEvent.VK_UP -> Direction.NORTH;
            case KeyEvent.VK_DOWN -> Direction.SOUTH;
            case KeyEvent.VK_LEFT -> Direction.WEST;
            case KeyEvent.VK_RIGHT -> Direction.EAST;
            default -> null;
        };
        if (d != null && !paused && player.isAlive()) {
            GridPos n = player.getPos().neighbor(d);
            if (sim.getMap().isPassable(n)) {
                player.setPos(n);
                player.addEnergy(-GridGameSim.MOVE_COST);
                if (sim.getMap().get(n) == CellType.FOOD) {
                    sim.getMap().set(n, CellType.EMPTY);
                    player.addEnergy(GridGameSim.FOOD_ENERGY);
                    player.addScore(5);
                    player.addExperience(50);
                }
            }
            sim.step();
            c.repaint();
        }
    }

    private void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        GridMap map = sim.getMap();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                CellType t = map.get(x, y);
                g2.setColor(switch (t) {
                    case WALL   -> new Color(60, 60, 70);
                    case WATER  -> new Color(40, 90, 180);
                    case BRIDGE -> new Color(170, 130, 80);
                    case FOREST -> new Color(30, 120, 50);
                    case FOOD   -> new Color(240, 200, 60);
                    case SPAWN  -> new Color(120, 200, 120);
                    default     -> new Color(230, 230, 220);
                });
                g2.fillRect(x * cell, y * cell, cell, cell);
                g2.setColor(new Color(0, 0, 0, 25));
                g2.drawRect(x * cell, y * cell, cell, cell);
            }
        }
        // Agenten
        for (GridAgent a : sim.getAgents()) {
            if (!a.isAlive()) continue;
            g2.setColor(a.getTeam() == 0 ? Color.BLUE : Color.RED);
            g2.fillOval(a.getPos().x * cell + 3, a.getPos().y * cell + 3, cell - 6, cell - 6);
            if (a == player) {
                g2.setColor(Color.WHITE);
                g2.drawOval(a.getPos().x * cell + 3, a.getPos().y * cell + 3, cell - 6, cell - 6);
            }
        }
        // HUD
        int hy = map.getHeight() * cell + 20;
        g2.setColor(Color.BLACK);
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        g2.drawString("Tick: " + sim.getTick() + (paused ? "  [PAUSE]" : "")
            + (sim.isGameOver() ? "  [GAME OVER]" : ""), 10, hy);
        g2.drawString(String.format("%s  HP:%.0f Energie:%.0f Level:%d Score:%.0f Bewusstsein:%.0f",
            player.getName(), player.getHealth(), player.getEnergy(),
            player.getLevel(), player.getScore(), player.getConsciousnessLevel()), 10, hy + 18);
        int qy = hy + 38;
        for (GridQuest q : sim.getQuests()) {
            g2.drawString(q.toString(), 10, qy);
            qy += 16;
        }
    }
}
