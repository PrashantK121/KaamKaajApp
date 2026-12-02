package com.kaamkaaj.catalog;

import java.text.Normalizer;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Cheap deterministic first pass for mapping what a provider said ("bijli wala") to a category id.
 * If nothing matches, ai-service (Bedrock) tries; if that fails too, a CategoryRequest goes to support.
 */
public final class CategoryMatcher {

    private CategoryMatcher() {}

    /** @param synonymsById category id -> names and synonyms */
    public static Optional<String> match(String spoken, Map<String, ? extends Collection<String>> synonymsById) {
        String needle = normalize(spoken);
        if (needle.isEmpty()) {
            return Optional.empty();
        }
        return synonymsById.entrySet().stream()
                .filter(e -> normalize(e.getKey()).equals(needle)
                        || e.getValue().stream().map(CategoryMatcher::normalize).anyMatch(needle::contains))
                .map(Map.Entry::getKey)
                .findFirst();
    }

    static String normalize(String s) {
        if (s == null) {
            return "";
        }
        return Normalizer.normalize(s, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }
}
