package it.hurts.sskirillss.relics.entities.compat;

import net.minecraft.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * Modern {@code SynchedEntityData} over the 1.7.10 {@code DataWatcher}. Slots are given out per class, after those of
 * its Relics superclasses, from {@link #FIRST_ID}: vanilla uses 0, 1 in {@code Entity} and up to 18 in players, and
 * Relics entities extend {@code Entity} or {@code EntityThrowable}.
 */
public final class SynchedEntityData {
    public static final int FIRST_ID = 20;
    public static final int LAST_ID = 31;

    private static final Map<Class<?>, Integer> NEXT_ID = new HashMap<>();

    private final Entity entity;

    public SynchedEntityData(Entity entity) {
        this.entity = entity;
    }

    public static synchronized <T> EntityDataAccessor<T> defineId(Class<? extends Entity> owner, EntityDataSerializer<T> serializer) {
        int id = NEXT_ID.computeIfAbsent(owner, SynchedEntityData::firstIdOf);

        if (id > LAST_ID)
            throw new IllegalStateException("Too many synced values on " + owner.getName() + " (DataWatcher slots " + FIRST_ID + "-" + LAST_ID + ")");

        NEXT_ID.put(owner, id + 1);

        return new EntityDataAccessor<>(id, serializer);
    }

    private static int firstIdOf(Class<?> owner) {
        for (var parent = owner.getSuperclass(); parent != null; parent = parent.getSuperclass()) {
            var next = NEXT_ID.get(parent);

            if (next != null)
                return next;
        }

        return FIRST_ID;
    }

    public <T> T get(EntityDataAccessor<T> accessor) {
        return accessor.serializer().fromWatcher(entity.getDataWatcher().getWatchedObject(accessor.id()).getObject());
    }

    public <T> void set(EntityDataAccessor<T> accessor, T value) {
        entity.getDataWatcher().updateObject(accessor.id(), accessor.serializer().toWatcher(value));
    }

    /**
     * Collects the slots of an entity while it is constructed (modern {@code defineSynchedData(Builder)}).
     */
    public static final class Builder {
        private final Entity entity;

        public Builder(Entity entity) {
            this.entity = entity;
        }

        public <T> Builder define(EntityDataAccessor<T> accessor, T value) {
            var stored = accessor.serializer().toWatcher(value);

            if (accessor.serializer() == EntityDataSerializers.ITEM_STACK)
                entity.getDataWatcher().addObjectByDataType(accessor.id(), 5);
            else
                entity.getDataWatcher().addObject(accessor.id(), stored);

            if (stored != null && accessor.serializer() == EntityDataSerializers.ITEM_STACK)
                entity.getDataWatcher().updateObject(accessor.id(), stored);

            return this;
        }
    }
}
