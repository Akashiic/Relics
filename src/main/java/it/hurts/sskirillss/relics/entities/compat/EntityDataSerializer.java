package it.hurts.sskirillss.relics.entities.compat;

/**
 * How a synced value is stored in a 1.7.10 {@code DataWatcher} (which only knows byte, short, int, float, String,
 * ItemStack and ChunkCoordinates).
 */
public interface EntityDataSerializer<T> {
    /**
     * The value as the {@code DataWatcher} holds it.
     */
    Object toWatcher(T value);

    T fromWatcher(Object value);

    default T copy(T value) {
        return value;
    }
}
