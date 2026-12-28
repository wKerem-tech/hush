package io.github.wkeremtech.hush;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/** How loud each changed sound is, in percent. Sounds that are not in here are left alone. */
public final class Levels {
    private static final int[] STEPS = {100, 50, 20, 0};
    private final Map<String, Integer> percent = new ConcurrentHashMap<>();

    public static Levels of(Map<String, Integer> saved) {
        Levels levels = new Levels();
        if (saved != null) {
            saved.forEach((id, value) -> {
                if (id != null && value != null && value >= 0 && value < 100) levels.percent.put(id, value);
            });
        }
        return levels;
    }

    public Map<String, Integer> all() {
        return new TreeMap<>(percent);
    }

    public int get(String id) {
        return percent.getOrDefault(id, 100);
    }

    public float factor(String id) {
        return percent.isEmpty() ? 1 : get(id) / 100F;
    }

    /** The next quieter step; after silence comes normal again. */
    public int next(String id) {
        int now = get(id);
        int next = 100;
        for (int step : STEPS) {
            if (step < now) {
                next = step;
                break;
            }
        }
        if (next == 100) percent.remove(id);
        else percent.put(id, next);
        return next;
    }

    public void clear() {
        percent.clear();
    }
}
