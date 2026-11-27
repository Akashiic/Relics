package it.hurts.sskirillss.relics.utils.mc;

import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

/**
 * Modern {@code net.minecraft.util.ByIdMap} (dense id lookup for enums).
 */
public final class ByIdMap {
    private ByIdMap() {
    }

    public static <T> IntFunction<T> continuous(ToIntFunction<T> keyExtractor, T[] values, OutOfBoundsStrategy strategy) {
        var sorted = values.clone();

        for (var value : values) {
            var id = keyExtractor.applyAsInt(value);

            if (id < 0 || id >= values.length)
                throw new IllegalArgumentException("Values are not continuous, found index " + id + " for value: " + value);

            sorted[id] = value;
        }

        return switch (strategy) {
            case ZERO -> id -> id >= 0 && id < sorted.length ? sorted[id] : sorted[0];
            case WRAP -> id -> sorted[Math.floorMod(id, sorted.length)];
            case CLAMP -> id -> sorted[Math.min(Math.max(id, 0), sorted.length - 1)];
        };
    }

    public enum OutOfBoundsStrategy {
        ZERO,
        WRAP,
        CLAMP
    }
}
