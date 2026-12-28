package demo;

import java.util.*;

// Single-server demo. Every attempt counts, including a successful sign-in.
final class AttemptLimit {
    private record Window(long until, int count) {}
    private final Map<String,Window> buckets = new HashMap<>();

    synchronized boolean allow(String key, int max, long now) {
        Window w = buckets.get(key);
        if (w == null || now >= w.until()) {
            if (buckets.size() >= 4096) {
                buckets.values().removeIf(entry -> now >= entry.until());
                if (buckets.size() >= 4096) return false;
            }
            w = new Window(now + 60_000, 0);
        }
        if (w.count() >= max) return false;
        buckets.put(key, new Window(w.until(), w.count() + 1));
        return true;
    }
}
