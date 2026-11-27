package it.hurts.sskirillss.relics.entities.compat;

/**
 * Modern {@code EntityDataAccessor}: a {@code DataWatcher} slot and how its value is stored.
 */
public final class EntityDataAccessor<T> {
    private final int id;
    private final EntityDataSerializer<T> serializer;

    EntityDataAccessor(int id, EntityDataSerializer<T> serializer) {
        this.id = id;
        this.serializer = serializer;
    }

    public int id() {
        return id;
    }

    public EntityDataSerializer<T> serializer() {
        return serializer;
    }
}
