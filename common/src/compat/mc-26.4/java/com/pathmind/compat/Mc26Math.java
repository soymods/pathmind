package com.pathmind.compat;

/**
 * Keeps the semantics of {@code Mth.clamp}, which Minecraft 26.4 removed.
 *
 * <p>{@link Math#clamp} is not a drop-in replacement: it throws when {@code min > max}, which
 * layout code reaches whenever a panel is smaller than its content. {@code Mth.clamp} returned a
 * bound instead.
 */
public final class Mc26Math {
    private Mc26Math() {
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }
}
