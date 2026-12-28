package io.github.wkeremtech.hush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LevelsTest {
    @Test
    void stepsDownAndComesBack() {
        Levels levels = new Levels();
        assertEquals(50, levels.next("a"));
        assertEquals(20, levels.next("a"));
        assertEquals(0, levels.next("a"));
        assertEquals(0, levels.factor("a"));
        assertEquals(1, levels.factor("b"));
        assertEquals(100, levels.next("a"));
        assertTrue(levels.all().isEmpty(), "normal sounds are not stored");
    }

    @Test
    void valuesWrittenByHandWork() {
        Map<String, Integer> saved = new HashMap<>();
        saved.put("a", 35);
        saved.put("b", 900);
        saved.put("c", -1);
        saved.put("d", null);
        Levels levels = Levels.of(saved);
        assertEquals(1, levels.all().size());
        assertEquals(20, levels.next("a"));
    }
}
