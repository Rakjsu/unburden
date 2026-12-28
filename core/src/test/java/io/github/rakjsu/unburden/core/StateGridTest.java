package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StateGridTest {
    private static final Map<String, List<Object>> POSSIBLE = new LinkedHashMap<>();

    static {
        POSSIBLE.put("side", List.of("n", "s", "e"));
        POSSIBLE.put("lit", List.of(true, false));
        POSSIBLE.put("level", List.of(0, 1, 2, 3));
    }

    private static Map<Map<String, Object>, String> all() {
        Map<Map<String, Object>, String> m = new LinkedHashMap<>();
        for (Object a : POSSIBLE.get("side")) for (Object b : POSSIBLE.get("lit")) for (Object c : POSSIBLE.get("level")) {
            Map<String, Object> v = new LinkedHashMap<>();
            v.put("side", a);
            v.put("lit", b);
            v.put("level", c);
            m.put(v, "" + a + b + c);
        }
        return m;
    }

    @Test
    void everyStateKnowsItsValuesAndNeighbours() {
        Map<Map<String, Object>, String> all = all();
        StateGrid<String> g = StateGrid.of(all, POSSIBLE::get);
        for (Map.Entry<Map<String, Object>, String> e : all.entrySet()) {
            int at = g.find(e.getValue(), 5);
            assertEquals(e.getKey(), g.row(at));
            assertEquals(e.getKey().hashCode(), g.row(at).hashCode());
            assertEquals(List.copyOf(e.getKey().keySet()), List.copyOf(g.row(at).keySet()));
            assertSame(g.row(at), g.row(at));
            for (String k : POSSIBLE.keySet()) {
                assertSame(e.getKey().get(k), g.value(at, k));
                for (Object to : POSSIBLE.get(k)) {
                    Map<String, Object> want = new LinkedHashMap<>(e.getKey());
                    want.put(k, to);
                    assertSame(all.get(want), g.with(at, k, to));
                }
            }
        }
        assertNull(g.value(0, "color"));
        assertNull(g.with(0, "level", 9));
        assertNull(g.with(0, "color", 1));
    }

    @Test
    void refusesWhatIsNotACompleteOrderedGrid() {
        Map<Map<String, Object>, String> missing = all();
        missing.remove(missing.keySet().iterator().next());
        assertNull(StateGrid.of(missing, POSSIBLE::get));
        Map<Map<String, Object>, String> shuffled = new LinkedHashMap<>();
        List<Map.Entry<Map<String, Object>, String>> list = new java.util.ArrayList<>(all().entrySet());
        java.util.Collections.swap(list, 3, 9);
        list.forEach(e -> shuffled.put(e.getKey(), e.getValue()));
        assertNull(StateGrid.of(shuffled, POSSIBLE::get));
        assertEquals(1, StateGrid.of(Map.of(Map.of(), "only"), k -> List.of()).size());
    }
}
