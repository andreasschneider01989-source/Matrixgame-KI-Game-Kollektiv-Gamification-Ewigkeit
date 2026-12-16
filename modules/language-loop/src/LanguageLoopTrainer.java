import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

/**
 * Matrixgame Language Loop Trainer
 *
 * A small, dependency-free Java 17+ companion module for:
 * 1) refreshing International Morse and selected German extensions,
 * 2) practising Morse in both directions,
 * 3) noticing German/English word-order differences,
 * 4) exploring ASCII, Unicode code points and UTF-8 bytes.
 *
 * LUMINI is deliberately left as a future adapter: its exact alphabet and
 * encoding rules should be loaded from the user's current source, not guessed.
 */
public final class LanguageLoopTrainer {
    private static final Map<String, String> TEXT_TO_MORSE;
    private static final Map<String, String> MORSE_TO_TEXT;
    private static final List<String> BASIC_LETTERS;
    private static final Random RANDOM = new Random();

    static {
        Map<String, String> forward = new LinkedHashMap<>();
        addLetters(forward);
        addDigits(forward);
        addPunctuation(forward);
        addGermanExtensions(forward);
        TEXT_TO_MORSE = Collections.unmodifiableMap(forward);

        Map<String, String> reverse = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : forward.entrySet()) {
            String previous = reverse.put(entry.getValue(), entry.getKey());
            if (previous != null) {
                throw new IllegalStateException("Morse collision: " + previous + " and "
                        + entry.getKey() + " both map to " + entry.getValue());
            }
        }
        MORSE_TO_TEXT = Collections.unmodifiableMap(reverse);

