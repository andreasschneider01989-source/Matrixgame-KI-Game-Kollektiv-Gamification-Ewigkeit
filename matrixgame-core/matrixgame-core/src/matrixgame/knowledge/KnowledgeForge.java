package matrixgame.knowledge;

import matrixgame.core.Pal;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Kleiner, deterministischer Wissensindex.
 * Primärspeicher: LinkedHashMap nach ID; Sekundärindizes: PAL-Status und Tag.
 */
public final class KnowledgeForge {
    private final Map<String, KnowledgeRecord> recordsById = new LinkedHashMap<>();
    private final Map<Pal, LinkedHashSet<String>> idsByStatus = new EnumMap<>(Pal.class);
    private final Map<String, LinkedHashSet<String>> idsByTag = new LinkedHashMap<>();

    /** Fügt einen Datensatz hinzu. Doppelte IDs werden abgelehnt. */
    public void add(KnowledgeRecord record) {
        Objects.requireNonNull(record, "record");
        if (recordsById.containsKey(record.id())) {
            throw new IllegalArgumentException("Datensatz-ID existiert bereits: " + record.id());
        }

        recordsById.put(record.id(), record);
        idsByStatus.computeIfAbsent(record.claim().level(), ignored -> new LinkedHashSet<>())
                .add(record.id());
        for (String tag : record.tags()) {
            idsByTag.computeIfAbsent(tag, ignored -> new LinkedHashSet<>()).add(record.id());
        }
    }

    public Optional<KnowledgeRecord> findById(String id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(recordsById.get(id));
    }

    /** Liefert Treffer in der ursprünglichen Einfügereihenfolge. */
    public List<KnowledgeRecord> findByStatus(Pal status) {
        Objects.requireNonNull(status, "status");
        return resolve(idsByStatus.get(status));
    }

    /** Tags werden wie beim Datensatz kleingeschrieben und getrimmt. */
    public List<KnowledgeRecord> findByTag(String tag) {
        String key = normalizeQueryTag(tag);
        return resolve(idsByTag.get(key));
    }

    public List<KnowledgeRecord> all() {
        return List.copyOf(recordsById.values());
    }

    /** Entfernt einen Datensatz und bereinigt alle Sekundärindizes. */
    public Optional<KnowledgeRecord> remove(String id) {
        Objects.requireNonNull(id, "id");
        KnowledgeRecord removed = recordsById.remove(id);
        if (removed == null) return Optional.empty();

        removeIndexEntry(idsByStatus, removed.claim().level(), id);
        for (String tag : removed.tags()) removeIndexEntry(idsByTag, tag, id);
        return Optional.of(removed);
    }

    public int size() {
        return recordsById.size();
    }

    private List<KnowledgeRecord> resolve(Set<String> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<KnowledgeRecord> found = new ArrayList<>(ids.size());
        for (String id : ids) {
            KnowledgeRecord record = recordsById.get(id);
            if (record != null) found.add(record);
        }
        return List.copyOf(found);
    }

    private static <K> void removeIndexEntry(Map<K, LinkedHashSet<String>> index, K key, String id) {
        LinkedHashSet<String> ids = index.get(key);
        if (ids == null) return;
        ids.remove(id);
        if (ids.isEmpty()) index.remove(key);
    }

    private static String normalizeQueryTag(String tag) {
        Objects.requireNonNull(tag, "tag");
        String key = tag.trim().toLowerCase(java.util.Locale.ROOT);
        if (!key.matches("[a-z0-9][a-z0-9._:-]{0,63}")) {
            throw new IllegalArgumentException("ungültiger Such-Tag: '" + tag + "'");
        }
        return key;
    }
}