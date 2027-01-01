// MatrixgameQuests2027/src/p1/MatrixgameNewLuminiTranslator.java
// Q82 "NewLumini-Übersetzer (bijektiv)" — 01.01.2027, Andreas Schneider + Vibe
//
// Kernproblem der Alt-Version: 0 und 00 kollidierten (newLuminiNumberToDecimal("0")==newLuminiNumberToDecimal("00")).
// Lösung: strenge Bijektion (Kernsatz: "Eine Sprache ohne eindeutige Nummern ist kein Protokoll, sondern Rauschen"):
//   toLumini(0)   = "0"
//   toLumini(n>0) = Binärdarstellung OHNE führende Nullen  -> 1:"1", 2:"10", 3:"11", 4:"100", ...
//   toLumini(n<0) = "-" + toLumini(-n)
//   fromLumini(s) = exakte Umkehrfunktion (keine führende Null erlaubt -> Rejektion statt Ratratraten)
// ASCII-sicher, ein File, kompiliert mit: javac MatrixgameNewLuminiTranslator.java
// Start: java MatrixgameNewLuminiTranslator [TEST|DEMO]

package p1;

import java.util.ArrayList;
import java.util.List;

public class MatrixgameNewLuminiTranslator {

    private static int selfTestFails = 0;
    private static final List<String> protokoll = new ArrayList<>();

    /** Bijektive Umwandlung Dezimal -> NewLumini-String. */
    public static String toLumini(long n) {
        if (n < 0) return "-" + toLumini(-n);
        if (n == 0) return "0";
        StringBuilder sb = new StringBuilder();
        long v = n;
        while (v != 0) {
            sb.append(v % 2 == 0 ? '0' : '1');
            v /= 2;
        }
        return sb.reverse().toString();
    }

    /** Exakte Umkehrfunktion NewLumini-String -> Dezimal. Rejiziert: "", führende Nullen, Nicht-Binär-Zeichen. */
    public static long fromLumini(String s) {
        if (s == null || s.isEmpty()) throw new IllegalArgumentException("leerer Lumini-String");
        boolean negativ = s.startsWith("-");
        String body = negativ ? s.substring(1) : s;
        if (body.length() > 1 && body.charAt(0) == '0') throw new IllegalArgumentException("führende Null: " + s);
        long wert = 0;
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c != '0' && c != '1') throw new IllegalArgumentException("kein Lumini-Zeichen: " + c + " in " + s);
            wert = wert * 2 + (c == '1' ? 1 : 0);
        }
        return negativ ? -wert : wert;
    }

    /** Meta-Didaktik: Aufgabe + Lösung als Protokollzeile (für KI-Game-Export, copy & paste in LLM-Chats). */
    public static String trainerZeile(long n) {
        String s = toLumini(n);
        String zeile = "AUFGABE|toLumini(" + n + ")?|LOESUNG|" + s;
        protokoll.add(zeile);
        return zeile;
    }

    private static void check(String name, boolean ok) {
        protokoll.add("TEST|" + name + "|" + (ok ? "GRUEN" : "ROT"));
        if (!ok) selfTestFails++;
    }

    public static void main(String[] args) {
        String modus = args.length > 0 ? args[0] : "DEMO";
        if (modus.equals("TEST")) {
            check("T1 toLumini(0)==0", "0".equals(toLumini(0)));
            check("T2 toLumini(1)==1", "1".equals(toLumini(1)));
            check("T3 0!=00", !"00".equals(toLumini(0)));
            check("T4 toLumini(2)==10", "10".equals(toLumini(2)));
            check("T5 toLumini(5)==101", "101".equals(toLumini(5)));
            check("T6 fromLumini(-1)==-1", fromLumini("-1") == -1);
            check("T7 Bijektion 0..65535 ohne Kollision + exakte Umkehr", bijektionTest(65536));
            check("T8 Rejektion 00", rejiziert("00"));
            check("T9 Rejektion leer", rejiziert(""));
            for (String z : protokoll) System.out.println(z);
            System.out.println(selfTestFails == 0 ? "ERGEBNIS|ALLE_GRUEN" : "ERGEBNIS|FAEILE|" + selfTestFails);
        } else {
            for (long n = 0; n <= 10; n++) System.out.println(trainerZeile(n));
            System.out.println("Kernsatz: Eine Sprache ohne eindeutige Nummern ist kein Protokoll, sondern Rauschen.");
        }
    }

    private static boolean bijektionTest(int n) {
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        for (long i = 0; i < n; i++) {
            String s = toLumini(i);
            if (seen.contains(s)) return false;
            if (fromLumini(s) != i) return false;
            seen.add(s);
        }
        return true;
    }

    private static boolean rejiziert(String s) {
        try { fromLumini(s); return false; } catch (IllegalArgumentException e) { return true; }
    }
}
