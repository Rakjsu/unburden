package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class KeyIndexTest {
    private record R(String name, List<String> needs) {}

    private static final KeyIndex<String, R> INDEX = new KeyIndex<>(List.of(
        new R("0", List.of("iron", "gold")), new R("1", List.of("stick")), new R("2", List.of("iron", "iron")), new R("3", List.of())), R::needs);

    private static String of(KeyIndex<String, R> i, String... keys) { return String.join(",", i.candidates(List.of(keys)).stream().map(R::name).toList()); }

    @Test
    void keepsOrderWithoutRepeating() {
        assertEquals("0,1,2", of(INDEX, "stick", "gold", "iron"));
        assertEquals("0,2", of(INDEX, "iron"));
        assertEquals("", of(INDEX, "dirt"));
        assertEquals("", of(INDEX));
    }

    @Test
    void whatIsUnknownIsAlwaysThere() {
        KeyIndex<String, R> i = new KeyIndex<>(List.of(new R("a", List.of("x")), new R("b", List.of("?")), new R("c", List.of("y"))), r -> r.needs.contains("?") ? null : r.needs);
        assertEquals("b", of(i));
        assertEquals("b,c", of(i, "y"));
        assertEquals("a,b,c", of(i, "y", "x"));
        assertEquals(1, i.unindexed());
    }
}