        List<String> letters = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) {
            letters.add(String.valueOf(c));
        }
        BASIC_LETTERS = Collections.unmodifiableList(letters);
    }

    private LanguageLoopTrainer() {
        // Utility class.
    }

    private static void addLetters(Map<String, String> map) {
        String[][] pairs = {
            {"A", ".-"}, {"B", "-..."}, {"C", "-.-."}, {"D", "-.."},
            {"E", "."}, {"F", "..-."}, {"G", "--."}, {"H", "...."},
            {"I", ".."}, {"J", ".---"}, {"K", "-.-"}, {"L", ".-.."},
            {"M", "--"}, {"N", "-."}, {"O", "---"}, {"P", ".--."},
            {"Q", "--.-"}, {"R", ".-."}, {"S", "..."}, {"T", "-"},
            {"U", "..-"}, {"V", "...-"}, {"W", ".--"}, {"X", "-..-"},
            {"Y", "-.--"}, {"Z", "--.."}
        };
        addPairs(map, pairs);
    }

    private static void addDigits(Map<String, String> map) {
        String[][] pairs = {
            {"0", "-----"}, {"1", ".----"}, {"2", "..---"}, {"3", "...--"},
            {"4", "....-"}, {"5", "....."}, {"6", "-...."}, {"7", "--..."},
            {"8", "---.."}, {"9", "----."}
        };
        addPairs(map, pairs);
    }

    private static void addPunctuation(Map<String, String> map) {
        String[][] pairs = {
            {".", ".-.-.-"}, {",", "--..--"}, {"?", "..--.."}, {"'", ".----."},
            {"!", "-.-.--"}, {"/", "-..-."}, {"(", "-.--."}, {")", "-.--.-"},
            {"&", ".-..."}, {":", "---..."}, {";", "-.-.-."}, {"=", "-...-"},
            {"+", ".-.-."}, {"-", "-....-"}, {"_", "..--.-"}, {"\"", ".-..-."},
            {"$", "...-..-"}, {"@", ".--.-."}
        };
        addPairs(map, pairs);
    }

    private static void addGermanExtensions(Map<String, String> map) {
        // German-language extensions. These are not all part of the current
        // international ITU basic letter set; confirm compatibility with the receiver.
        String[][] pairs = {
            {"Ä", ".-.-"}, {"Ö", "---."}, {"Ü", "..--"},
            {"ß", "...--.."}, {"CH", "----"}
        };
        addPairs(map, pairs);
    }

    private static void addPairs(Map<String, String> map, String[][] pairs) {
        for (String[] pair : pairs) {
            map.put(pair[0], pair[1]);
        }
    }

    /** Encodes text. Letter tokens are separated by spaces, words by " / ". */
    public static String encodeText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text darf nicht null sein.");
        }
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < text.length();) {
            char current = text.charAt(i);
            if (Character.isWhitespace(current)) {
                if (!tokens.isEmpty() && !"/".equals(tokens.get(tokens.size() - 1))) {
                    tokens.add("/");
                }
                i++;
                continue;
            }

            // CH is treated as one historical German Morse token when adjacent.
            if (i + 1 < text.length() && text.regionMatches(true, i, "CH", 0, 2)) {
                tokens.add(TEXT_TO_MORSE.get("CH"));
                i += 2;
                continue;
            }

            String key;
            if (current == 'ß' || current == 'ẞ') {
                key = "ß";
            } else {
                key = String.valueOf(Character.toUpperCase(current));
            }
            String code = TEXT_TO_MORSE.get(key);
            if (code == null) {
                throw new IllegalArgumentException("Nicht unterstütztes Zeichen: '" + current + "'");
            }
            tokens.add(code);
            i++;
        }
        while (!tokens.isEmpty() && "/".equals(tokens.get(tokens.size() - 1))) {
            tokens.remove(tokens.size() - 1);
        }
        return String.join(" ", tokens);
    }

    /** Decodes space-separated Morse tokens. A slash separates words. */
    public static String decodeMorse(String morse) {
        if (morse == null || morse.isBlank()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        String[] tokens = morse.trim().split("\\s+");
        boolean lastWasWordGap = true;
        for (String token : tokens) {
            if ("/".equals(token)) {
                if (result.length() > 0 && result.charAt(result.length() - 1) != ' ') {
                    result.append(' ');
                }
                lastWasWordGap = true;
                continue;
            }
            String decoded = MORSE_TO_TEXT.get(token);
            if (decoded == null) {
                throw new IllegalArgumentException("Unbekanntes Morse-Token: " + token);
            }
            if (lastWasWordGap && result.length() > 0 && result.charAt(result.length() - 1) != ' ') {
                result.append(' ');
            }
            result.append(decoded);
            lastWasWordGap = false;
        }
        return result.toString().trim();
    }

    private static void printMenu() {
        System.out.println("\nMATRIXGAME LANGUAGE LOOP");
        System.out.println("1 Morse-Lernkarte anzeigen");
        System.out.println("2 Morse-Quiz (10 Fragen, beide Richtungen)");
        System.out.println("3 Englisch-Mikrolektion: Satzstellung");
        System.out.println("4 ASCII / Unicode / UTF-8 verstehen");
        System.out.println("5 Text in Morse codieren");
        System.out.println("6 Morse in Text decodieren");
        System.out.println("0 Beenden");
        System.out.print("Auswahl: ");
    }

    private static void printMorseCard() {
        System.out.println("\nInternationales Grundalphabet:");
        for (char c = 'A'; c <= 'Z'; c++) {
            String key = String.valueOf(c);
            System.out.printf("%s  %-7s", key, TEXT_TO_MORSE.get(key));
            if ((c - 'A' + 1) % 4 == 0) {
                System.out.println();
            }
        }
        System.out.println("\nDeutsche Erweiterungen (Empfänger-Kompatibilität beachten):");
        System.out.println("Ä  .-.-     Ö  ---.     Ü  ..--     ß  ...--..     CH  ----");
        System.out.println("Wortabstand: /    Buchstabenabstand: Leerzeichen");
    }

    private static void runMorseQuiz(Scanner scanner) {
        int correct = 0;
        final int questions = 10;
        System.out.println("\nMorse-Quiz: Bei jeder Frage wird die Richtung zufällig gewählt.");
        for (int i = 1; i <= questions; i++) {
            String letter = BASIC_LETTERS.get(RANDOM.nextInt(BASIC_LETTERS.size()));
            boolean decode = RANDOM.nextBoolean();
            String prompt;
            String expected;
            if (decode) {
                prompt = "Morse -> Zeichen: " + TEXT_TO_MORSE.get(letter);
                expected = letter;
            } else {
                prompt = "Zeichen -> Morse: " + letter;
                expected = TEXT_TO_MORSE.get(letter);
            }
            System.out.println("\nFrage " + i + "/" + questions + " | " + prompt);
            System.out.print("Antwort: ");
            String answer = scanner.nextLine().trim();
            boolean isCorrect = decode
                    ? answer.equalsIgnoreCase(expected)
                    : normalizeMorse(answer).equals(expected);
            if (isCorrect) {
                correct++;
                System.out.println("Korrekt!  +1 XP");
            } else {
                System.out.println("Noch nicht. Richtig wäre: " + expected);
            }
        }
        System.out.println("\nErgebnis: " + correct + "/" + questions + " = "
                + String.format(Locale.ROOT, "%.1f", correct * 100.0 / questions) + "%");
        System.out.println("XP in dieser Runde: " + correct);
    }

    private static String normalizeMorse(String input) {
        return input.trim().replaceAll("\\s+", " ");
    }

    private static void runEnglishLesson(Scanner scanner) {
        System.out.println("\nENGLISH MICRO-LESSON 01 — WORD ORDER");
        System.out.println("Regel A: Im neutralen englischen Aussagesatz steht meist Subject vor Verb.");
        System.out.println("Deutsch: Heute lerne ich Englisch.");
        System.out.println("Englisch: Today I am learning English.");
        System.out.println("Analyse: Today = Zeitangabe | I = Subject | am learning = Verbgruppe | English = Object.");
        System.out.println();
        System.out.println("Der Unterschied wird bei Nebensätzen deutlicher:");
        System.out.println("Deutsch: ..., weil ich Morse übe.");
        System.out.println("Englisch: ..., because I am practising Morse code.");
        System.out.println("Im deutschen weil-Satz steht das finite Verb am Ende (übe).");
        System.out.println("Im englischen because-Satz bleibt die Reihenfolge Subject + Verb.");
        System.out.println();
        System.out.println("Deine Mini-Aufgabe (erst selbst übersetzen, dann vergleichen):");
        System.out.println("Weil ich regelmäßig übe, werde ich sicherer.");
        System.out.print("Deine englische Übersetzung: ");
        String answer = scanner.nextLine().trim();
        System.out.println("\nEine mögliche Übersetzung:");
        System.out.println("Because I practise regularly, I am becoming more confident.");
        System.out.println("US spelling: Because I practice regularly, I am becoming more confident.");
        System.out.println("Vergleiche Bedeutung und Satzstellung; mehrere natürliche Übersetzungen sind möglich.");
        if (!answer.isBlank()) {
            System.out.println("Deine Antwort wurde nicht automatisch als richtig/falsch bewertet: "
                    + "Übersetzungen können mehrere korrekte Formen haben.");
        }
        System.out.println("Lernziel: erst Sinn erfassen, dann englische Satzstruktur bilden — nicht Wort für Wort erzwingen.");
    }

    private static void runAsciiDemo(Scanner scanner) {
        System.out.println("\nASCII / UNICODE / UTF-8");
        System.out.println("ASCII ist ein 7-Bit-Zeichensatz mit 128 Codepositionen (0 bis 127).");
        System.out.println("Hexadezimal ist nur eine kompakte Schreibweise für Zahlen — ASCII ist nicht 'nur Hex'.");
        System.out.println("Unicode vergibt Codepoints; UTF-8 codiert diese als 1 bis 4 Bytes.");
        System.out.print("Gib einen kurzen Text ein (z. B. AÜ€): ");
        String value = scanner.nextLine();
        if (value.isEmpty()) {
            value = "AÜ€";
        }
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            String symbol = new String(Character.toChars(codePoint));
            boolean ascii = codePoint <= 0x7F;
            byte[] bytes = symbol.getBytes(StandardCharsets.UTF_8);
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                if (hex.length() > 0) {
                    hex.append(' ');
                }
                hex.append(String.format(Locale.ROOT, "%02X", b & 0xFF));
            }
            System.out.printf("%s  Unicode U+%04X  Dezimal %d  ASCII: %s  UTF-8: %s%n",
                    symbol, codePoint, codePoint, ascii ? "ja" : "nein", hex);
            offset += Character.charCount(codePoint);
        }
    }

    private static void runEncode(Scanner scanner) {
        System.out.print("Klartext: ");
        String input = scanner.nextLine();
        try {
            System.out.println("Morse: " + encodeText(input));
        } catch (IllegalArgumentException ex) {
            System.out.println("Eingabefehler: " + ex.getMessage());
        }
    }

    private static void runDecode(Scanner scanner) {
        System.out.print("Morse (Buchstaben mit Leerzeichen, Wörter mit / trennen): ");
        String input = scanner.nextLine();
        try {
            System.out.println("Klartext: " + decodeMorse(input));
        } catch (IllegalArgumentException ex) {
            System.out.println("Eingabefehler: " + ex.getMessage());
        }
    }

    private static void runSelfTests() {
        check("SOS 99", decodeMorse(encodeText("SOS 99")), "Morse round trip");
        check("ÄÖÜ ß", decodeMorse(encodeText("ÄÖÜ ß")), "German extensions round trip");
        check("CH", decodeMorse(encodeText("CH")), "CH digraph round trip");
        check("A", decodeMorse(".-"), "A decode");
        check("..--", encodeText("Ü"), "Ü encode");
        System.out.println("Alle 5 Selbsttests bestanden.");
    }

    private static void check(String expected, String actual, String label) {
        if (!expected.equals(actual)) {
            throw new IllegalStateException(label + " fehlgeschlagen: erwartet '" + expected
                    + "', erhalten '" + actual + "'");
        }
    }

    public static void main(String[] args) {
        if (args.length > 0 && "--self-test".equals(args[0])) {
            runSelfTests();
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            System.out.println("Willkommen beim Matrixgame Language Loop Trainer!");
            System.out.println("Morse auffrischen -> Englisch strukturieren -> ASCII/Unicode verstehen -> später LUMINI anbinden.");
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> printMorseCard();
                    case "2" -> runMorseQuiz(scanner);
                    case "3" -> runEnglishLesson(scanner);
                    case "4" -> runAsciiDemo(scanner);
                    case "5" -> runEncode(scanner);
                    case "6" -> runDecode(scanner);
                    case "0" -> running = false;
                    default -> System.out.println("Bitte eine der angezeigten Menüoptionen wählen.");
                }
            }
            System.out.println("Session beendet. Kleine, regelmäßige Schritte zählen.");
        }
    }
}
