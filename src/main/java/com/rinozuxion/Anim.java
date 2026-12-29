package com.rinozuxion;

import java.util.HashMap;
import java.util.Map;

/** Smoothly moves a named value toward its target, independent of frame rate. */
public final class Anim {
    private static final Map<String, double[]> STATE = new HashMap<>();

    static float to(String key, float target) {
        long now = System.nanoTime();
        double[] s = STATE.computeIfAbsent(key, k -> new double[]{target, now});
        double seconds = Math.min(0.1, (now - s[1]) / 1e9);
        s[0] += (target - s[0]) * Math.min(1, seconds * 12);
        s[1] = now;
        return (float) s[0];
    }
}
