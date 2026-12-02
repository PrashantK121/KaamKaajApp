package com.kaamkaaj.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CategoryMatcherTest {

    private final Map<String, List<String>> catalog = Map.of(
            "electrician", List.of("Electrician", "bijli wala", "wiring"),
            "plumber", List.of("Plumber", "nal wala"));

    @Test
    void matchesSynonymInsideSentence() {
        assertThat(CategoryMatcher.match("Main  Bijli Wala hoon", catalog)).contains("electrician");
    }

    @Test
    void matchesId() {
        assertThat(CategoryMatcher.match("plumber", catalog)).contains("plumber");
    }

    @Test
    void unknownGoesToSupportQueue() {
        assertThat(CategoryMatcher.match("mobile repair", catalog)).isEmpty();
    }
}
