package matrixgame.knowledge;

import matrixgame.core.Claim;
import matrixgame.core.Node;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Ein unveränderlicher Wissensknoten mit stabiler ID, PAL-Claim und Such-Tags. */
public record KnowledgeRecord(String id, Claim claim, Set<String> tags) implements Node {
    public KnowledgeRecord {
        Objects.requireNonNull(id, "id");
        if (!id.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")) {
            throw new IllegalArgumentException("id muss 1–128 Zeichen aus Buchstaben, Ziffern, . _ : - enthalten");
        }
        Objects.requireNonNull(claim, "claim");
        Objects.requireNonNull(tags, "tags");

        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String tag : tags) {
            Objects.requireNonNull(tag, "tag");
            String key = tag.trim().toLowerCase(Locale.ROOT);
            if (!key.matches("[a-z0-9][a-z0-9._:-]{0,63}")) {
                throw new IllegalArgumentException("ungültiger Tag: '" + tag + "'");
            }
            normalized.add(key);
        }
        tags = Collections.unmodifiableSet(normalized);
    }
}