package matrixgame.knowledge;

import matrixgame.core.Claim;
import matrixgame.core.Pal;

import java.util.Set;

/** Demonstriert Suche und Indizes ausschließlich mit synthetischen Beispieldaten. */
public final class KnowledgeForgeDemo {
    private KnowledgeForgeDemo() { }

    public static void main(String[] args) {
        KnowledgeForge forge = new KnowledgeForge();
        forge.add(new KnowledgeRecord("DEMO-001",
                new Claim("Example: deterministic search is reproducible", Pal.MODEL, 0.8),
                Set.of("java", "data-structures")));
        forge.add(new KnowledgeRecord("DEMO-002",
                new Claim("Example: unknown input must be handled explicitly", Pal.HYPOTHESIS, 0.6),
                Set.of("java", "testing")));

        System.out.println("Alle Einträge: " + forge.size());
        System.out.println("Java-Tag: " + forge.findByTag(" JAVA ").stream().map(KnowledgeRecord::id).toList());
        System.out.println("MODEL-Status: " + forge.findByStatus(Pal.MODEL).stream().map(KnowledgeRecord::id).toList());
    }
}