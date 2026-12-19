package it.hurts.sskirillss.relics.entities.compat;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import java.util.function.BiFunction;

/**
 * Modern {@code EntityType}: how to create an entity, its size and tracking. Registered with FML by
 * {@code RelicsEntities}; the entity class also needs a public {@code (World)} constructor (1.7.10 creates entities
 * that way when loading them from disk).
 */
public final class EntityType<T extends Entity> {
    private final Class<T> entityClass;
    private final BiFunction<EntityType<T>, World, T> factory;
    private final String name;
    private final float width;
    private final float height;
    private final int trackingRange;
    private final int updateInterval;
    private final boolean sendsVelocity;

    private EntityType(Builder<T> builder, String name) {
        this.entityClass = builder.entityClass;
        this.factory = builder.factory;
        this.name = name;
        this.width = builder.width;
        this.height = builder.height;
        this.trackingRange = builder.trackingRange;
        this.updateInterval = builder.updateInterval;
        this.sendsVelocity = builder.sendsVelocity;
    }

    public T create(World world) {
        return factory.apply(this, world);
    }

    public Class<T> getEntityClass() {
        return entityClass;
    }

    public String getName() {
        return name;
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    /**
     * Tracking range in chunks, like modern {@code clientTrackingRange}.
     */
    public int getTrackingRange() {
        return trackingRange;
    }

    public int getUpdateInterval() {
        return updateInterval;
    }

    public boolean sendsVelocity() {
        return sendsVelocity;
    }

    public static final class Builder<T extends Entity> {
        private final Class<T> entityClass;
        private final BiFunction<EntityType<T>, World, T> factory;
        private float width = 0.6F;
        private float height = 1.8F;
        private int trackingRange = 5;
        private int updateInterval = 3;
        private boolean sendsVelocity = true;

        private Builder(Class<T> entityClass, BiFunction<EntityType<T>, World, T> factory) {
            this.entityClass = entityClass;
            this.factory = factory;
        }

        /**
         * Modern {@code EntityType.Builder.of}, plus the entity class FML needs.
         */
        public static <T extends Entity> Builder<T> of(BiFunction<EntityType<T>, World, T> factory, Class<T> entityClass, MobCategory category) {
            return new Builder<>(entityClass, factory);
        }

        public Builder<T> sized(float width, float height) {
            this.width = width;
            this.height = height;

            return this;
        }

        public Builder<T> clientTrackingRange(int chunks) {
            this.trackingRange = chunks;

            return this;
        }

        public Builder<T> updateInterval(int ticks) {
            this.updateInterval = ticks;

            return this;
        }

        public Builder<T> setShouldReceiveVelocityUpdates(boolean sendsVelocity) {
            this.sendsVelocity = sendsVelocity;

            return this;
        }

        public Builder<T> fireImmune() {
            return this;
        }

        public Builder<T> noSave() {
            return this;
        }

        public Builder<T> noSummon() {
            return this;
        }

        public EntityType<T> build(String name) {
            return new EntityType<>(this, name);
        }
    }
}
