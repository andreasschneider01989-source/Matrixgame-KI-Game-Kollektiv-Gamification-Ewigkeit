package de.matrixgame.grid;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Interaktiver 2D-Grid-Editor im Terminal.
 *
 * Befehle:
 *   n <w> <h>          neue Karte anlegen
 *   g <w> <h> <seed>   generierte Karte (See, Brücke, Wald, Food)
 *                    Zeigt die Karte als ASCII
 *   p <x> <y> <typ>    Setze Zelle. Typen: . # T ~ = * S  (leer, Mauer, Wald, Wasser, Bruecke, Food, Spawn)
 *   l <datei> / s <datei>  Laden/Speichern (.map Format)
 *   f <x0> <y0> <x1> <y1> <typ>  Rechteck fuellen
 *   i <x0> <y0> <x1> <y1> <typ>  Linie zeichnen
 *   q                  Beenden
 */
public class GridEditor {

    private GridMap map;
    private final Scanner in;

    public GridEditor() {
        this.in = new Scanner(System.in);
        this.map = GridMap.generate(24, 14, 42);
    }

    public void runLoop() {
        System.out.println("=== Matrixgame Grid-Editor (Befehl 'h' fuer Hilfe) ===");
        printHelp();
        render();
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            try {
                switch (parts[0]) {
                    case "h": case "hilfe": printHelp(); break;
                    case "d": case "show": render(); break;
                    case "n": {
                        int w = Integer.parseInt(parts[1]), ht = Integer.parseInt(parts[2]);
                        map = new GridMap(w, ht);
                        render(); break;
                    }
                    case "g": {
                        int w = Integer.parseInt(parts[1]), ht = Integer.parseInt(parts[2]);
                        long seed = parts.length > 3 ? Long.parseLong(parts[3]) : 42;
                        map = GridMap.generate(w, ht, seed);
                        render(); break;
                    }
                    case "p": {
                        int x = Integer.parseInt(parts[1]), y = Integer.parseInt(parts[2]);
                        CellType t = CellType.fromAscii(parts[3].charAt(0));
                        map.set(x, y, t);
                        render(); break;
                    }
                    case "f": {
                        map.fillRect(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                                     Integer.parseInt(parts[3]), Integer.parseInt(parts[4]),
                                     CellType.fromAscii(parts[5].charAt(0)));
                        render(); break;
                    }
                    case "i": {
                        map.line(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                                 Integer.parseInt(parts[3]), Integer.parseInt(parts[4]),
                                 CellType.fromAscii(parts[5].charAt(0)));
                        render(); break;
                    }
                    case "s":
                        map.saveTo(Path.of(parts[1]));
                        System.out.println("Gespeichert: " + parts[1]);
                        break;
                    case "l":
                        map = GridMap.loadFrom(Path.of(parts[1]));
                        render(); break;
                    case "q": case "exit":
                        System.out.println("Editor beendet."); return;
                    default:
                        System.out.println("Unbekannter Befehl: " + parts[0] + " ('h' = Hilfe)");
                }
            } catch (IOException e) {
                System.out.println("Dateifehler: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Eingabefehler: " + e.getMessage());
            }
        }
    }

    private void printHelp() {
        System.out.println("""
            n <w> <h>                 Neue leere Karte
            g <w> <h> [seed]          Zufallskarte generieren
            d                         Karte anzeigen
            p <x> <y> <typ>           Zelle setzen (. # T ~ = * S)
            f <x0> <y0> <x1> <y1> <t> Rechteck fuellen
            i <x0> <y0> <x1> <y1> <t> Linie zeichnen
            s <datei> / l <datei>     Speichern / Laden (.map)
            q                         Beenden""");
    }

    private void render() {
        System.out.print(map);
    }

    public static void main(String[] args) {
        new GridEditor().runLoop();
    }
}
